package com.readva.api.community.domain;

import com.readva.api.account.domain.ReaderAccount;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reading_club")
public class ReadingClub {
    @Id
    private UUID id;

    @Column(name = "invite_code", nullable = false, unique = true, length = 12)
    private String inviteCode;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(name = "book_title", nullable = false, length = 240)
    private String bookTitle;

    @Column(name = "book_author", nullable = false, length = 160)
    private String bookAuthor;

    @Column(name = "total_pages", nullable = false)
    private int totalPages;

    @Column(name = "finish_by", nullable = false)
    private LocalDate finishBy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_reader_id", nullable = false)
    private ReaderAccount owner;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ReadingClub() {}

    public ReadingClub(
            String inviteCode,
            String name,
            String bookTitle,
            String bookAuthor,
            int totalPages,
            LocalDate finishBy,
            ReaderAccount owner) {
        this.id = UUID.randomUUID();
        this.inviteCode = inviteCode;
        this.name = name;
        this.bookTitle = bookTitle;
        this.bookAuthor = bookAuthor;
        this.totalPages = totalPages;
        this.finishBy = finishBy;
        this.owner = owner;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getInviteCode() { return inviteCode; }
    public String getName() { return name; }
    public String getBookTitle() { return bookTitle; }
    public String getBookAuthor() { return bookAuthor; }
    public int getTotalPages() { return totalPages; }
    public LocalDate getFinishBy() { return finishBy; }
    public UUID getOwnerId() { return owner.getId(); }
    public Instant getCreatedAt() { return createdAt; }
}
