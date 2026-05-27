package btvn.it211_ss12_ex5.controller;

import btvn.it211_ss12_ex5.model.Product;
import btvn.it211_ss12_ex5.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    private final MockMvc mockMvc;
    private final ObjectMapper objectMapper;

    @MockitoBean
    private ProductService productService;

    @Autowired
    ProductControllerTest(MockMvc mockMvc, ObjectMapper objectMapper) {
        this.mockMvc = mockMvc;
        this.objectMapper = objectMapper;
    }

    @Test
    void getAll_ReturnHttp200AndJsonArray() throws Exception {
        Mockito.when(productService.getAllProducts()).thenReturn(Arrays.asList(
                new Product(1L, "Laptop", 15000000.0, 10),
                new Product(2L, "Mouse", 250000.0, 50)
        ));

        mockMvc.perform(get("/api/products")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void getById_NotFound_ReturnHttp404() throws Exception {
        Mockito.when(productService.getProductById(999L))
                .thenThrow(new RuntimeException("Không tìm thấy Product với id: 999"));

        mockMvc.perform(get("/api/products/999")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void post_ReturnHttp201AndBodyContainsId() throws Exception {
        Product requestProduct = new Product(null, "Keyboard", 700000.0, 20);
        Product responseProduct = new Product(3L, "Keyboard", 700000.0, 20);

        Mockito.when(productService.addProduct(any(Product.class))).thenReturn(responseProduct);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestProduct)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.id").value(3));
    }

    @Test
    void delete_ReturnHttp204NoContent() throws Exception {
        Mockito.doNothing().when(productService).deleteProduct(1L);

        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void getById_Found_ReturnHttp200() throws Exception {
        Mockito.when(productService.getProductById(1L))
                .thenReturn(new Product(1L, "Laptop", 15000000.0, 10));

        mockMvc.perform(get("/api/products/1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Laptop"));
    }
}
