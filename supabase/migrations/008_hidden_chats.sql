-- Hidden chats: per-user soft delete of conversations from their list
CREATE TABLE hidden_chats (
    id        UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id   UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    chat_type TEXT NOT NULL CHECK (chat_type IN ('sos', 'random')),
    chat_id   UUID NOT NULL,
    hidden_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (user_id, chat_type, chat_id)
);

ALTER TABLE hidden_chats ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users manage own hidden chats"
    ON hidden_chats FOR ALL TO authenticated
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);
