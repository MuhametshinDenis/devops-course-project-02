package github.devops.course.api.modules.users.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

public record UserProfileDto(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
        @Schema(
                        requiredMode = Schema.RequiredMode.REQUIRED,
                        format = "email",
                        example = "user@example.com")
                String email,
        @Schema(
                        requiredMode = Schema.RequiredMode.REQUIRED,
                        allowableValues = {"CUSTOMER", "ADMIN"})
                String role) {}
