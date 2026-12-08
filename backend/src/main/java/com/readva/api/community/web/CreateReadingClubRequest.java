package com.readva.api.community.web;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateReadingClubRequest(
        @NotBlank @Size(max = 80) String name,
        @NotBlank @Size(max = 240) String bookTitle,
        @NotBlank @Size(max = 160) String bookAuthor,
        @Min(1) int totalPages,
        @NotNull @Future LocalDate finishBy) {}
