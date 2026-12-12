
package com.bizpulse.expense.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.bizpulse.expense.dto.CreateExpenseRequest;
import com.bizpulse.expense.dto.ExpenseCategoryResponse;
import com.bizpulse.expense.dto.ExpenseResponse;
import com.bizpulse.expense.dto.UpdateExpenseRequest;
import com.bizpulse.expense.service.ExpenseService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping("/expenses")
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse create(@Valid @RequestBody CreateExpenseRequest request) {
        return expenseService.create(request);
    }

    @GetMapping("/expenses")
    public List<ExpenseResponse> findAll() {
        return expenseService.findAll();
    }

    @GetMapping("/expenses/{expenseId}")
    public ExpenseResponse findById(@PathVariable Long expenseId) {
        return expenseService.findById(expenseId);
    }

    @PutMapping("/expenses/{expenseId}")
    public ExpenseResponse update(
            @PathVariable Long expenseId,
            @Valid @RequestBody UpdateExpenseRequest request) {
        return expenseService.update(expenseId, request);
    }

    @DeleteMapping("/expenses/{expenseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long expenseId) {
        expenseService.delete(expenseId);
    }

    @GetMapping("/expense-categories")
    public List<ExpenseCategoryResponse> findAllCategories() {
        return expenseService.findAllCategories();
    }
}
