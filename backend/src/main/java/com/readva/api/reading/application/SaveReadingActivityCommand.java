package com.readva.api.reading.application;

import java.time.Instant;
import java.time.LocalDate;

public record SaveReadingActivityCommand(
        String clientId,
        String bookReference,
        String bookTitle,
        String bookAuthor,
        String bookCategory,
        String actionType,
        int pagesRead,
        int minutesRead,
        String note,
        LocalDate occurredOn,
        boolean sharedToFeed,
        Instant createdAt,
        Instant updatedAt) {}
