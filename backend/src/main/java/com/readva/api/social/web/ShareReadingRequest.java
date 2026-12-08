package com.readva.api.social.web;

import jakarta.validation.constraints.Size;

public record ShareReadingRequest(boolean shared, @Size(max = 500) String caption) {}
