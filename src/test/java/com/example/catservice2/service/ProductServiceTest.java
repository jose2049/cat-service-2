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
        when(productRepository.findByMinimumPrice(price))
                .thenReturn(List.of(laptop));

        List<Product> result = productService.getByMinimumPrice(price);

        assertEquals(1, result.size());
        assertEquals("Laptop", result.get(0).getName());
        verify(productRepository).findByMinimumPrice(price);
    }
}
