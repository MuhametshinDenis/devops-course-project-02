package github.devops.course.api.infra;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import github.devops.course.api.modules.products.dto.CreateProductDto;
import github.devops.course.api.modules.products.dto.UpdateProductDto;
import github.devops.course.api.modules.users.dto.SignUpDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

class JsonConfigurationTest {
    private final JsonMapper mapper = createMapper();

    private JsonMapper createMapper() {
        var builder = JsonMapper.builder();
        new JsonConfiguration().apiJson().customize(builder);
        return builder.build();
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1.5", "1.1", "2147483648", "\"1\"", "true", "[]", "{}"})
    void rejectsNonIntegerOrOutOfRangePrices(String value) {
        String json = "{\"priceMinor\":" + value + "}";

        assertThatThrownBy(() -> mapper.readValue(json, CreateProductDto.class))
                .isInstanceOf(JacksonException.class);
        assertThatThrownBy(() -> mapper.readValue(json, UpdateProductDto.class))
                .isInstanceOf(JacksonException.class);
    }

    @Test
    void acceptsExactIntegralPriceAtUpperLimit() {
        var input =
                mapper.readValue(
                        """
                        {"priceMinor":2147483647.0}
                        """,
                        CreateProductDto.class);

        assertThat(input.priceMinor()).isEqualTo(Integer.MAX_VALUE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"name", "description", "priceMinor"})
    void rejectsExplicitNullForNonNullablePatchFields(String field) {
        String json = "{\"" + field + "\":null}";

        assertThatThrownBy(() -> mapper.readValue(json, UpdateProductDto.class))
                .isInstanceOf(JacksonException.class);
    }

    @Test
    void unknownPropertiesCannotSetImagePresenceFlag() {
        var input =
                mapper.readValue(
                        """
                        {"imageUrlPresent":true,"extra":"ignored"}
                        """,
                        UpdateProductDto.class);

        assertThat(input.hasImageUrl()).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"123456789012", "true", "1.5"})
    void doesNotCoerceNumbersOrBooleansToPasswordText(String value) {
        assertThatThrownBy(() -> mapper.readValue("{\"password\":" + value + "}", SignUpDto.class))
                .isInstanceOf(JacksonException.class);
    }

    @Test
    void rejectsTrailingJson() {
        assertThatThrownBy(() -> mapper.readValue("{} {}", UpdateProductDto.class))
                .isInstanceOf(JacksonException.class);
    }
}
