package com.example.catservice2.controller;

import com.example.catservice2.DTO.CreateProductRequest;
import com.example.catservice2.model.Category;
import com.example.catservice2.model.Product;
import com.example.catservice2.repository.CategoryRepository;
import com.example.catservice2.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductService service;
    private final CategoryRepository categoryRepository;

    public ProductController(ProductService service,  CategoryRepository categoryRepository) {
        this.service = service;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public List<Product> getProducts() {
        return service.getAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@RequestBody CreateProductRequest request) {
        return service.create(request);
    }

    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @GetMapping("/min-price")
    public List<Product>getByMinimumPrice(@RequestParam("price") BigDecimal price) {
        return service.getByMinimumPrice(price);
    }

    @GetMapping("/by-category")
    public List<Product> getByCategory(
            @RequestParam("name") String categoryName) {

        return service.getByCategoryName(categoryName);
    }
    @GetMapping("/categories")
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }
}
