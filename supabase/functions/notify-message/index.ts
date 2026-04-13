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
        {
          status: 401,
          headers: { ...corsHeaders, "Content-Type": "application/json" },
        }
      );
    }

    const {
      data: { user },
      error: authError,
    } = await supabase.auth.getUser(authHeader.replace("Bearer ", ""));

    if (authError || !user) {
      return new Response(JSON.stringify({ error: "Unauthorized" }), {
        status: 401,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const { chat_type, chat_id, message_content } = await req.json();

    if (!chat_type || !chat_id || !message_content) {
      return new Response(
        JSON.stringify({ error: "chat_type, chat_id, and message_content are required" }),
        {
          status: 400,
          headers: { ...corsHeaders, "Content-Type": "application/json" },
        }
      );
    }

    // Resolve the recipient based on chat type
    let recipientId: string | null = null;

    if (chat_type === "sos") {
      // SOS chat: look up helper_id and session sender_id
      const { data: sosChat } = await supabase
        .from("sos_chats")
        .select("helper_id, session_id")
        .eq("id", chat_id)
        .single();

      if (sosChat) {
        if (sosChat.helper_id === user.id) {
          // Sender is the helper — recipient is the session sender
          const { data: session } = await supabase
            .from("sos_sessions")
            .select("sender_id")
            .eq("id", sosChat.session_id)
            .single();
          recipientId = session?.sender_id ?? null;
        } else {
          // Sender is the session owner — recipient is the helper
          recipientId = sosChat.helper_id;
        }
      }
    } else if (chat_type === "random") {
      // Random chat: look up user1_id and user2_id
      const { data: randomChat } = await supabase
        .from("random_chats")
        .select("user1_id, user2_id")
        .eq("id", chat_id)
        .single();

      if (randomChat) {
        recipientId =
          randomChat.user1_id === user.id
            ? randomChat.user2_id
            : randomChat.user1_id;
      }
    }

    if (!recipientId) {
      return new Response(JSON.stringify({ ok: true, sent: false }), {
        status: 200,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    // Fetch sender's username
    const { data: senderProfile } = await supabase
      .from("users")
      .select("username")
      .eq("id", user.id)
      .single();

    const senderName = senderProfile?.username || "Someone";

    // Truncate message content for notification preview
    const preview =
      message_content.length > 100
        ? message_content.substring(0, 97) + "..."
        : message_content;

    // Send push notification via OneSignal
    const oneSignalAppId = Deno.env.get("ONESIGNAL_APP_ID");
    const oneSignalApiKey = Deno.env.get("ONESIGNAL_API_KEY");

    if (!oneSignalAppId || !oneSignalApiKey) {
      return new Response(JSON.stringify({ ok: true, sent: false }), {
        status: 200,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    try {
      const pushResponse = await fetch("https://onesignal.com/api/v1/notifications", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          Authorization: `Basic ${oneSignalApiKey}`,
        },
        body: JSON.stringify({
          app_id: oneSignalAppId,
          include_aliases: { external_id: [recipientId] },
          target_channel: "push",
          headings: { en: senderName },
          contents: { en: preview },
          data: {
            type: "chat_message",
            chat_type,
            chat_id,
            other_username: senderName,
          },
          android_group: `chat_${chat_id}`,
          thread_id: `chat_${chat_id}`,
          collapse_id: `msg_${chat_id}_${recipientId}`,
        }),
      });

      const responseBody = await pushResponse.text();
      console.log(`OneSignal response (${pushResponse.status}):`, responseBody);
    } catch (err) {
      console.error(`Push notification failed for ${recipientId}:`, err);
    }

    return new Response(JSON.stringify({ ok: true, sent: true }), {
      status: 200,
      headers: { ...corsHeaders, "Content-Type": "application/json" },
    });
  } catch (err) {
    console.error("Unexpected error in notify-message:", err);
    return new Response(JSON.stringify({ error: "Internal server error" }), {
      status: 500,
      headers: { ...corsHeaders, "Content-Type": "application/json" },
    });
  }
});
