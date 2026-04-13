-- Migration: Fix message security + sos_chats update policies
--
-- Issue 1: INSERT policy on messages only checks sender_id = auth.uid() but does not
--          verify the user is a participant in the chat. Any authenticated user who
--          knows a chat UUID can inject messages into conversations they don't belong to.
-- Issue 2: UPDATE policy on messages allows sender to modify ANY column (content,
--          chat_id, chat_type). Only read_at should be mutable, and only by recipients.
-- Issue 3: No UPDATE policy on sos_chats — closeSosChat/reopenSosChat silently fail.

-- ============================================
-- Fix 1: Messages INSERT — require chat membership
-- ============================================

DROP POLICY IF EXISTS "Chat participants can send messages" ON messages;

CREATE POLICY "Chat participants can send messages"
    ON messages FOR INSERT TO authenticated
    WITH CHECK (
        auth.uid() = sender_id
        AND (
            (chat_type = 'sos' AND (
                EXISTS (SELECT 1 FROM sos_chats WHERE id = chat_id AND helper_id = auth.uid())
                OR EXISTS (
                    SELECT 1 FROM sos_chats sc
                    JOIN sos_sessions ss ON ss.id = sc.session_id
                    WHERE sc.id = chat_id AND ss.sender_id = auth.uid()
                )
            ))
            OR
            (chat_type = 'random' AND EXISTS (
                SELECT 1 FROM random_chats WHERE id = chat_id
                AND (user1_id = auth.uid() OR user2_id = auth.uid())
            ))
        )
    );

-- ============================================
-- Fix 2: Messages UPDATE — prevent content mutation
-- ============================================

-- Remove the permissive sender update policy (senders should not edit sent messages)
DROP POLICY IF EXISTS "Sender can update own messages" ON messages;

-- Recreate the recipient update policy with chat membership verification
DROP POLICY IF EXISTS "Recipients can mark messages as read" ON messages;

CREATE POLICY "Recipients can mark messages as read"
    ON messages FOR UPDATE TO authenticated
    USING (
        auth.uid() != sender_id
        AND (
            (chat_type = 'sos' AND (
                EXISTS (SELECT 1 FROM sos_chats WHERE id = messages.chat_id AND helper_id = auth.uid())
                OR EXISTS (
                    SELECT 1 FROM sos_chats sc
                    JOIN sos_sessions ss ON ss.id = sc.session_id
                    WHERE sc.id = messages.chat_id AND ss.sender_id = auth.uid()
                )
            ))
            OR
            (chat_type = 'random' AND EXISTS (
                SELECT 1 FROM random_chats WHERE id = messages.chat_id
                AND (user1_id = auth.uid() OR user2_id = auth.uid())
            ))
        )
    )
    WITH CHECK (
        auth.uid() != sender_id
    );

-- Trigger: prevent mutation of immutable columns (only read_at may change)
CREATE OR REPLACE FUNCTION prevent_message_mutation()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.content    IS DISTINCT FROM OLD.content
       OR NEW.chat_type   IS DISTINCT FROM OLD.chat_type
       OR NEW.chat_id     IS DISTINCT FROM OLD.chat_id
       OR NEW.sender_id   IS DISTINCT FROM OLD.sender_id
       OR NEW.message_type IS DISTINCT FROM OLD.message_type
    THEN
        RAISE EXCEPTION 'Only read_at can be updated on messages';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER messages_prevent_mutation
    BEFORE UPDATE ON messages
    FOR EACH ROW
    EXECUTE FUNCTION prevent_message_mutation();

-- ============================================
-- Fix 3: sos_chats UPDATE — allow participants to close/reopen
-- ============================================

CREATE POLICY "Helper can update sos chat status"
    ON sos_chats FOR UPDATE TO authenticated
    USING (auth.uid() = helper_id)
    WITH CHECK (auth.uid() = helper_id);

CREATE POLICY "Session sender can update sos chat status"
    ON sos_chats FOR UPDATE TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM sos_sessions
            WHERE sos_sessions.id = sos_chats.session_id
            AND sos_sessions.sender_id = auth.uid()
        )
    )
    WITH CHECK (
        EXISTS (
            SELECT 1 FROM sos_sessions
            WHERE sos_sessions.id = sos_chats.session_id
            AND sos_sessions.sender_id = auth.uid()
        )
    );
