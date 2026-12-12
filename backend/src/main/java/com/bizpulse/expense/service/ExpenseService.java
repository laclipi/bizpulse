
package com.bizpulse.expense.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizpulse.business.Business;
import com.bizpulse.business.repository.BusinessRepository;
import com.bizpulse.common.exception.ResourceNotFoundException;
import com.bizpulse.expense.Expense;
import com.bizpulse.expense.ExpenseCategory;
import com.bizpulse.expense.dto.CreateExpenseRequest;
import com.bizpulse.expense.dto.ExpenseCategoryResponse;
import com.bizpulse.expense.dto.ExpenseResponse;
import com.bizpulse.expense.dto.UpdateExpenseRequest;
import com.bizpulse.expense.repository.ExpenseCategoryRepository;
import com.bizpulse.expense.repository.ExpenseRepository;
import com.bizpulse.tenant.BusinessContext;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseCategoryRepository categoryRepository;
    private final BusinessRepository businessRepository;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            ExpenseCategoryRepository categoryRepository,
            BusinessRepository businessRepository) {
        this.expenseRepository = expenseRepository;
        this.categoryRepository = categoryRepository;
        this.businessRepository = businessRepository;
    }

    @Transactional
    public ExpenseResponse create(CreateExpenseRequest request) {
        Long businessId = getActiveBusinessId();

        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));

        ExpenseCategory category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Expense category not found"));

        Expense expense = new Expense(
                business,
                category,
                request.description(),
                request.amount(),
                request.expenseDate());

        return ExpenseResponse.from(expenseRepository.save(expense));
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> findAll() {
        Long businessId = getActiveBusinessId();

        return expenseRepository.findAllByBusinessId(businessId)
                .stream()
                .map(ExpenseResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExpenseResponse findById(Long expenseId) {
        Long businessId = getActiveBusinessId();

        Expense expense = expenseRepository
                .findByIdAndBusinessId(expenseId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        return ExpenseResponse.from(expense);
    }

    @Transactional
    public ExpenseResponse update(Long expenseId, UpdateExpenseRequest request) {
        Long businessId = getActiveBusinessId();

        Expense expense = expenseRepository
                .findByIdAndBusinessId(expenseId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        ExpenseCategory category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Expense category not found"));

        expense.update(
                category,
                request.description(),
                request.amount(),
                request.expenseDate());

        return ExpenseResponse.from(expense);
    }

    @Transactional
    public void delete(Long expenseId) {
        Long businessId = getActiveBusinessId();

        Expense expense = expenseRepository
                .findByIdAndBusinessId(expenseId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        expenseRepository.delete(expense);
    }

    @Transactional(readOnly = true)
    public List<ExpenseCategoryResponse> findAllCategories() {
        return categoryRepository.findAllByOrderByNameAsc()
                .stream()
                .map(ExpenseCategoryResponse::from)
                .toList();
    }

    private Long getActiveBusinessId() {
        BusinessContext.BusinessContextData context = BusinessContext.get();

        if (context == null) {
            throw new IllegalStateException("No active business context");
        }

        return context.businessId();
    }
}
