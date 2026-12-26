package github.devops.course.api.modules.products;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import github.devops.course.api.modules.products.dto.ProductDto;
import github.devops.course.api.modules.products.dto.UpdateProductDto;
import java.util.Optional;
import java.util.UUID;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock ProductRepository products;
    @InjectMocks ProductService service;

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final UUID id = UUID.randomUUID();
    private final ProductDto original =
            new ProductDto(id, "Mug", "Ceramic", 100, "https://example.test/mug.jpg");

    @Test
    void patchPreservesOmittedFieldsAndAcceptsZeroPrice() {
        var update =
                mapper.readValue(
                        """
                        {"priceMinor": 0}
                        """,
                        UpdateProductDto.class);
        var expected =
                new ProductDto(id, original.name(), original.description(), 0, original.imageUrl());
        when(products.find(id, true)).thenReturn(Optional.of(original));
        when(products.update(expected)).thenReturn(expected);

        assertThat(service.update(id, update)).isEqualTo(expected);
    }

    @Test
    void explicitNullClearsImage() {
        var update =
                mapper.readValue(
                        """
                        {"imageUrl": null}
                        """,
                        UpdateProductDto.class);
        var expected =
                new ProductDto(
                        id, original.name(), original.description(), original.priceMinor(), null);
        when(products.find(id, true)).thenReturn(Optional.of(original));
        when(products.update(expected)).thenReturn(expected);

        assertThat(service.update(id, update)).isEqualTo(expected);
    }

    @Test
    void patchReplacesAllProvidedFields() {
        var update =
                mapper.readValue(
                        """
                        {"name":"Cup","description":"Glass","priceMinor":200,"imageUrl":"https://example.test/cup.jpg"}
                        """,
                        UpdateProductDto.class);
        var expected = new ProductDto(id, "Cup", "Glass", 200, "https://example.test/cup.jpg");
        when(products.find(id, true)).thenReturn(Optional.of(original));
        when(products.update(expected)).thenReturn(expected);

        assertThat(service.update(id, update)).isEqualTo(expected);
    }

    @Test
    void readMissingProductReturnsNotFound() {
        when(products.find(id, false)).thenReturn(Optional.empty());

        assertNotFound(() -> service.read(id));
    }

    @Test
    void patchMissingProductReturnsNotFoundWithoutWriting() {
        when(products.find(id, true)).thenReturn(Optional.empty());

        assertNotFound(() -> service.update(id, new UpdateProductDto()));
        verify(products, never()).update(any());
    }

    @Test
    void deleteMissingProductReturnsNotFound() {
        when(products.delete(id)).thenReturn(false);

        assertNotFound(() -> service.delete(id));
    }

    private void assertNotFound(ThrowingCallable operation) {
        assertThatThrownBy(operation)
                .isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND));
    }
}
