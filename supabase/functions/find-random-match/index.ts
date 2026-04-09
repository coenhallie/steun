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

    // Find one available user for random chat
    const { data: matchIds, error: matchError } = await supabase.rpc(
      "get_available_users",
      {
        exclude_user_id: user.id,
        max_count: 1,
      }
    );

    if (matchError) {
      console.error("Failed to find match:", matchError);
      return new Response(
        JSON.stringify({ error: "Failed to find a match" }),
        { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    const availableUsers: string[] = matchIds || [];

    if (availableUsers.length === 0) {
      return new Response(
        JSON.stringify({ error: "No users available right now" }),
        { status: 404, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    const matchedUserId = availableUsers[0];

    // Get matched user's username
    const { data: matchedUser, error: userError } = await supabase
      .from("users")
      .select("username")
      .eq("id", matchedUserId)
      .single();

    if (userError || !matchedUser) {
      return new Response(
        JSON.stringify({ error: "Failed to find matched user profile" }),
        { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    // Create random chat — user1 is always the initiator
    const { data: chat, error: chatError } = await supabase
      .from("random_chats")
      .insert({
        user1_id: user.id,
        user2_id: matchedUserId,
      })
      .select("id")
      .single();

    if (chatError) {
      console.error("Failed to create random chat:", chatError);
      return new Response(
        JSON.stringify({ error: "Failed to create chat" }),
        { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } }
      );
    }

    return new Response(
      JSON.stringify({
        chatId: chat.id,
        matchedUserId,
        matchedUsername: matchedUser.username,
      }),
      { status: 200, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    );
  } catch (err) {
    console.error("Unexpected error in find-random-match:", err);
    return new Response(
      JSON.stringify({ error: "Internal server error" }),
      { status: 500, headers: { ...corsHeaders, "Content-Type": "application/json" } }
    );
  }
});
