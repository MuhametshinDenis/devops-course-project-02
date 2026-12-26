package github.devops.course.api.modules.products;

import github.devops.course.api.modules.authorization.AdminOnly;
import github.devops.course.api.modules.products.dto.CreateProductDto;
import github.devops.course.api.modules.products.dto.ProductDto;
import github.devops.course.api.modules.products.dto.UpdateProductDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/products")
@Tag(name = "Products")
@SecurityRequirement(name = "sessionCookie")
class ProductController {
    private static final String FORBIDDEN =
            "Administrator access is required and cross-origin writes are rejected.";
    private static final String UUID_FORMAT =
            "[a-fA-F0-9]{8}(?:-[a-fA-F0-9]{4}){3}-[a-fA-F0-9]{12}";
    private final ProductService products;

    ProductController(ProductService products) {
        this.products = products;
    }

    @GetMapping
    @Operation(operationId = "ProductsController_list", summary = "List catalog products")
    @ApiResponse(
            responseCode = "200",
            description = "Catalog products.",
            useReturnTypeSchema = true)
    @ApiResponse(
            responseCode = "401",
            description = "A valid session is required.",
            content = @Content)
    List<ProductDto> list() {
        return products.list();
    }

    @GetMapping("/{id}")
    @Operation(operationId = "ProductsController_get", summary = "Read a product")
    @ApiResponse(responseCode = "200", description = "Product details.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid product ID.", content = @Content)
    @ApiResponse(
            responseCode = "401",
            description = "A valid session is required.",
            content = @Content)
    @ApiResponse(responseCode = "404", description = "Product not found.", content = @Content)
    ProductDto read(
            @Parameter(schema = @Schema(format = "uuid"))
                    @PathVariable
                    @Pattern(regexp = UUID_FORMAT)
                    String id) {
        return products.read(UUID.fromString(id));
    }

    @AdminOnly
    @PostMapping
    @Operation(
            operationId = "ProductsController_create",
            summary = "Create a product as an administrator")
    @ApiResponse(responseCode = "201", description = "Product created.", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Invalid product fields.", content = @Content)
    @ApiResponse(
            responseCode = "401",
            description = "A valid session is required.",
            content = @Content)
    @ApiResponse(responseCode = "403", description = FORBIDDEN, content = @Content)
    @ResponseStatus(HttpStatus.CREATED)
    ProductDto create(@Valid @RequestBody CreateProductDto input) {
        return products.create(input);
    }

    @AdminOnly
    @PatchMapping("/{id}")
    @Operation(
            operationId = "ProductsController_update",
            summary = "Update a product as an administrator")
    @ApiResponse(responseCode = "200", description = "Product updated.", useReturnTypeSchema = true)
    @ApiResponse(
            responseCode = "400",
            description = "Invalid product ID or fields.",
            content = @Content)
    @ApiResponse(
            responseCode = "401",
            description = "A valid session is required.",
            content = @Content)
    @ApiResponse(responseCode = "403", description = FORBIDDEN, content = @Content)
    @ApiResponse(responseCode = "404", description = "Product not found.", content = @Content)
    ProductDto update(
            @Parameter(schema = @Schema(format = "uuid"))
                    @PathVariable
                    @Pattern(regexp = UUID_FORMAT)
                    String id,
            @Valid @RequestBody UpdateProductDto input) {
        return products.update(UUID.fromString(id), input);
    }

    @AdminOnly
    @DeleteMapping("/{id}")
    @Operation(
            operationId = "ProductsController_delete",
            summary = "Delete a product as an administrator")
    @ApiResponse(responseCode = "204", description = "Product deleted.")
    @ApiResponse(responseCode = "400", description = "Invalid product ID.", content = @Content)
    @ApiResponse(
            responseCode = "401",
            description = "A valid session is required.",
            content = @Content)
    @ApiResponse(responseCode = "403", description = FORBIDDEN, content = @Content)
    @ApiResponse(responseCode = "404", description = "Product not found.", content = @Content)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(
            @Parameter(schema = @Schema(format = "uuid"))
                    @PathVariable
                    @Pattern(regexp = UUID_FORMAT)
                    String id) {
        products.delete(UUID.fromString(id));
    }
}
