package com.zest.product_service.controller;

import com.zest.product_service.exception.GlobalExceptionHandler;
import com.zest.product_service.exception.ResourceNotFoundException;
import com.zest.product_service.model.dto.response.ProductResponse;
import com.zest.product_service.security.JwtAuthenticationFilter;
import com.zest.product_service.security.JwtUtil;
import com.zest.product_service.service.ProductService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @MockBean
    private JwtUtil jwtUtil;


    @Test
    void shouldReturnProductById() throws Exception {

        ProductResponse response = ProductResponse.builder()
                .id(1L)
                .productName("Apple")
                .createdOn(Instant.now())
                .modifiedOn(Instant.now())
                .items(List.of())
                .build();

        Mockito.when(productService.getProductById(1L))
                .thenReturn(response);

        mockMvc.perform(
                        get("/products/{id}", 1L)
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.productName").value("Apple"));
    }

    @Test
    void shouldReturn404WhenProductNotFound() throws Exception {

        Mockito.when(productService.getProductById(1L))
                .thenThrow(new ResourceNotFoundException("Product not found"));

        mockMvc.perform(
                        get("/products/{id}", 1L)
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isNotFound());
    }
}
