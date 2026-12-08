package com.readva.api.community.domain;

import com.readva.api.account.domain.ReaderAccount;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reading_club_message")
public class ReadingClubMessage {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "club_id", nullable = false)
    private ReadingClub club;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reader_id", nullable = false)
    private ReaderAccount reader;

    @Column(name = "page_number", nullable = false)
    private int pageNumber;

    @Column(nullable = false, length = 1000)
    private String content;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ReadingClubMessage() {}

    public ReadingClubMessage(ReadingClub club, ReaderAccount reader, int pageNumber, String content) {
        this.id = UUID.randomUUID();
        this.club = club;
        this.reader = reader;
        this.pageNumber = pageNumber;
        this.content = content;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getClubId() { return club.getId(); }
    public String getAuthorName() { return reader.getDisplayName(); }
    public int getPageNumber() { return pageNumber; }
    public String getContent() { return content; }
    public Instant getCreatedAt() { return createdAt; }
}
