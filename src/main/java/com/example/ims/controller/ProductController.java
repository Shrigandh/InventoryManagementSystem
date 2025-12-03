package com.example.ims.controller;

import com.example.ims.model.Product;
import com.example.ims.repository.ProductRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Redirect root to products list
    @GetMapping({"/", "/products"})
    public String viewProducts(Model model) {
        List<Product> products = productRepository.findAll(); // never null
        model.addAttribute("products", products);

        boolean lowStockExists = products.stream()
                .anyMatch(p -> p.getQuantity() != null && p.getThreshold() != null && p.getQuantity() <= p.getThreshold());
        model.addAttribute("lowStockExists", lowStockExists);

        return "products"; // templates/products.html
    }

    // show add form
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("product", new Product());
        return "new_product";
    }

    // save (handles both new and update because save() does upsert)
    @PostMapping("/save")
    public String saveProduct(@ModelAttribute("product") Product product) {
        // basic validation: prevent negative quantities
        if (product.getQuantity() != null && product.getQuantity() < 0) {
            product.setQuantity(0);
        }
        if (product.getThreshold() == null) {
            product.setThreshold(5);
        }
        productRepository.save(product);
        return "redirect:/products";
    }

    // show edit form
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) {
            return "redirect:/products";
        }
        model.addAttribute("product", product);
        return "update_product";
    }

    // delete
    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable("id") Long id) {
        productRepository.deleteById(id);
        return "redirect:/products";
    }
}
