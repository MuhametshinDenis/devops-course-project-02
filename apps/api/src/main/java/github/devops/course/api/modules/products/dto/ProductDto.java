package github.devops.course.api.modules.products.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

public record ProductDto(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) UUID id,
        @Schema(
                        requiredMode = Schema.RequiredMode.REQUIRED,
                        minLength = 1,
                        maxLength = 120,
                        example = "Ceramic mug")
                String name,
        @Schema(
                        requiredMode = Schema.RequiredMode.REQUIRED,
                        minLength = 1,
                        maxLength = 2000,
                        example = "A 350 ml mug")
                String description,
        @Schema(
                        requiredMode = Schema.RequiredMode.REQUIRED,
                        minimum = "0",
                        maximum = "2147483647",
                        example = "129900",
                        description = "Price in minor currency units.")
                int priceMinor,
        @Schema(
                        requiredMode = Schema.RequiredMode.REQUIRED,
                        nullable = true,
                        format = "uri",
                        maxLength = 2048)
                String imageUrl) {}
