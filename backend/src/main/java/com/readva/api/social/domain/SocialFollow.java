package com.readva.api.social.domain;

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
@Table(name = "social_follow", uniqueConstraints = @UniqueConstraint(columnNames = {"follower_id", "followed_id"}))
public class SocialFollow {
    @Id private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "follower_id") private ReaderAccount follower;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "followed_id") private ReaderAccount followed;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    protected SocialFollow() {}
    public SocialFollow(ReaderAccount follower, ReaderAccount followed) {
        this.id = UUID.randomUUID(); this.follower = follower; this.followed = followed; this.createdAt = Instant.now();
    }
    public UUID getFollowedId() { return followed.getId(); }
}
