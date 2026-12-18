package com.example.catservice2.controller;

import com.example.catservice2.DTO.CreateProductRequest;
import com.example.catservice2.model.Category;
import com.example.catservice2.model.Product;
import com.example.catservice2.repository.CategoryRepository;
import com.example.catservice2.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;


@WebMvcTest(ProductController.class)
class ProductControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean // use @MockBean on Spring Boot 3.0–3.3
    private ProductService productService;
    @MockitoBean
    private CategoryRepository categoryRepository;

    @Test
    void returnsProductsAsJson() throws Exception {
        BigDecimal price = new BigDecimal("100");
        Product laptop = new Product();
        laptop.setName("Laptop");
        laptop.setPrice(new BigDecimal("799.99"));
        when(productService.getByMinimumPrice(price))
                .thenReturn(List.of(laptop));

        mockMvc.perform(get("/products/min-price").param("price", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Laptop"));
        verify(productService).getByMinimumPrice(price);
    }
    //Missing price parameter
    @Test
    void missingPriceReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/products/min-price"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(productService);
    }
    //find product by category
    @Test
    void returnsProductsByCategoryId() throws Exception {
        Product product = new Product();
        product.setName("Laptop");
        product.setCategory(new Category(1L, "Computers"));

        //Stubbing product service to get a list of products
        //when identifies the method being called
        //theReturn defines what the mock should return
        when(productService.getByCategoryName("Computers"))
                .thenReturn(List.of(product));

        mockMvc.perform(get("/products/by-category").param("name", "Computers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Laptop"))
                .andExpect(jsonPath("$[0].category.name").value("Computers"));

        verify(productService).getByCategoryName("Computers");
    }
    //Test to mock 'create a product'
    @Test
    void CreateProductReturnsCreated() throws Exception {
        Product keyboard = new Product();
        keyboard.setName("Keyboard");
        keyboard.setPrice(new BigDecimal("79.99"));
        keyboard.setCategory(new Category(2L, "Accessories"));
        when(productService.create(any(CreateProductRequest.class)))
                .thenReturn(keyboard);
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""" 
                            {"name":"Keyboard", "price":79.99, "categoryId":2} 
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Keyboard"))
                .andExpect(jsonPath("$.category.name").value("Accessories"));
        verify(productService).create(any(CreateProductRequest.class));
    }
}