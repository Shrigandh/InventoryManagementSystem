package com.example.ims.service;

import com.example.ims.model.Product;
import com.example.ims.repository.ProductRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository repo;
    public ProductService(ProductRepository repo) { this.repo = repo; }

    public List<Product> getAllProducts() { return repo.findAll(); }

    public Product saveProduct(Product product) {
        if (product.getQuantity() != null && product.getQuantity() < 0)
            throw new IllegalArgumentException("Quantity cannot be negative");
        return repo.save(product);
    }

    public Product getProductById(Long id) { return repo.findById(id).orElse(null); }

    public void deleteProduct(Long id) { repo.deleteById(id); }

    public List<Product> getLowStockProducts() {
        return repo.findByQuantityLessThanEqual(5);
    }
}

