-- Migration: Fix message update RLS + Realtime authorization
--
-- Issue 1: The "Sender can update own messages" policy prevents recipients
--          from calling markAsRead, since only sender_id = auth.uid() could update.
--          Fix: Allow chat participants to update read_at on messages they received.
--
-- Issue 2: Supabase Realtime Authorization requires a SELECT policy on
--          realtime.messages for authenticated users. Without it, all
--          realtime subscriptions are silently denied.

-- ============================================
-- Fix message UPDATE policy
-- ============================================

-- Allow chat participants to mark received messages as read
CREATE POLICY "Recipients can mark messages as read"
    ON messages FOR UPDATE TO authenticated
    USING (
        auth.uid() != sender_id
        AND (
            (chat_type = 'sos' AND (
                EXISTS (SELECT 1 FROM sos_chats WHERE id = messages.chat_id AND helper_id = auth.uid())
                OR EXISTS (SELECT 1 FROM sos_chats sc JOIN sos_sessions ss ON ss.id = sc.session_id WHERE sc.id = messages.chat_id AND ss.sender_id = auth.uid())
            ))
            OR
            (chat_type = 'random' AND EXISTS (
                SELECT 1 FROM random_chats WHERE id = messages.chat_id AND (user1_id = auth.uid() OR user2_id = auth.uid())
            ))
        )
    )
    WITH CHECK (
        auth.uid() != sender_id
    );

-- ============================================
-- Realtime Authorization
-- ============================================

-- Allow authenticated users to receive realtime events.
-- The public tables' own RLS policies still control which rows
-- are visible, so a permissive policy here is safe.
CREATE POLICY "Authenticated users can receive realtime events"
    ON "realtime"."messages"
    FOR SELECT
    TO authenticated
    USING (true);
