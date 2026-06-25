package com.expensetracker.dto.response;

import com.expensetracker.entity.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * One row of a category-wise spending breakdown.
 * Reused inside both MonthlySummaryResponse and DashboardResponse so the
 * frontend can render the same chart component against either data set.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategorySummaryResponse {
    private Category category;
    private BigDecimal totalAmount;
}
