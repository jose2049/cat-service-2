package com.example.catservice2.service;

import com.example.catservice2.model.Product;
import com.example.catservice2.repository.CategoryRepository;
import com.example.catservice2.repository.ProductRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
}
