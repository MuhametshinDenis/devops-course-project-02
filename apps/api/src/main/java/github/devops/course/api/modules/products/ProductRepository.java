package github.devops.course.api.modules.products;

import github.devops.course.api.modules.products.dto.CreateProductDto;
import github.devops.course.api.modules.products.dto.ProductDto;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class ProductRepository {
    private final JdbcClient db;

    ProductRepository(JdbcClient db) {
        this.db = db;
    }

    List<ProductDto> list() {
        return db.sql("SELECT * FROM products ORDER BY created_at DESC, id")
                .query(ProductDto.class)
                .list();
    }

    Optional<ProductDto> find(UUID id, boolean lock) {
        String sql = "SELECT * FROM products WHERE id = ?" + (lock ? " FOR UPDATE" : "");
        return db.sql(sql).param(id).query(ProductDto.class).optional();
    }

    ProductDto insert(CreateProductDto product) {
        return db.sql(
                        """
                        INSERT INTO products (name, description, price_minor, image_url)
                        VALUES (?, ?, ?, ?) RETURNING *
                        """)
                .params(
                        product.name(),
                        product.description(),
                        product.priceMinor(),
                        product.imageUrl())
                .query(ProductDto.class)
                .single();
    }

    ProductDto update(ProductDto product) {
        return db.sql(
                        """
                        UPDATE products SET name = ?, description = ?, price_minor = ?, image_url = ?
                        WHERE id = ? RETURNING *
                        """)
                .params(
                        product.name(),
                        product.description(),
                        product.priceMinor(),
                        product.imageUrl(),
                        product.id())
                .query(ProductDto.class)
                .single();
    }

    boolean delete(UUID id) {
        return db.sql("DELETE FROM products WHERE id = ?").param(id).update() != 0;
    }
}
