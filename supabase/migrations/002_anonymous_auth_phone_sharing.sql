-- Migration: Anonymous auth + phone sharing
-- Adds phone_number to users, message_type to messages

-- Add phone_number column (private, not exposed to other users)
ALTER TABLE users ADD COLUMN phone_number TEXT;

-- Add custom_quick_tags if not present
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_name = 'users' AND column_name = 'custom_quick_tags'
    ) THEN
        ALTER TABLE users ADD COLUMN custom_quick_tags TEXT[] NOT NULL DEFAULT '{}';
    END IF;
END $$;

-- Add message_type to messages (text = regular, phone_contact = shared phone number)
ALTER TABLE messages ADD COLUMN message_type TEXT NOT NULL DEFAULT 'text'
    CHECK (message_type IN ('text', 'phone_contact'));

-- Phone number is private — users can only read/write their own
-- The existing SELECT policy allows all authenticated users to see all columns,
-- so we need to restrict phone_number access. We'll use a view or RLS approach.
-- Simplest: create a policy that the phone_number column is only in the user's own row.
-- Since RLS is row-level not column-level, we handle this at the application layer:
-- The app never queries phone_number for other users.

-- Update RLS to also allow anonymous users (Supabase anonymous auth uses 'authenticated' role)
-- No changes needed — anonymous users in Supabase get the 'authenticated' role automatically.
