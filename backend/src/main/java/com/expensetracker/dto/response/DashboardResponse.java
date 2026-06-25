package com.expensetracker.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * Single payload powering the dashboard screen - bundles everything the
 * frontend needs into one request instead of four separate round trips.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponse {
    private BigDecimal totalAmountAllTime;
    private long totalExpenseCount;
    private BigDecimal currentMonthTotal;
    private List<CategorySummaryResponse> categoryBreakdown;
    private List<ExpenseResponse> recentExpenses;
}
