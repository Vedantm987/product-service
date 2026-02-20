package com.zest.product_service.model.dto.response;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
@Builder
public class ProductResponse {

    private Long id;
    private String productName;
    private Instant createdOn;
    private Instant modifiedOn;
    private List<ItemResponse> items;
}

