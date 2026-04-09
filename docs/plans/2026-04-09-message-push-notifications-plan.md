# Message Push Notifications Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Send WhatsApp-style push notifications (sender name as heading, message preview as content) when a chat message is sent, for both SOS and random chats.

**Architecture:** New `notify-message` edge function resolves the recipient from chat tables and sends a OneSignal push. Client calls it fire-and-forget after sending a message. Notification click handlers route to the correct chat.

**Tech Stack:** TypeScript (Deno edge function), Kotlin Multiplatform (client), OneSignal REST API v1

---

### Task 1: Create the `notify-message` edge function

**Files:**
- Create: `supabase/functions/notify-message/index.ts`

**Step 1: Create the edge function**

```typescript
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

    if (oneSignalAppId && oneSignalApiKey) {
      await fetch("https://onesignal.com/api/v1/notifications", {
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
        }),
      }).catch((err: Error) => {
        console.error(`Push notification failed for ${recipientId}:`, err);
      });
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
```

**Step 2: Deploy via Supabase MCP**

Deploy using `mcp__supabase__deploy_edge_function` with `verify_jwt: false` (function handles auth itself).

**Step 3: Commit**

```bash
git add supabase/functions/notify-message/index.ts
git commit -m "feat: add notify-message edge function for chat push notifications"
```

---

### Task 2: Add fire-and-forget notification call to MessageService

**Files:**
- Modify: `shared/src/commonMain/kotlin/com/gamblechat/data/remote/MessageService.kt:25-36`

**Step 1: Add the notification method and call it after sending**

Add a private method `notifyRecipient` to `MessageService` that invokes the `notify-message` edge function fire-and-forget. Then call it from `sendMessage` after the insert succeeds.

In `MessageService.kt`, add the `functions` property and the `notifyRecipient` method:

```kotlin
// Add to imports:
import io.github.jan.supabase.functions.functions
import io.ktor.http.isSuccess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

// Add property alongside existing db and realtime:
private val functions = SupabaseProvider.client.functions
```

Modify the `sendMessage` method to fire-and-forget the notification after a successful insert:

```kotlin
suspend fun sendMessage(chatType: String, chatId: String, senderId: String, content: String, messageType: String = "text"): Message {
    val message = Message(
        chatType = chatType,
        chatId = chatId,
        senderId = senderId,
        content = content,
        messageType = messageType,
    )
    val sent = db.from("messages")
        .insert(message) { select() }
        .decodeSingle<Message>()

    // Fire-and-forget push notification to recipient
    CoroutineScope(Dispatchers.Default).launch {
        try {
            functions.invoke("notify-message", buildJsonObject {
                put("chat_type", chatType)
                put("chat_id", chatId)
                put("message_content", content)
            })
        } catch (_: Exception) {
            // Push notification is best-effort — don't fail the message send
        }
    }

    return sent
}
```

**Step 2: Commit**

```bash
git add shared/src/commonMain/kotlin/com/gamblechat/data/remote/MessageService.kt
git commit -m "feat: fire-and-forget push notification after sending chat message"
```

---

### Task 3: Add `chat_message` type to notification click handlers

**Files:**
- Modify: `composeApp/src/commonMain/kotlin/com/gamblechat/navigation/NavigationEvents.kt`
- Modify: `composeApp/src/androidMain/kotlin/com/gamblechat/notification/SosNotificationClickHandler.kt`
- Modify: `composeApp/src/iosMain/kotlin/com/gamblechat/notification/SosNotificationClickHandler.kt`

**Step 1: Add OpenChat navigation event**

In `NavigationEvents.kt`, add a new event type for generic chat opens and an emitter:

```kotlin
sealed class NavigationEvent {
    data class OpenSosChat(val chatId: String, val otherUsername: String) : NavigationEvent()
    data class OpenChat(val chatType: String, val chatId: String, val otherUsername: String) : NavigationEvent()
    data object OpenSosFinding : NavigationEvent()
}
```

Add emitter in `NavigationEvents` object:

```kotlin
fun emitOpenChat(chatType: String, chatId: String, otherUsername: String) {
    _events.tryEmit(NavigationEvent.OpenChat(chatType, chatId, otherUsername))
}
```

**Step 2: Handle `chat_message` type in Android click handler**

In `composeApp/src/androidMain/kotlin/com/gamblechat/notification/SosNotificationClickHandler.kt`, add handling for the new type:

```kotlin
class SosNotificationClickHandler : INotificationClickListener {
    override fun onClick(event: INotificationClickEvent) {
        val data = event.notification.additionalData ?: return
        val type = data.optString("type")

        when (type) {
            "sos_chat" -> {
                val chatId = data.optString("chat_id").takeIf { it.isNotEmpty() } ?: return
                val otherUsername = data.optString("other_username").ifEmpty { "Support" }
                NavigationEvents.emitOpenSosChat(chatId, otherUsername)
            }
            "chat_message" -> {
                val chatType = data.optString("chat_type").takeIf { it.isNotEmpty() } ?: return
                val chatId = data.optString("chat_id").takeIf { it.isNotEmpty() } ?: return
                val otherUsername = data.optString("other_username").ifEmpty { "Someone" }
                NavigationEvents.emitOpenChat(chatType, chatId, otherUsername)
            }
        }
    }
}
```

**Step 3: Handle `chat_message` type in iOS click handler**

In `composeApp/src/iosMain/kotlin/com/gamblechat/notification/SosNotificationClickHandler.kt`:

```kotlin
object SosNotificationClickHandler {
    fun handleNotificationData(data: Map<String, Any?>) {
        val type = data["type"] as? String ?: return

        when (type) {
            "sos_chat" -> {
                val chatId = (data["chat_id"] as? String)?.takeIf { it.isNotEmpty() } ?: return
                val otherUsername = (data["other_username"] as? String)?.ifEmpty { "Support" } ?: "Support"
                NavigationEvents.emitOpenSosChat(chatId, otherUsername)
            }
            "chat_message" -> {
                val chatType = (data["chat_type"] as? String)?.takeIf { it.isNotEmpty() } ?: return
                val chatId = (data["chat_id"] as? String)?.takeIf { it.isNotEmpty() } ?: return
                val otherUsername = (data["other_username"] as? String)?.ifEmpty { "Someone" } ?: "Someone"
                NavigationEvents.emitOpenChat(chatType, chatId, otherUsername)
            }
        }
    }
}
```

**Step 4: Handle `OpenChat` event in navigation**

In the navigator (`composeApp/src/commonMain/kotlin/com/gamblechat/ui/navigation/AppNavigator.kt` or wherever `NavigationEvent.OpenSosChat` is handled), add a case for `NavigationEvent.OpenChat` that navigates to `ChatScreen` with the provided `chatType`, `chatId`, and `otherUsername`. This should follow the exact same pattern already used for `OpenSosChat`.

**Step 5: Commit**

```bash
git add composeApp/src/commonMain/kotlin/com/gamblechat/navigation/NavigationEvents.kt \
       composeApp/src/androidMain/kotlin/com/gamblechat/notification/SosNotificationClickHandler.kt \
       composeApp/src/iosMain/kotlin/com/gamblechat/notification/SosNotificationClickHandler.kt \
       composeApp/src/commonMain/kotlin/com/gamblechat/ui/navigation/AppNavigator.kt
git commit -m "feat: handle chat_message notification clicks for both platforms"
```
