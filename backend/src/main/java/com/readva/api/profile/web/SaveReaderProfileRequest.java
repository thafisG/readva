package com.readva.api.profile.web;

import com.readva.api.profile.application.SaveReaderProfileCommand;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record SaveReaderProfileRequest(
        @NotBlank @Size(max = 100) String displayName,
        @Pattern(regexp = "^@?[A-Za-z0-9_]{3,30}$") String username,
        @Size(max = 280) String bio,
        @Valid AvatarConfigurationRequest avatar) {
    SaveReaderProfileCommand toCommand() {
        return new SaveReaderProfileCommand(
                displayName, username, bio, avatar == null ? null : avatar.toDomain());
    }
}
