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
