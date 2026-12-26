package github.devops.course.api.modules.products.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import org.hibernate.validator.constraints.CodePointLength;
import tools.jackson.databind.annotation.JsonDeserialize;

public record CreateProductDto(
        @Schema(minLength = 1, maxLength = 120, example = "Ceramic mug")
                @NotNull
                @CodePointLength(min = 1, max = 120)
                @Pattern(regexp = "[^\\x00]*")
                String name,
        @Schema(minLength = 1, maxLength = 2000, example = "A 350 ml mug")
                @NotNull
                @CodePointLength(min = 1, max = 2000)
                @Pattern(regexp = "[^\\x00]*")
                String description,
        @Schema(
                        maximum = "2147483647",
                        example = "129900",
                        description = "Price in minor currency units.")
                @NotNull
                @PositiveOrZero
                @JsonDeserialize(using = PriceDeserializer.class)
                Integer priceMinor,
        @Schema(nullable = true, format = "uri", maxLength = 2048)
                @CodePointLength(max = 2048)
                @AbsoluteUri
                String imageUrl) {}
