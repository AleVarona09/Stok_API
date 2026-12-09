package com.stock_api.stok_api.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no debe ser mayor de 100 caracteres.")
        String name,

        @Size(max = 500, message = "La descripción no debe ser mayor de 500 caracteres.")
        String description
) {
}