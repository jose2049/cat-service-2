package com.example.catservice2.service;

import com.example.catservice2.DTO.CreateProductRequest;
import com.example.catservice2.model.Category;
import com.example.catservice2.model.Product;
import com.example.catservice2.repository.CategoryRepository;
import com.example.catservice2.repository.ProductRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock
    private ProductRepository productRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @InjectMocks
    private ProductService productService;

    @Test
    void returnsProductsAboveMinimumPrice() {
        BigDecimal price = new BigDecimal("100");
        Product laptop = new Product();
        laptop.setName("Laptop");
        laptop.setPrice(new BigDecimal("799.99"));
        //if service asks you to for products with min price of 100 then return laptop
        when(productRepository.findByMinimumPrice(price))
                .thenReturn(List.of(laptop));
        // The service asks the fake repository for products, and the fake repository returns our laptop.
        List<Product> result = productService.getByMinimumPrice(price);

        assertEquals(1, result.size());
        assertEquals("Laptop", result.get(0).getName());
        verify(productRepository).findByMinimumPrice(price);
    }
    //Adding a third method to mock no matching products
    @Test
    void returnsEmptyListWhenNoProductsQualify() {
        //So here I am testing what happens when a list of return is an empty list of results where the min price is 5000.
        //testing what happens when you request products with a minimum price of €5,000 and the repository returns no products.
        //Set the minimum price
        BigDecimal price = new BigDecimal("5000");
        //Return a predefined data (0) ?
        when(productRepository.findByMinimumPrice(price))
        .thenReturn(List.of());
        // call the service?
        List<Product> result = productService.getByMinimumPrice(price);
        //check that the result is empty
        assertEquals(0, result.size());
        //verify the exact repository call
        verify(productRepository).findByMinimumPrice(price);
    }
    @Test
    void createsProductWithExistingCategory() {
        Category category = new Category(2L, "Accessories");
        CreateProductRequest request = new CreateProductRequest(
                "Keyboard", new BigDecimal("79.99"), 2L);

        when(categoryRepository.findById(2L))
                .thenReturn(Optional.of(category));

        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Product result = productService.create(request);

        assertEquals("Keyboard", result.getName());
        assertEquals(new BigDecimal("79.99"), result.getPrice());
        assertSame(category, result.getCategory());
        verify(categoryRepository).findById(2L);
        verify(productRepository).save(result);
    }
    //Reject an unknown category
    @Test
    void rejectsUnknownCategory(){
        //Category category = new Category(2L, "Accessories");
        CreateProductRequest request = new CreateProductRequest("Keyboard", new BigDecimal(299.99),
                999999L);

        when(categoryRepository.findById(999999L))
                .thenReturn(Optional.empty());

        ResponseStatusException response = assertThrows(
                ResponseStatusException.class,
                () -> productService.create(request)
        );

        response.getStatusCode();
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        verify(categoryRepository).findById(999999L);
        verify(productRepository, never()).save(any(Product.class));
    }
}
