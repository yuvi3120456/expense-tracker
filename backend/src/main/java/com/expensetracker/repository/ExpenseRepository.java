package com.expensetracker.repository;

import com.expensetracker.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long>, JpaSpecificationExecutor<Expense> {

    /**
     * Ownership-scoped lookup - returns empty if the expense doesn't exist OR
     * belongs to a different user. The service layer uses this for get/update/delete
     * so one user can never touch another user's expense, even by guessing an ID.
     */
    Optional<Expense> findByIdAndUserId(Long id, Long userId);

    long countByUserId(Long userId);

    List<Expense> findTop5ByUserIdOrderByExpenseDateDescCreatedAtDesc(Long userId);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user.id = :userId")
    BigDecimal getTotalAmountByUserId(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e " +
           "WHERE e.user.id = :userId AND YEAR(e.expenseDate) = :year AND MONTH(e.expenseDate) = :month")
    BigDecimal getTotalAmountByUserAndMonth(
            @Param("userId") Long userId, @Param("year") int year, @Param("month") int month);

    @Query("SELECT e.category AS category, COALESCE(SUM(e.amount), 0) AS total FROM Expense e " +
           "WHERE e.user.id = :userId GROUP BY e.category")
    List<CategoryTotalProjection> getCategoryTotalsByUserId(@Param("userId") Long userId);

    @Query("SELECT e.category AS category, COALESCE(SUM(e.amount), 0) AS total FROM Expense e " +
           "WHERE e.user.id = :userId AND YEAR(e.expenseDate) = :year AND MONTH(e.expenseDate) = :month " +
           "GROUP BY e.category")
    List<CategoryTotalProjection> getCategoryTotalsByUserAndMonth(
            @Param("userId") Long userId, @Param("year") int year, @Param("month") int month);
}
