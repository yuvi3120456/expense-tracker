package com.expensetracker.repository;

import com.expensetracker.entity.Category;

import java.math.BigDecimal;

/**
 * Interface-based projection for GROUP BY category aggregate queries.
 * Spring Data JPA matches "getCategory()"/"getTotal()" to the "category"/"total"
 * aliases in the @Query below and populates a proxy automatically - no manual mapping.
 */
public interface CategoryTotalProjection {
    Category getCategory();
    BigDecimal getTotal();
}
