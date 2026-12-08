package com.readva.api.social.domain;

import com.readva.api.account.domain.ReaderAccount;
import com.readva.api.reading.domain.ReadingActivity;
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
@Table(name = "social_comment")
public class SocialComment {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "reader_id") private ReaderAccount reader;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "activity_id") private ReadingActivity activity;
    @Column(nullable = false, length = 500) private String content;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected SocialComment() {}
    public SocialComment(ReaderAccount reader, ReadingActivity activity, String content) {
        this.id = UUID.randomUUID(); this.reader = reader; this.activity = activity; this.content = content; this.createdAt = Instant.now();
    }
    public UUID getId() { return id; }
    public String getAuthorName() { return reader.getDisplayName(); }
    public String getUsername() { return reader.getUsername(); }
    public String getContent() { return content; }
    public Instant getCreatedAt() { return createdAt; }
}
