ALTER TABLE reading_activity
    ADD COLUMN IF NOT EXISTS shared_note VARCHAR(500);
