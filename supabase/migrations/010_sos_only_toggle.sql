-- Add SOS-only preference toggle.
-- Users with sos_only = true will not appear in random chat matching
-- but will still be available for SOS requests.

ALTER TABLE users ADD COLUMN sos_only BOOLEAN NOT NULL DEFAULT FALSE;

-- Update get_available_users() to:
--   1. Exclude users with sos_only = true
--   2. Use a 5-hour last_seen window (was 15 minutes)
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
        AND NOT u.sos_only
        AND u.id NOT IN (
            SELECT blocked_id FROM blocked_users WHERE blocker_id = exclude_user_id
            UNION
            SELECT blocker_id FROM blocked_users WHERE blocked_id = exclude_user_id
        )
        AND u.last_seen_at > now() - INTERVAL '5 hours'
    ORDER BY random()
    LIMIT max_count;
$$ LANGUAGE sql SECURITY DEFINER;
