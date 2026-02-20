package com.zest.product_service.service;

import com.zest.product_service.exception.ResourceNotFoundException;
import com.zest.product_service.model.dto.request.ProductRequest;
import com.zest.product_service.model.dto.response.ProductResponse;
import com.zest.product_service.model.entity.Product;
import com.zest.product_service.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    @Test
    void shouldCreateProduct() {
        Product product = Product.builder()
                .productName("Apple")
                .build();

        when(productRepository.save(any(Product.class)))
                .thenReturn(product);

        ProductResponse response =
                productService.createProduct(
                        new ProductRequest("Apple", List.of())
                );

        assertEquals("Apple", response.getProductName());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void shouldThrowWhenProductNotFound() {
        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductById(1L)
        );
    }
}
