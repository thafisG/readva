package com.readva.api.community.web;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostClubMessageRequest(
        @Min(0) int pageNumber, @NotBlank @Size(max = 1000) String content) {}
