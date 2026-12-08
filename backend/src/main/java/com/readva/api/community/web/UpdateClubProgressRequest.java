package com.readva.api.community.web;

import jakarta.validation.constraints.Min;

public record UpdateClubProgressRequest(@Min(0) int currentPage, boolean shareProgress) {}
