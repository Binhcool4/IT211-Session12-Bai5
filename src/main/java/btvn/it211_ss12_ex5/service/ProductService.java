package btvn.it211_ss12_ex5.service;

import btvn.it211_ss12_ex5.model.Product;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private final List<Product> products = new ArrayList<>();
    private Long currentId = 1L;

    public ProductService() {
        products.add(new Product(currentId++, "Laptop", 15000000.0, 10));
        products.add(new Product(currentId++, "Mouse", 250000.0, 50));
    }

    public List<Product> getAllProducts() {
        return products;
    }

    public Product getProductById(Long id) {
        return products.stream()
                .filter(product -> product.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Product với id: " + id));
    }

    public Product addProduct(Product product) {
        product.setId(currentId++);
        products.add(product);
        return product;
    }

    public Product updateProduct(Long id, Product newProduct) {
        Product existingProduct = getProductById(id);

        existingProduct.setName(newProduct.getName());
        existingProduct.setPrice(newProduct.getPrice());
        existingProduct.setQuantity(newProduct.getQuantity());

        return existingProduct;
    }

    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        products.remove(product);
    }
}
