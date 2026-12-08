package com.readva.api.social.application;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public final class SocialView {
    private SocialView() {}
    public record User(UUID id, String username, String displayName, boolean following, long followers, long followingCount) {}
    public record Comment(UUID id, String authorName, String username, String content, Instant createdAt) {}
    public record Post(String id, UUID authorId, String username, String authorName, String bookTitle,
            String bookAuthor, int pagesRead, int minutesRead, String note, LocalDate occurredOn,
            Instant createdAt, long likes, boolean likedByMe, List<Comment> comments) {}
}
