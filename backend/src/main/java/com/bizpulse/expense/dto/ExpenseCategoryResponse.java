package com.bizpulse.expense.dto;

import com.bizpulse.expense.ExpenseCategory;

public record ExpenseCategoryResponse(
        Long id,
        String code,
        String name) {

    public static ExpenseCategoryResponse from(ExpenseCategory category) {
        return new ExpenseCategoryResponse(
                category.getId(),
                category.getCode(),
                category.getName());
    }
}