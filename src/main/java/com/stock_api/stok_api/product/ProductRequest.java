package com.stock_api.stok_api.product;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(

        @NotBlank(message = "El SKU no debe estar vacio ni en blanco.")
        @Size(max = 50, message = "El SKU no debe ser mayor de 50 caracteres.")
        String sku,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El nombre no debe ser mayor de 150 caracteres.")
        String name,

        @Size(max = 500, message = "La descripción no debe ser mayor de 500 caracteres.")
        String description,

        @NotNull(message = "El precio es obligatorio.")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor que 0.")
        @Digits(
                integer = 100,
                fraction = 2,
                message = "El precio admite hasta 3 enteros y 2 decimales.")
        BigDecimal price,

        @NotNull(message = "La cantidad del stock inicial es obligatorio.")
        @Min(value = 0, message = "La cantidad inicial debe ser mayor a 0.")
        Integer stock,

        @NotNull(message = "El stock mínimo es obligatorio.")
        @Min(value = 0, message = "El stock minimo debe ser mayor a 0.")
        Integer minStock,

        @NotNull(message = "La categoria a la que pertenece el producto es obligatoria.")
        @Positive(message = "El id de categoria debe ser positivo.")
        Long categoryId
) {
}
