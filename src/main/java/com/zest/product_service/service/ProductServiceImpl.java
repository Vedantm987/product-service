package com.zest.product_service.service;

import com.zest.product_service.exception.ResourceNotFoundException;
import com.zest.product_service.model.dto.request.ItemRequest;
import com.zest.product_service.model.dto.request.ProductRequest;
import com.zest.product_service.model.dto.response.ItemResponse;
import com.zest.product_service.model.dto.response.ProductResponse;
import com.zest.product_service.model.entity.Item;
import com.zest.product_service.model.entity.Product;
import com.zest.product_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public ProductResponse createProduct(ProductRequest request) {
        Product product = new Product();
        product.setProductName(request.getProductName());

        if (request.getItems() != null) {
            request.getItems().forEach(itemReq -> {
                Item item = new Item();
                item.setQuantity(itemReq.getQuantity());
                product.addItem(item);
            });
        }

        Product saved = productRepository.save(product);
        return toProductResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found with id: " + id));

        return toProductResponse(product);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(this::toProductResponse);
    }


    @Override
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found with id: " + id)
                );

        product.setProductName(request.getProductName());

        // replace items completely
        product.getItems().clear();
        if (request.getItems() != null) {
            request.getItems().forEach(itemReq -> {
                Item item = new Item();
                item.setQuantity(itemReq.getQuantity());
                product.addItem(item);
            });
        }

        Product updated = productRepository.save(product);
        return toProductResponse(updated);
    }

    @Override
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found with id: " + id)
                );

        productRepository.delete(product);
    }

    private ProductResponse toProductResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .productName(product.getProductName())
                .createdOn(product.getCreatedOn())
                .modifiedOn(product.getModifiedOn())
                .items(toItemResponses(product.getItems()))
                .build();
    }

    private List<ItemResponse> toItemResponses(List<Item> items) {
        if (items == null || items.isEmpty()) {
            return List.of();
        }
        return items.stream()
                .map(item -> ItemResponse.builder()
                        .id(item.getId())
                        .quantity(item.getQuantity())
                        .build())
                .collect(Collectors.toList());
    }
}
