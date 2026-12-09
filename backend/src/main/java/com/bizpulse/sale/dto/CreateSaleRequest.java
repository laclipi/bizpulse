
package com.bizpulse.sale.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record CreateSaleRequest(

        Long customerId,

        @NotNull(message = "Amount is required") @DecimalMin(value = "0.00", inclusive = false, message = "Amount must be greater than zero") BigDecimal amount,

        @NotNull(message = "Sale date is required") LocalDate saleDate

) {
}
