-- GambleChat Initial Schema
-- Run this in Supabase SQL Editor

-- Users table
CREATE TABLE users (
    id            UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    username      TEXT UNIQUE NOT NULL,
    avatar_url    TEXT,
    timezone      TEXT NOT NULL DEFAULT 'UTC',
    people_helped INTEGER NOT NULL DEFAULT 0,
    sos_sent      INTEGER NOT NULL DEFAULT 0,
    last_seen_at  TIMESTAMPTZ,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Availability schedules (one row per day per user)
CREATE TABLE availability_schedules (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    day_of_week SMALLINT NOT NULL CHECK (day_of_week BETWEEN 0 AND 6),
    start_time  TIME NOT NULL,
    end_time    TIME NOT NULL,
    UNIQUE (user_id, day_of_week)
);

-- SOS sessions
CREATE TABLE sos_sessions (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    sender_id   UUID NOT NULL REFERENCES users(id),
    message     TEXT NOT NULL,
    quick_tag   TEXT,
    status      TEXT NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'closed')),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    closed_at   TIMESTAMPTZ
);

-- SOS chats (one per helper per session)
CREATE TABLE sos_chats (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id  UUID NOT NULL REFERENCES sos_sessions(id) ON DELETE CASCADE,
    helper_id   UUID NOT NULL REFERENCES users(id),
    status      TEXT NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'closed')),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Random 1-on-1 chats
CREATE TABLE random_chats (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user1_id    UUID NOT NULL REFERENCES users(id),
    user2_id    UUID NOT NULL REFERENCES users(id),
    status      TEXT NOT NULL DEFAULT 'active' CHECK (status IN ('active', 'closed')),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    closed_at   TIMESTAMPTZ,
    CHECK (user1_id != user2_id)
);

-- Messages (shared across SOS and random chats)
CREATE TABLE messages (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    chat_type   TEXT NOT NULL CHECK (chat_type IN ('sos', 'random')),
    chat_id     UUID NOT NULL,
    sender_id   UUID NOT NULL REFERENCES users(id),
    content     TEXT NOT NULL,
    read_at     TIMESTAMPTZ,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_messages_chat ON messages(chat_type, chat_id, created_at);
CREATE INDEX idx_messages_sender ON messages(sender_id);

-- Reports
CREATE TABLE reports (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reporter_id      UUID NOT NULL REFERENCES users(id),
    reported_user_id UUID NOT NULL REFERENCES users(id),
    chat_type        TEXT,
    chat_id          UUID,
    reason           TEXT NOT NULL,
    status           TEXT NOT NULL DEFAULT 'pending' CHECK (status IN ('pending', 'reviewed', 'resolved')),
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Blocked users
CREATE TABLE blocked_users (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    blocker_id  UUID NOT NULL REFERENCES users(id),
    blocked_id  UUID NOT NULL REFERENCES users(id),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (blocker_id, blocked_id),
    CHECK (blocker_id != blocked_id)
);

-- Push notification tokens
CREATE TABLE push_tokens (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token       TEXT NOT NULL,
    platform    TEXT NOT NULL CHECK (platform IN ('android', 'ios')),
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (user_id, token)
);

-- ============================================
-- Function: Get available users (timezone-aware)
-- ============================================
CREATE OR REPLACE FUNCTION get_available_users(
    exclude_user_id UUID,
    max_count INTEGER DEFAULT 5
)
RETURNS SETOF UUID AS $$
    SELECT u.id
    FROM users u
    JOIN availability_schedules s
        ON s.user_id = u.id
        AND s.day_of_week = EXTRACT(DOW FROM now() AT TIME ZONE u.timezone)
        AND s.start_time <= (now() AT TIME ZONE u.timezone)::TIME
        AND s.end_time   >= (now() AT TIME ZONE u.timezone)::TIME
    WHERE u.id != exclude_user_id
        AND u.id NOT IN (
            SELECT blocked_id FROM blocked_users WHERE blocker_id = exclude_user_id
            UNION
            SELECT blocker_id FROM blocked_users WHERE blocked_id = exclude_user_id
        )
        AND u.last_seen_at > now() - INTERVAL '15 minutes'
    ORDER BY random()
    LIMIT max_count;
$$ LANGUAGE sql SECURITY DEFINER;

-- ============================================
-- Row Level Security
-- ============================================

-- Enable RLS on all tables
ALTER TABLE users ENABLE ROW LEVEL SECURITY;
ALTER TABLE availability_schedules ENABLE ROW LEVEL SECURITY;
ALTER TABLE sos_sessions ENABLE ROW LEVEL SECURITY;
ALTER TABLE sos_chats ENABLE ROW LEVEL SECURITY;
ALTER TABLE random_chats ENABLE ROW LEVEL SECURITY;
ALTER TABLE messages ENABLE ROW LEVEL SECURITY;
ALTER TABLE reports ENABLE ROW LEVEL SECURITY;
ALTER TABLE blocked_users ENABLE ROW LEVEL SECURITY;
ALTER TABLE push_tokens ENABLE ROW LEVEL SECURITY;

-- Users: anyone can read, only own row can be updated
CREATE POLICY "Users are viewable by authenticated users"
    ON users FOR SELECT TO authenticated USING (true);
CREATE POLICY "Users can update own profile"
    ON users FOR UPDATE TO authenticated USING (auth.uid() = id);
CREATE POLICY "Users can insert own profile"
    ON users FOR INSERT TO authenticated WITH CHECK (auth.uid() = id);

-- Availability: only own schedules
CREATE POLICY "Users manage own availability"
    ON availability_schedules FOR ALL TO authenticated
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

-- SOS Sessions: sender and helpers can view
CREATE POLICY "SOS sessions viewable by sender"
    ON sos_sessions FOR SELECT TO authenticated
    USING (auth.uid() = sender_id);
CREATE POLICY "SOS sessions viewable by helpers"
    ON sos_sessions FOR SELECT TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM sos_chats
            WHERE sos_chats.session_id = sos_sessions.id
            AND sos_chats.helper_id = auth.uid()
        )
    );
CREATE POLICY "Users can create SOS sessions"
    ON sos_sessions FOR INSERT TO authenticated
    WITH CHECK (auth.uid() = sender_id);
CREATE POLICY "Sender can close SOS session"
    ON sos_sessions FOR UPDATE TO authenticated
    USING (auth.uid() = sender_id);

-- SOS Chats: sender of session or helper can view
CREATE POLICY "SOS chats viewable by helper"
    ON sos_chats FOR SELECT TO authenticated
    USING (auth.uid() = helper_id);
CREATE POLICY "SOS chats viewable by session sender"
    ON sos_chats FOR SELECT TO authenticated
    USING (
        EXISTS (
            SELECT 1 FROM sos_sessions
            WHERE sos_sessions.id = sos_chats.session_id
            AND sos_sessions.sender_id = auth.uid()
        )
    );

-- Random Chats: either participant can view
CREATE POLICY "Random chats viewable by participants"
    ON random_chats FOR SELECT TO authenticated
    USING (auth.uid() = user1_id OR auth.uid() = user2_id);
CREATE POLICY "Participants can close random chat"
    ON random_chats FOR UPDATE TO authenticated
    USING (auth.uid() = user1_id OR auth.uid() = user2_id);

-- Messages: participants can read and send
CREATE POLICY "Messages viewable by chat participants"
    ON messages FOR SELECT TO authenticated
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
CREATE POLICY "Chat participants can send messages"
    ON messages FOR INSERT TO authenticated
    WITH CHECK (auth.uid() = sender_id);
CREATE POLICY "Sender can update own messages"
    ON messages FOR UPDATE TO authenticated
    USING (auth.uid() = sender_id);

-- Reports: users can create, only view own
CREATE POLICY "Users can create reports"
    ON reports FOR INSERT TO authenticated
    WITH CHECK (auth.uid() = reporter_id);
CREATE POLICY "Users can view own reports"
    ON reports FOR SELECT TO authenticated
    USING (auth.uid() = reporter_id);

-- Blocked users: manage own blocks
CREATE POLICY "Users manage own blocks"
    ON blocked_users FOR ALL TO authenticated
    USING (auth.uid() = blocker_id)
    WITH CHECK (auth.uid() = blocker_id);

-- Push tokens: manage own tokens
CREATE POLICY "Users manage own push tokens"
    ON push_tokens FOR ALL TO authenticated
    USING (auth.uid() = user_id)
    WITH CHECK (auth.uid() = user_id);

-- ============================================
-- Enable Realtime for messages
-- ============================================
ALTER PUBLICATION supabase_realtime ADD TABLE messages;
ALTER PUBLICATION supabase_realtime ADD TABLE sos_chats;
ALTER PUBLICATION supabase_realtime ADD TABLE random_chats;
