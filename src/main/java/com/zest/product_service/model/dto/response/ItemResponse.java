package com.zest.product_service.model.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ItemResponse {

    private Long id;
    private Integer quantity;
}

