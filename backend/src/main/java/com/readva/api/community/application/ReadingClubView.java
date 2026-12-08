package com.readva.api.community.application;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record ReadingClubView(
        UUID id,
        String inviteCode,
        String name,
        String bookTitle,
        String bookAuthor,
        int totalPages,
        LocalDate finishBy,
        int myCurrentPage,
        int pagesPerWeekToFinish,
        boolean owner,
        int memberCount,
        List<Member> members,
        List<Message> messages) {

    public record Member(
            String displayName,
            Integer currentPage,
            boolean sharingProgress,
            boolean me) {}

    public record Message(
            UUID id, String authorName, int pageNumber, String content, Instant createdAt) {}
}
