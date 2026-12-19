package com.stock_api.stok_api.product;

import java.math.BigDecimal;

public record ProductResponse(

        String sku,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        Integer minStock,
        Long categoryId,
        String categoryName,
        Long version

) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getMinStock(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getVersion()
        );
    }

}
