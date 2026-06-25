package com.expensetracker.dto.response;

import com.expensetracker.entity.Category;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExpenseResponse {
    private Long id;
    private BigDecimal amount;
    private Category category;
    private String description;
    private LocalDate expenseDate;
    private Long userId;          // just the FK value - never the nested User entity/DTO
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
