package github.devops.course.api.modules.products;

import github.devops.course.api.modules.products.dto.CreateProductDto;
import github.devops.course.api.modules.products.dto.ProductDto;
import github.devops.course.api.modules.products.dto.UpdateProductDto;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class ProductService {
    private final ProductRepository products;

    ProductService(ProductRepository products) {
        this.products = products;
    }

    List<ProductDto> list() {
        return products.list();
    }

    ProductDto read(UUID id) {
        return products.find(id, false).orElseThrow(this::notFound);
    }

    ProductDto create(CreateProductDto input) {
        return products.insert(input);
    }

    @Transactional
    public ProductDto update(UUID id, UpdateProductDto input) {
        ProductDto previous = products.find(id, true).orElseThrow(this::notFound);
        return products.update(
                new ProductDto(
                        id,
                        input.name() == null ? previous.name() : input.name(),
                        input.description() == null ? previous.description() : input.description(),
                        input.priceMinor() == null ? previous.priceMinor() : input.priceMinor(),
                        input.hasImageUrl() ? input.imageUrl() : previous.imageUrl()));
    }

    void delete(UUID id) {
        if (!products.delete(id)) {
            throw notFound();
        }
    }

    private ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
