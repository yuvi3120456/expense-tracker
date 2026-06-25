package com.expensetracker.repository;

import com.expensetracker.entity.Category;
import com.expensetracker.entity.Expense;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Builds a dynamic WHERE clause for Expense queries based on whichever
 * filters are actually supplied. Avoids a combinatorial explosion of
 * findByUserIdAndCategoryAndDescriptionContaining...() style repository methods.
 */
public final class ExpenseSpecification {

    private ExpenseSpecification() {
        // utility class - no instances
    }

    public static Specification<Expense> withFilters(
            Long userId, Category category, String keyword, LocalDate startDate, LocalDate endDate) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // userId is always required - this is the scoping rule that keeps
            // one user's data from ever leaking into another user's results.
            predicates.add(cb.equal(root.get("user").get("id"), userId));

            if (category != null) {
                predicates.add(cb.equal(root.get("category"), category));
            }
            if (keyword != null && !keyword.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("description")), "%" + keyword.toLowerCase() + "%"));
            }
            if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("expenseDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("expenseDate"), endDate));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
