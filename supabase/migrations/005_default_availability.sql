-- Auto-create 24/7 availability for new users
CREATE OR REPLACE FUNCTION create_default_availability()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO availability_schedules (user_id, day_of_week, start_time, end_time)
    VALUES
        (NEW.id, 0, '00:00:00', '23:59:59'),
        (NEW.id, 1, '00:00:00', '23:59:59'),
        (NEW.id, 2, '00:00:00', '23:59:59'),
        (NEW.id, 3, '00:00:00', '23:59:59'),
        (NEW.id, 4, '00:00:00', '23:59:59'),
        (NEW.id, 5, '00:00:00', '23:59:59'),
        (NEW.id, 6, '00:00:00', '23:59:59');
    RETURN NEW;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

CREATE TRIGGER trg_default_availability
    AFTER INSERT ON users
    FOR EACH ROW
    EXECUTE FUNCTION create_default_availability();

-- Backfill existing users who have no availability schedules
INSERT INTO availability_schedules (user_id, day_of_week, start_time, end_time)
SELECT u.id, d.dow, '00:00:00'::TIME, '23:59:59'::TIME
FROM users u
CROSS JOIN (VALUES (0),(1),(2),(3),(4),(5),(6)) AS d(dow)
WHERE NOT EXISTS (
    SELECT 1 FROM availability_schedules a
    WHERE a.user_id = u.id AND a.day_of_week = d.dow
);
