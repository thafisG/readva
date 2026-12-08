package com.readva.api.social.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SocialCommentRequest(@NotBlank @Size(max = 500) String content) {}
