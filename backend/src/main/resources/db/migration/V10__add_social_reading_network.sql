ALTER TABLE reader_account ADD COLUMN username VARCHAR(30);

UPDATE reader_account
SET username = 'leitor_' || LOWER(SUBSTRING(REPLACE(CAST(id AS VARCHAR), '-', ''), 1, 10));

ALTER TABLE reader_account ALTER COLUMN username SET NOT NULL;
ALTER TABLE reader_account ADD CONSTRAINT uq_reader_account_username UNIQUE (username);

ALTER TABLE reading_activity ADD COLUMN shared_to_feed BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE reading_activity ADD COLUMN shared_note VARCHAR(500);
CREATE INDEX idx_reading_activity_shared_feed
    ON reading_activity (reader_id, shared_to_feed, created_at DESC);

CREATE TABLE social_follow (
    id UUID PRIMARY KEY,
    follower_id UUID NOT NULL,
    followed_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_social_follow UNIQUE (follower_id, followed_id),
    CONSTRAINT fk_social_follow_follower FOREIGN KEY (follower_id) REFERENCES reader_account (id) ON DELETE CASCADE,
    CONSTRAINT fk_social_follow_followed FOREIGN KEY (followed_id) REFERENCES reader_account (id) ON DELETE CASCADE,
    CONSTRAINT ck_social_follow_not_self CHECK (follower_id <> followed_id)
);

CREATE INDEX idx_social_follow_followed ON social_follow (followed_id, follower_id);

CREATE TABLE social_like (
    id UUID PRIMARY KEY,
    reader_id UUID NOT NULL,
    activity_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uq_social_like UNIQUE (reader_id, activity_id),
    CONSTRAINT fk_social_like_reader FOREIGN KEY (reader_id) REFERENCES reader_account (id) ON DELETE CASCADE,
    CONSTRAINT fk_social_like_activity FOREIGN KEY (activity_id) REFERENCES reading_activity (id) ON DELETE CASCADE
);

CREATE TABLE social_comment (
    id UUID PRIMARY KEY,
    reader_id UUID NOT NULL,
    activity_id UUID NOT NULL,
    content VARCHAR(500) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_social_comment_reader FOREIGN KEY (reader_id) REFERENCES reader_account (id) ON DELETE CASCADE,
    CONSTRAINT fk_social_comment_activity FOREIGN KEY (activity_id) REFERENCES reading_activity (id) ON DELETE CASCADE
);

CREATE INDEX idx_social_comment_activity ON social_comment (activity_id, created_at);
