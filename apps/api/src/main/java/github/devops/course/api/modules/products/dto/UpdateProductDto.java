package github.devops.course.api.modules.products.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import org.hibernate.validator.constraints.CodePointLength;
import tools.jackson.databind.annotation.JsonDeserialize;

// Keep the same record-style accessors as CreateProductDto and ProductDto.
@SuppressWarnings("PMD.AvoidFieldNameMatchingMethodName")
public final class UpdateProductDto {
    @Schema(minLength = 1, maxLength = 120, example = "Ceramic mug")
    @JsonSetter(nulls = Nulls.FAIL)
    @CodePointLength(min = 1, max = 120)
    @Pattern(regexp = "[^\\x00]*")
    private String name;

    @JsonSetter(nulls = Nulls.FAIL)
    @Schema(minLength = 1, maxLength = 2000, example = "A 350 ml mug")
    @CodePointLength(min = 1, max = 2000)
    @Pattern(regexp = "[^\\x00]*")
    private String description;

    @JsonSetter(nulls = Nulls.FAIL)
    @JsonDeserialize(using = PriceDeserializer.class)
    @Schema(
            maximum = "2147483647",
            example = "129900",
            description = "Price in minor currency units.")
    @PositiveOrZero
    private Integer priceMinor;

    @Schema(
            nullable = true,
            format = "uri",
            maxLength = 2048,
            description = "Omit to keep the current image, or send null to remove it.")
    @CodePointLength(max = 2048)
    @AbsoluteUri
    private String imageUrl;

    private boolean imageUrlPresent;

    @JsonSetter("imageUrl")
    void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
        imageUrlPresent = true;
    }

    @JsonProperty("name")
    public String name() {
        return name;
    }

    @JsonProperty("description")
    public String description() {
        return description;
    }

    @JsonProperty("priceMinor")
    public Integer priceMinor() {
        return priceMinor;
    }

    public boolean hasImageUrl() {
        return imageUrlPresent;
    }

    @JsonProperty("imageUrl")
    public String imageUrl() {
        return imageUrl;
    }
}
