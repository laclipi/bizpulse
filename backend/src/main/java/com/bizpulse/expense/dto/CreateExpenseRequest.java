package com.bizpulse.expense.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateExpenseRequest(

        @NotNull(message = "Category ID is required") Long categoryId,

        @NotBlank(message = "Description is required") @Size(max = 255, message = "Description cannot exceed 255 characters") String description,

        @NotNull(message = "Amount is required") @DecimalMin(value = "0.00", inclusive = false, message = "Amount must be greater than zero") BigDecimal amount,

        @NotNull(message = "Expense date is required") LocalDate expenseDate) {
}