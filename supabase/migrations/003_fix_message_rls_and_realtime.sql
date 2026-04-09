-- Migration: Fix message update RLS + Realtime RLS policies
--
-- Issue 1: The "Sender can update own messages" policy prevents recipients
--          from calling markAsRead, since only sender_id = auth.uid() could update.
--          Fix: Allow chat participants to update read_at on messages they received.
--
-- Issue 2: Realtime subscriptions require their own RLS policies via the
--          supabase_realtime role. Without these, Realtime either broadcasts
--          all rows or blocks all rows depending on configuration.

-- ============================================
-- Fix message UPDATE policy
-- ============================================

-- Drop the overly restrictive sender-only update policy
DROP POLICY IF EXISTS "Sender can update own messages" ON messages;

-- Allow the sender to update their own messages (e.g. edit content)
CREATE POLICY "Sender can update own messages"
    ON messages FOR UPDATE TO authenticated
    USING (auth.uid() = sender_id)
    WITH CHECK (auth.uid() = sender_id);

-- Allow chat participants to mark received messages as read
-- This policy lets a user update read_at on messages where they are NOT the sender
-- but ARE a participant in the chat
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
-- Realtime RLS policies (supabase_realtime role)
-- ============================================

-- Messages: only chat participants receive realtime events
CREATE POLICY "Realtime: messages visible to participants"
    ON messages FOR SELECT TO supabase_realtime
    USING (
        (chat_type = 'sos' AND (
            EXISTS (SELECT 1 FROM sos_chats WHERE id = messages.chat_id AND helper_id = auth.uid())
            OR EXISTS (SELECT 1 FROM sos_chats sc JOIN sos_sessions ss ON ss.id = sc.session_id WHERE sc.id = messages.chat_id AND ss.sender_id = auth.uid())
        ))
        OR
        (chat_type = 'random' AND EXISTS (
            SELECT 1 FROM random_chats WHERE id = messages.chat_id AND (user1_id = auth.uid() OR user2_id = auth.uid())
        ))
    );

-- SOS chats: only helper and session sender receive realtime events
CREATE POLICY "Realtime: sos_chats visible to participants"
    ON sos_chats FOR SELECT TO supabase_realtime
    USING (
        auth.uid() = helper_id
        OR EXISTS (
            SELECT 1 FROM sos_sessions
            WHERE sos_sessions.id = sos_chats.session_id
            AND sos_sessions.sender_id = auth.uid()
        )
    );

-- Random chats: only participants receive realtime events
CREATE POLICY "Realtime: random_chats visible to participants"
    ON random_chats FOR SELECT TO supabase_realtime
    USING (auth.uid() = user1_id OR auth.uid() = user2_id);
