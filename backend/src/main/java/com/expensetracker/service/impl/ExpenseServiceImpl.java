package com.expensetracker.service.impl;

import com.expensetracker.dto.request.ExpenseRequest;
import com.expensetracker.dto.response.CategorySummaryResponse;
import com.expensetracker.dto.response.DashboardResponse;
import com.expensetracker.dto.response.ExpenseResponse;
import com.expensetracker.dto.response.MonthlySummaryResponse;
import com.expensetracker.entity.Category;
import com.expensetracker.entity.Expense;
import com.expensetracker.entity.User;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.repository.CategoryTotalProjection;
import com.expensetracker.repository.ExpenseRepository;
import com.expensetracker.repository.ExpenseSpecification;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ExpenseResponse addExpense(Long userId, ExpenseRequest request) {
        User user = getUserOrThrow(userId);

        Expense expense = Expense.builder()
                .amount(request.getAmount())
                .category(request.getCategory())
                .description(request.getDescription())
                .expenseDate(request.getExpenseDate())
                .user(user)
                .build();

        Expense saved = expenseRepository.save(expense);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public ExpenseResponse updateExpense(Long userId, Long expenseId, ExpenseRequest request) {
        Expense expense = getOwnedExpenseOrThrow(userId, expenseId);

        expense.setAmount(request.getAmount());
        expense.setCategory(request.getCategory());
        expense.setDescription(request.getDescription());
        expense.setExpenseDate(request.getExpenseDate());
        // No explicit save() call needed: 'expense' is a managed entity inside this
        // @Transactional method, so Hibernate's dirty-checking flushes these changes
        // automatically at commit time. This is standard JPA "save by mutation" behavior.

        return toResponse(expense);
    }

    @Override
    @Transactional
    public void deleteExpense(Long userId, Long expenseId) {
        Expense expense = getOwnedExpenseOrThrow(userId, expenseId);
        expenseRepository.delete(expense);
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseById(Long userId, Long expenseId) {
        return toResponse(getOwnedExpenseOrThrow(userId, expenseId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseResponse> getExpenses(
            Long userId, Category category, String keyword, LocalDate startDate, LocalDate endDate) {

        getUserOrThrow(userId); // validate the user exists before querying their data

        var spec = ExpenseSpecification.withFilters(userId, category, keyword, startDate, endDate);
        return expenseRepository.findAll(spec)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategorySummaryResponse> getCategorySummary(Long userId) {
        getUserOrThrow(userId);

        return expenseRepository.getCategoryTotalsByUserId(userId)
                .stream()
                .map(this::toCategorySummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MonthlySummaryResponse getMonthlySummary(Long userId, int year, int month) {
        getUserOrThrow(userId);

        BigDecimal total = expenseRepository.getTotalAmountByUserAndMonth(userId, year, month);
        List<CategorySummaryResponse> breakdown = expenseRepository
                .getCategoryTotalsByUserAndMonth(userId, year, month)
                .stream()
                .map(this::toCategorySummary)
                .toList();

        return MonthlySummaryResponse.builder()
                .year(year)
                .month(month)
                .totalAmount(total)
                .categoryBreakdown(breakdown)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(Long userId) {
        getUserOrThrow(userId);

        LocalDate now = LocalDate.now();
        BigDecimal totalAllTime = expenseRepository.getTotalAmountByUserId(userId);
        long count = expenseRepository.countByUserId(userId);
        BigDecimal currentMonthTotal =
                expenseRepository.getTotalAmountByUserAndMonth(userId, now.getYear(), now.getMonthValue());
        List<CategorySummaryResponse> categoryBreakdown = expenseRepository
                .getCategoryTotalsByUserId(userId)
                .stream()
                .map(this::toCategorySummary)
                .toList();
        List<ExpenseResponse> recent = expenseRepository
                .findTop5ByUserIdOrderByExpenseDateDescCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();

        return DashboardResponse.builder()
                .totalAmountAllTime(totalAllTime)
                .totalExpenseCount(count)
                .currentMonthTotal(currentMonthTotal)
                .categoryBreakdown(categoryBreakdown)
                .recentExpenses(recent)
                .build();
    }

    // ---- helpers -----------------------------------------------------

    private User getUserOrThrow(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    /** Enforces that the expense both exists AND belongs to the given user. */
    private Expense getOwnedExpenseOrThrow(Long userId, Long expenseId) {
        return expenseRepository.findByIdAndUserId(expenseId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Expense not found with id: " + expenseId + " for this user"));
    }

    private ExpenseResponse toResponse(Expense expense) {
        return ExpenseResponse.builder()
                .id(expense.getId())
                .amount(expense.getAmount())
                .category(expense.getCategory())
                .description(expense.getDescription())
                .expenseDate(expense.getExpenseDate())
                .userId(expense.getUser().getId())
                .createdAt(expense.getCreatedAt())
                .updatedAt(expense.getUpdatedAt())
                .build();
    }

    private CategorySummaryResponse toCategorySummary(CategoryTotalProjection projection) {
        return CategorySummaryResponse.builder()
                .category(projection.getCategory())
                .totalAmount(projection.getTotal())
                .build();
    }
}
