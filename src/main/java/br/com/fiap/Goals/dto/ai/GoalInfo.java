package br.com.fiap.Goals.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GoalInfo {
    private String goalTitle;
    private BigDecimal targetAmount;
    private BigDecimal currentAmount;
    private Integer progressPercentage;
    private Integer daysRemaining;
    private String status;
}
