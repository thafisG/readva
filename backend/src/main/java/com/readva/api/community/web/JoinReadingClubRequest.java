package com.readva.api.community.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JoinReadingClubRequest(@NotBlank @Size(max = 12) String inviteCode) {}
