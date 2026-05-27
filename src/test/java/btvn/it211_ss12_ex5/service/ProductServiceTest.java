package btvn.it211_ss12_ex5.service;

import btvn.it211_ss12_ex5.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService();
    }

    @Test
    void getAll_ReturnNonEmptyList() {
        List<Product> products = productService.getAllProducts();

        assertNotNull(products);
        assertFalse(products.isEmpty());
    }

    @Test
    void getById_Found_ReturnCorrectProduct() {
        Product product = productService.getProductById(1L);

        assertNotNull(product);
        assertEquals(1L, product.getId());
        assertEquals("Laptop", product.getName());
    }

    @Test
    void getById_NotFound_ThrowRuntimeException() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            productService.getProductById(999L);
        });

        assertEquals("Không tìm thấy Product với id: 999", exception.getMessage());
    }

    @Test
    void addProduct_Success_IdGenerated() {
        Product product = new Product(null, "Keyboard", 700000.0, 20);

        Product createdProduct = productService.addProduct(product);

        assertNotNull(createdProduct.getId());
        assertEquals(3L, createdProduct.getId());
        assertEquals("Keyboard", createdProduct.getName());
        assertEquals(3, productService.getAllProducts().size());
    }

    @Test
    void deleteProduct_Success_SizeDecrease() {
        int sizeBefore = productService.getAllProducts().size();

        productService.deleteProduct(1L);

        int sizeAfter = productService.getAllProducts().size();

        assertEquals(sizeBefore - 1, sizeAfter);
        assertThrows(RuntimeException.class, () -> productService.getProductById(1L));
    }

    @Test
    void updateProduct_Success() {
        Product newProduct = new Product(null, "Laptop Gaming", 25000000.0, 5);

        Product updatedProduct = productService.updateProduct(1L, newProduct);

        assertEquals(1L, updatedProduct.getId());
        assertEquals("Laptop Gaming", updatedProduct.getName());
        assertEquals(25000000.0, updatedProduct.getPrice());
        assertEquals(5, updatedProduct.getQuantity());
    }
}
