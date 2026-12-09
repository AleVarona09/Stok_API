package com.stock_api.stok_api.product;
import java.math.BigDecimal;

public record ProductResponse (

        String SKU,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        Long categoryId,
        String categoryName

){
    public static ProductResponse from (Product product){
        return new ProductResponse(
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getCategory().getId(),
                product.getCategory().getName()
        );
    }

}
