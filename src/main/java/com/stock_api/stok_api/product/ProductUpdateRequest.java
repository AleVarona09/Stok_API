package com.stock_api.stok_api.product;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductUpdateRequest(

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 150, message = "El nombre no debe ser mayor de 150 caracteres.")
        String name,

        @Size(max = 500, message = "La descripción no debe ser mayor de 500 caracteres.")
        String description,

        @NotNull(message = "El precio es obligatorio.")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor que 0.")
        @Digits(integer = 10, fraction = 2,
                message = "El precio admite hasta 10 enteros y 2 decimales.")
        BigDecimal price,

        @NotNull(message = "El stock es obligatorio.")
        @Min(value = 0, message = "El stock debe ser mayor o igual a 0.")
        Integer stock,

        @NotNull(message = "El stock mínimo es obligatorio.")
        @Min(value = 0, message = "El stock mínimo debe ser mayor o igual a 0.")
        Integer minStock,

        @NotNull(message = "La categoría es obligatoria.")
        @Positive(message = "El id de categoría debe ser positivo.")
        Long categoryId,

        @NotNull(message = "La versión es obligatoria.")
        Long version
) {
}