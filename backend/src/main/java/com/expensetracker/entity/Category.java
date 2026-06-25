package com.expensetracker.entity;

/**
 * Fixed set of expense categories.
 * Persisted as STRING (not ORDINAL) on the Expense entity - see the @Enumerated
 * annotation there for why that distinction matters.
 */
public enum Category {
    FOOD,
    TRAVEL,
    BILLS,
    SHOPPING,
    ENTERTAINMENT,
    HEALTH,
    EDUCATION,
    OTHERS
}
