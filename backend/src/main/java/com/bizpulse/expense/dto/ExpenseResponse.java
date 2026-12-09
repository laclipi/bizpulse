package com.bizpulse.expense.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.bizpulse.expense.Expense;

public record ExpenseResponse(
        Long id,
        Long categoryId,
        String categoryCode,
        String categoryName,
        String description,
        BigDecimal amount,
        LocalDate expenseDate,
        LocalDateTime createdAt) {

    public static ExpenseResponse from(Expense expense) {
        return new ExpenseResponse(
                expense.getId(),
                expense.getCategory().getId(),
                expense.getCategory().getCode(),
                expense.getCategory().getName(),
                expense.getDescription(),
                expense.getAmount(),
                expense.getExpenseDate(),
                expense.getCreatedAt());
    }
}