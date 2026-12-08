package com.readva.api.community.domain;

import com.readva.api.account.domain.ReaderAccount;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reading_club_member", uniqueConstraints =
        @UniqueConstraint(name = "uq_reading_club_member", columnNames = {"club_id", "reader_id"}))
public class ReadingClubMember {
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "club_id", nullable = false)
    private ReadingClub club;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reader_id", nullable = false)
    private ReaderAccount reader;

    @Column(name = "current_page", nullable = false)
    private int currentPage;

    @Column(name = "share_progress", nullable = false)
    private boolean shareProgress;

    @Column(name = "joined_at", nullable = false)
    private Instant joinedAt;

    protected ReadingClubMember() {}

    public ReadingClubMember(ReadingClub club, ReaderAccount reader) {
        this.id = UUID.randomUUID();
        this.club = club;
        this.reader = reader;
        this.currentPage = 0;
        this.shareProgress = false;
        this.joinedAt = Instant.now();
    }

    public void updateProgress(int page, boolean share) {
        this.currentPage = page;
        this.shareProgress = share;
    }

    public UUID getId() { return id; }
    public UUID getClubId() { return club.getId(); }
    public UUID getReaderId() { return reader.getId(); }
    public String getReaderName() { return reader.getDisplayName(); }
    public int getCurrentPage() { return currentPage; }
    public boolean isShareProgress() { return shareProgress; }
    public Instant getJoinedAt() { return joinedAt; }
}
