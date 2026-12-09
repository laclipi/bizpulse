package com.bizpulse.expense.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bizpulse.expense.ExpenseCategory;

public interface ExpenseCategoryRepository
        extends JpaRepository<ExpenseCategory, Long> {

    List<ExpenseCategory> findAllByOrderByNameAsc();
}