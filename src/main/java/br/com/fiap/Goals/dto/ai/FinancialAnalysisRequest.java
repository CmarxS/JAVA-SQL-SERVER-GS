package br.com.fiap.Goals.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialAnalysisRequest {
    private Long userId;
    private String userName;
    private BigDecimal monthlyIncome;
    private BigDecimal totalExpenses;
    private BigDecimal totalIncome;
    private List<CategorySpending> categorySpending;
    private List<GoalInfo> activeGoals;
    private String timeperiod; // "month", "quarter", "year"
}
