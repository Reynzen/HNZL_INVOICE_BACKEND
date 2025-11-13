package com.telegram.invoice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceItemDTO {
    private Long id;

    @NotBlank(message = "Description is required")
    private String description;

    @Positive(message = "Quantity must be positive")
    private Integer quantity;

    @Positive(message = "Unit price must be positive")
    private BigDecimal unitPrice;

    private BigDecimal total;
}
