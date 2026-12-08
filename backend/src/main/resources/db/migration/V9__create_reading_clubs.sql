CREATE TABLE reading_club (
    id UUID PRIMARY KEY,
    invite_code VARCHAR(12) NOT NULL UNIQUE,
    name VARCHAR(80) NOT NULL,
    book_title VARCHAR(240) NOT NULL,
    book_author VARCHAR(160) NOT NULL,
    total_pages INTEGER NOT NULL,
    finish_by DATE NOT NULL,
    owner_reader_id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_reading_club_owner
        FOREIGN KEY (owner_reader_id) REFERENCES reader_account (id) ON DELETE CASCADE,
    CONSTRAINT ck_reading_club_total_pages CHECK (total_pages > 0)
);

CREATE TABLE reading_club_member (
    id UUID PRIMARY KEY,
    club_id UUID NOT NULL,
    reader_id UUID NOT NULL,
    current_page INTEGER NOT NULL DEFAULT 0,
    share_progress BOOLEAN NOT NULL DEFAULT FALSE,
    joined_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_reading_club_member_club
        FOREIGN KEY (club_id) REFERENCES reading_club (id) ON DELETE CASCADE,
    CONSTRAINT fk_reading_club_member_reader
        FOREIGN KEY (reader_id) REFERENCES reader_account (id) ON DELETE CASCADE,
    CONSTRAINT uq_reading_club_member UNIQUE (club_id, reader_id),
    CONSTRAINT ck_reading_club_member_page CHECK (current_page >= 0)
);

CREATE INDEX idx_reading_club_member_reader ON reading_club_member (reader_id, joined_at DESC);

CREATE TABLE reading_club_message (
    id UUID PRIMARY KEY,
    club_id UUID NOT NULL,
    reader_id UUID NOT NULL,
    page_number INTEGER NOT NULL DEFAULT 0,
    content VARCHAR(1000) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_reading_club_message_club
        FOREIGN KEY (club_id) REFERENCES reading_club (id) ON DELETE CASCADE,
    CONSTRAINT fk_reading_club_message_reader
        FOREIGN KEY (reader_id) REFERENCES reader_account (id) ON DELETE CASCADE,
    CONSTRAINT ck_reading_club_message_page CHECK (page_number >= 0)
);

CREATE INDEX idx_reading_club_message_spoiler_gate
    ON reading_club_message (club_id, page_number, created_at DESC);
