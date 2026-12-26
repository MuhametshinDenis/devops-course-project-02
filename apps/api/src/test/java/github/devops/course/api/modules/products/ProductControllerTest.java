package github.devops.course.api.modules.products;

import static org.assertj.core.api.Assertions.assertThat;

import github.devops.course.api.modules.authorization.AdminOnly;
import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;

class ProductControllerTest {
    @Test
    void onlyCatalogWritesRequireAdministratorRole() {
        assertThat(ProductController.class.getDeclaredMethods())
                .filteredOn(method -> method.isAnnotationPresent(AdminOnly.class))
                .extracting(Method::getName)
                .containsExactlyInAnyOrder("create", "update", "delete");
    }
}
