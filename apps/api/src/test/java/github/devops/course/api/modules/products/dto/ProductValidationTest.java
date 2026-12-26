package github.devops.course.api.modules.products.dto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.databind.json.JsonMapper;

class ProductValidationTest {
    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Validator VALIDATOR = FACTORY.getValidator();

    @AfterAll
    static void closeFactory() {
        FACTORY.close();
    }

    @Test
    void requiredFieldsAreEnforcedOnlyOnCreation() {
        assertThat(VALIDATOR.validate(new CreateProductDto(null, null, null, null))).hasSize(3);
        assertThat(VALIDATOR.validate(new UpdateProductDto())).isEmpty();
    }

    @Test
    void acceptsMaximumLengthsAndCountsUnicodeCodePoints() {
        var input =
                new CreateProductDto("☕".repeat(120), "🍵".repeat(2000), Integer.MAX_VALUE, null);

        assertThat(VALIDATOR.validate(input)).isEmpty();
    }

    @Test
    void rejectsOverlongTextAndNegativePrice() {
        var input = new CreateProductDto("a".repeat(121), "b".repeat(2001), -1, null);

        assertThat(VALIDATOR.validate(input)).hasSize(3);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "relative/image.jpg", "https://", "https://example.test/a b"})
    void imageMustBeAnAbsoluteUri(String image) {
        assertThat(VALIDATOR.validate(new CreateProductDto("Mug", "Ceramic", 0, image))).hasSize(1);
    }

    @Test
    void patchValidatesOnlyProvidedValues() {
        var input =
                JsonMapper.builder()
                        .build()
                        .readValue(
                                """
                                {"name":"","priceMinor":-1,"imageUrl":"relative"}
                                """,
                                UpdateProductDto.class);

        assertThat(VALIDATOR.validate(input)).hasSize(3);
    }
}
