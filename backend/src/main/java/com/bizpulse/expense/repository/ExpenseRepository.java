package com.bizpulse.expense.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bizpulse.expense.Expense;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findAllByBusinessId(Long businessId);

    Optional<Expense> findByIdAndBusinessId(Long id, Long businessId);
}