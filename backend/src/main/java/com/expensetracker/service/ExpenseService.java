package com.expensetracker.service;

import com.expensetracker.dto.request.ExpenseRequest;
import com.expensetracker.dto.response.CategorySummaryResponse;
import com.expensetracker.dto.response.DashboardResponse;
import com.expensetracker.dto.response.ExpenseResponse;
import com.expensetracker.dto.response.MonthlySummaryResponse;
import com.expensetracker.entity.Category;

import java.time.LocalDate;
import java.util.List;

public interface ExpenseService {

    ExpenseResponse addExpense(Long userId, ExpenseRequest request);

    ExpenseResponse updateExpense(Long userId, Long expenseId, ExpenseRequest request);

    void deleteExpense(Long userId, Long expenseId);

    ExpenseResponse getExpenseById(Long userId, Long expenseId);

    /**
     * Unified listing endpoint - all filter params are optional (pass null to skip).
     * Powers "view all", "search", "category-wise", and date-range filtering
     * through one method backed by ExpenseSpecification.
     */
    List<ExpenseResponse> getExpenses(
            Long userId, Category category, String keyword, LocalDate startDate, LocalDate endDate);

    List<CategorySummaryResponse> getCategorySummary(Long userId);

    MonthlySummaryResponse getMonthlySummary(Long userId, int year, int month);

    DashboardResponse getDashboard(Long userId);
}
