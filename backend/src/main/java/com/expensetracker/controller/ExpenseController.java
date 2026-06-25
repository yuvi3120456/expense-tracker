package com.expensetracker.controller;

import com.expensetracker.dto.request.ExpenseRequest;
import com.expensetracker.dto.response.CategorySummaryResponse;
import com.expensetracker.dto.response.DashboardResponse;
import com.expensetracker.dto.response.ExpenseResponse;
import com.expensetracker.dto.response.MonthlySummaryResponse;
import com.expensetracker.entity.Category;
import com.expensetracker.security.CustomUserDetails;
import com.expensetracker.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Expense endpoints, now scoped to the AUTHENTICATED user via the JWT -
 * not a client-supplied query param. This closes the security hole from
 * Module 3: previously, ?userId=<anything> was trusted as-is, so any caller
 * could read or modify another user's expenses just by changing that number.
 *
 * @AuthenticationPrincipal injects the CustomUserDetails that
 * JwtAuthenticationFilter placed into the SecurityContext for this request -
 * it is only ever populated from a cryptographically verified token.
 */
@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping
    public ResponseEntity<ExpenseResponse> addExpense(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @Valid @RequestBody ExpenseRequest request) {

        ExpenseResponse response = expenseService.addExpense(currentUser.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{expenseId}")
    public ResponseEntity<ExpenseResponse> updateExpense(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long expenseId,
            @Valid @RequestBody ExpenseRequest request) {

        ExpenseResponse response = expenseService.updateExpense(currentUser.getUserId(), expenseId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{expenseId}")
    public ResponseEntity<Void> deleteExpense(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long expenseId) {

        expenseService.deleteExpense(currentUser.getUserId(), expenseId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{expenseId}")
    public ResponseEntity<ExpenseResponse> getExpenseById(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @PathVariable Long expenseId) {

        return ResponseEntity.ok(expenseService.getExpenseById(currentUser.getUserId(), expenseId));
    }

    /**
     * Unified listing endpoint. All filters are optional - omit them to get
     * the full list ("View All Expenses"), or combine category/keyword/date
     * range as needed. This single endpoint also backs "Category-wise Expenses"
     * when only ?category=... is supplied.
     */
    @GetMapping
    public ResponseEntity<List<ExpenseResponse>> getExpenses(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        List<ExpenseResponse> expenses = expenseService.getExpenses(
                currentUser.getUserId(), category, keyword, startDate, endDate);
        return ResponseEntity.ok(expenses);
    }

    /** Dedicated convenience endpoint for the "Search Expenses" feature. */
    @GetMapping("/search")
    public ResponseEntity<List<ExpenseResponse>> searchExpenses(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam String keyword) {

        List<ExpenseResponse> expenses =
                expenseService.getExpenses(currentUser.getUserId(), null, keyword, null, null);
        return ResponseEntity.ok(expenses);
    }

    @GetMapping("/category-summary")
    public ResponseEntity<List<CategorySummaryResponse>> getCategorySummary(
            @AuthenticationPrincipal CustomUserDetails currentUser) {

        return ResponseEntity.ok(expenseService.getCategorySummary(currentUser.getUserId()));
    }

    @GetMapping("/monthly-summary")
    public ResponseEntity<MonthlySummaryResponse> getMonthlySummary(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestParam int year,
            @RequestParam int month) {

        return ResponseEntity.ok(expenseService.getMonthlySummary(currentUser.getUserId(), year, month));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<DashboardResponse> getDashboard(@AuthenticationPrincipal CustomUserDetails currentUser) {
        return ResponseEntity.ok(expenseService.getDashboard(currentUser.getUserId()));
    }
}
