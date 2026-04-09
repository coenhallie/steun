# SOS Push Notifications Fix — Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Make SOS push notifications actually deliver to helpers by fixing the edge function targeting and relaxing helper matching for emergencies.

**Architecture:** New `get_sos_available_users()` DB function with relaxed filters (7-day last_seen, no schedule gate). Edge function switches to this function and uses OneSignal `include_aliases` by `external_id` instead of querying the empty `push_tokens` table.

**Tech Stack:** PostgreSQL (Supabase migration), TypeScript (Deno edge function), OneSignal REST API v1

---

### Task 1: Add `get_sos_available_users()` DB function

**Files:**
- Create: `supabase/migrations/006_sos_available_users.sql`

**Step 1: Write the migration**

```sql
-- Relaxed user matching for SOS emergencies.
-- Unlike get_available_users(), this:
--   - Ignores availability schedules (SOS is urgent)
--   - Uses 7-day last_seen window (vs 15 minutes)
-- Keeps: block filtering, random ordering, max_count limit.

CREATE OR REPLACE FUNCTION get_sos_available_users(
    exclude_user_id UUID,
    max_count INTEGER DEFAULT 5
)
RETURNS SETOF UUID AS $$
    SELECT u.id
    FROM users u
    WHERE u.id != exclude_user_id
        AND u.id NOT IN (
            SELECT blocked_id FROM blocked_users WHERE blocker_id = exclude_user_id
            UNION
            SELECT blocker_id FROM blocked_users WHERE blocked_id = exclude_user_id
        )
        AND u.last_seen_at > now() - INTERVAL '7 days'
    ORDER BY random()
    LIMIT max_count;
$$ LANGUAGE sql SECURITY DEFINER;
```

**Step 2: Apply the migration**

Run in Supabase SQL Editor or via CLI:
```bash
supabase db push
```

**Step 3: Commit**

```bash
git add supabase/migrations/006_sos_available_users.sql
git commit -m "feat: add relaxed get_sos_available_users() for SOS matching

Ignores availability schedules and uses 7-day last_seen window
instead of 15 minutes, since SOS is an emergency that should reach
anyone who might respond."
```

---

### Task 2: Update edge function to use new DB function and OneSignal aliases

**Files:**
- Modify: `supabase/functions/send-sos/index.ts:71-77` (switch DB function call)
- Modify: `supabase/functions/send-sos/index.ts:155-206` (replace push notification delivery)

**Step 1: Switch to `get_sos_available_users`**

In `supabase/functions/send-sos/index.ts`, change lines 71-77 from:

```typescript
    const { data: helperIds, error: helpersError } = await supabase.rpc(
      "get_available_users",
      {
        exclude_user_id: user.id,
        max_count: 5,
      }
    );
```

To:

```typescript
    const { data: helperIds, error: helpersError } = await supabase.rpc(
      "get_sos_available_users",
      {
        exclude_user_id: user.id,
        max_count: 5,
      }
    );
```

**Step 2: Replace push notification block**

Replace lines 155-206 (the entire `// 6. Send push notifications to helpers` section) with:

```typescript
    // 6. Send push notifications to helpers via OneSignal external_id aliases
    const { data: senderProfile } = await supabase
      .from("users")
      .select("username")
      .eq("id", user.id)
      .single();

    const oneSignalAppId = Deno.env.get("ONESIGNAL_APP_ID");
    const oneSignalApiKey = Deno.env.get("ONESIGNAL_API_KEY");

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
            }),
          }).catch((err: Error) => {
            console.error(
              `Push notification failed for helper ${chat.helper_id}:`,
              err
            );
          })
      );

      await Promise.allSettled(notificationPromises);
    }
```

**Step 3: Deploy the edge function**

```bash
supabase functions deploy send-sos
```

**Step 4: Commit**

```bash
git add supabase/functions/send-sos/index.ts
git commit -m "fix: SOS push notifications now deliver via OneSignal external_id

- Switch from get_available_users to get_sos_available_users
- Replace empty push_tokens lookup with include_aliases targeting
  by external_id (already registered via OneSignal.login())
- Each helper gets a notification with their specific chat_id"
```

---

### Task 3: Verify end-to-end

**Step 1: Check OneSignal env vars are set**

Verify in Supabase dashboard (Edge Function settings) or via CLI:
```bash
supabase secrets list
```

Ensure `ONESIGNAL_APP_ID` and `ONESIGNAL_API_KEY` are set. If not:
```bash
supabase secrets set ONESIGNAL_APP_ID=<your-app-id> ONESIGNAL_API_KEY=<your-rest-api-key>
```

**Step 2: Test the DB function**

Run in Supabase SQL Editor:
```sql
-- Should return user IDs (not the test user) seen in last 7 days
SELECT * FROM get_sos_available_users('00000000-0000-0000-0000-000000000000'::uuid, 5);
```

**Step 3: Test SOS flow**

1. Open app on two devices (or emulator + device)
2. Log in as different users on each
3. Tap SOS on device A
4. Device B should receive push notification
5. Tap notification on device B — should open chat with device A's user
