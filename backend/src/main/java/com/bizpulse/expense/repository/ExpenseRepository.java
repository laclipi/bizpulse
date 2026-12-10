package com.bizpulse.expense.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bizpulse.expense.Expense;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findAllByBusinessId(Long businessId);

    Optional<Expense> findByIdAndBusinessId(Long id, Long businessId);

    @Query("""
            SELECT COALESCE(SUM(e.amount), 0)
            FROM Expense e
            WHERE e.business.id = :businessId
              AND e.expenseDate BETWEEN :from AND :to
            """)
    BigDecimal sumExpenses(
            @Param("businessId") Long businessId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    @Query("""
            SELECT e.expenseDate, SUM(e.amount)
            FROM Expense e
            WHERE e.business.id = :businessId
              AND e.expenseDate BETWEEN :from AND :to
            GROUP BY e.expenseDate
            ORDER BY e.expenseDate
            """)
    List<Object[]> sumExpensesByDate(
            @Param("businessId") Long businessId,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);
}