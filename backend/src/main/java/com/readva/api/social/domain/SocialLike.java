package com.readva.api.social.domain;

import com.readva.api.account.domain.ReaderAccount;
import com.readva.api.reading.domain.ReadingActivity;
import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "social_like", uniqueConstraints = @UniqueConstraint(columnNames = {"reader_id", "activity_id"}))
public class SocialLike {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "reader_id") private ReaderAccount reader;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "activity_id") private ReadingActivity activity;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected SocialLike() {}
    public SocialLike(ReaderAccount reader, ReadingActivity activity) {
        this.id = UUID.randomUUID(); this.reader = reader; this.activity = activity; this.createdAt = Instant.now();
    }
}
