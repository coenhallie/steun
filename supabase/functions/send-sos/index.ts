import { serve } from "https://deno.land/std@0.177.0/http/server.ts";
import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers":
    "authorization, x-client-info, apikey, content-type",
};

serve(async (req) => {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  try {
    const supabase = createClient(
      Deno.env.get("SUPABASE_URL")!,
      Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!
    );

    // Authenticate the calling user
    const authHeader = req.headers.get("Authorization");
    if (!authHeader) {
      return new Response(
        JSON.stringify({ error: "Missing authorization header" }),
        { status: 401, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    const {
      data: { user },
      error: authError,
    } = await supabase.auth.getUser(authHeader.replace("Bearer ", ""));

    if (authError || !user) {
      return new Response(
        JSON.stringify({ error: "Unauthorized" }),
        { status: 401, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    const { message, quick_tag } = await req.json();

    if (!message || typeof message !== "string") {
      return new Response(
        JSON.stringify({ error: "Message is required" }),
        { status: 400, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    // 1. Create the SOS session
    const { data: session, error: sessionError } = await supabase
      .from("sos_sessions")
      .insert({
        sender_id: user.id,
        message,
        quick_tag: quick_tag || null,
      })
      .select("id")
      .single();

    if (sessionError) {
      console.error("Failed to create SOS session:", sessionError);
      return new Response(
        JSON.stringify({ error: "Failed to create SOS session" }),
        { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    // 2. Find available helpers using the DB function
    const { data: helperIds, error: helpersError } = await supabase.rpc(
      "get_sos_available_users",
      {
        exclude_user_id: user.id,
        max_count: 5,
      }
    );

    if (helpersError) {
      console.error("Failed to find helpers:", helpersError);
      // Session was created but no helpers found — return success with 0 helpers
      return new Response(
        JSON.stringify({
          sessionId: session.id,
          chatIds: [],
          helperCount: 0,
        }),
        { status: 200, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    const availableHelpers: string[] = helperIds || [];

    if (availableHelpers.length === 0) {
      return new Response(
        JSON.stringify({
          sessionId: session.id,
          chatIds: [],
          helperCount: 0,
        }),
        { status: 200, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    // 3. Create one sos_chat per helper
    const chatInserts = availableHelpers.map((helperId: string) => ({
      session_id: session.id,
      helper_id: helperId,
    }));

    const { data: chats, error: chatsError } = await supabase
      .from("sos_chats")
      .insert(chatInserts)
      .select("id, helper_id");

    if (chatsError) {
      console.error("Failed to create SOS chats:", chatsError);
      return new Response(
        JSON.stringify({
          sessionId: session.id,
          chatIds: [],
          helperCount: 0,
        }),
        { status: 200, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    const chatIds = chats.map((c: { id: string }) => c.id);

    // 4. Send initial message from the SOS sender into each chat
    const messageInserts = chatIds.map((chatId: string) => ({
      chat_type: "sos",
      chat_id: chatId,
      sender_id: user.id,
      content: message,
      message_type: "text",
    }));

    await supabase.from("messages").insert(messageInserts);

    // 5. Increment sender's sos_sent count
    const { data: currentUser } = await supabase
      .from("users")
      .select("sos_sent")
      .eq("id", user.id)
      .single();

    if (currentUser) {
      await supabase
        .from("users")
        .update({ sos_sent: (currentUser.sos_sent || 0) + 1 })
        .eq("id", user.id);
    }

    // 6. Send push notifications to helpers via OneSignal external_id aliases
    const { data: senderProfile } = await supabase
      .from("users")
      .select("username")
      .eq("id", user.id)
      .single();

    const oneSignalAppId = Deno.env.get("ONESIGNAL_APP_ID");
    const oneSignalApiKey = Deno.env.get("ONESIGNAL_API_KEY");

    const debugInfo: Record<string, unknown> = {
      hasAppId: !!oneSignalAppId,
      hasApiKey: !!oneSignalApiKey,
      helperCount: chats.length,
    };

    if (oneSignalAppId && oneSignalApiKey) {
      // Build per-helper notifications so each gets their specific chat_id
      const notificationPromises = chats.map(
        (chat: { id: string; helper_id: string }) =>
          fetch("https://onesignal.com/api/v1/notifications", {
            method: "POST",
            headers: {
              "Content-Type": "application/json",
              Authorization: `Basic ${oneSignalApiKey}`,
            },
            body: JSON.stringify({
              app_id: oneSignalAppId,
              include_aliases: { external_id: [chat.helper_id] },
              target_channel: "push",
              headings: { en: "Someone needs your help" },
              contents: {
                en: senderProfile?.username
                  ? `${senderProfile.username} is reaching out for support`
                  : "Someone is reaching out for support",
              },
              data: {
                type: "sos_chat",
                chat_id: chat.id,
                other_username: senderProfile?.username || "Someone",
              },
              android_group: `sos_${session.id}`,
              thread_id: `sos_${session.id}`,
              collapse_id: `sos_${chat.id}`,
            }),
          }).then(async (res) => {
            const body = await res.text();
            debugInfo[`onesignal_${chat.helper_id.substring(0, 8)}`] = { status: res.status, body };
          }).catch((err: Error) => {
            console.error(
              `Push notification failed for helper ${chat.helper_id}:`,
              err
            );
          })
      );

      const results = await Promise.allSettled(notificationPromises);
      debugInfo.notificationResults = results.map((r) => r.status);
    } else {
      debugInfo.skipped = "missing OneSignal credentials";
    }

    return new Response(
      JSON.stringify({
        sessionId: session.id,
        chatIds,
        helperCount: chatIds.length,
        _debug: debugInfo,
      }),
      { status: 200, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    );
  } catch (err) {
    console.error("Unexpected error in send-sos:", err);
    return new Response(
      JSON.stringify({ error: "Internal server error" }),
      { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    );
  }
});
