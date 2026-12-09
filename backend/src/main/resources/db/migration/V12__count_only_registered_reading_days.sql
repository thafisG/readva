DELETE FROM streak_day
WHERE NOT EXISTS (
    SELECT 1
    FROM reading_activity
    WHERE reading_activity.reader_id = streak_day.reader_id
      AND reading_activity.occurred_on = streak_day.streak_date
      AND reading_activity.action_type = 'PROGRESS'
      AND (reading_activity.pages_read > 0 OR reading_activity.minutes_read > 0)
);

ALTER TABLE streak_day DROP COLUMN manual;
