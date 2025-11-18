package br.com.fiap.Goals.dto.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoalProgressMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long goalId;
    private Long userId;
    private String userEmail;
    private String userName;
    private String goalTitle;
    private BigDecimal targetAmount;
    private BigDecimal currentAmount;
    private Integer progressPercentage;
    private Integer daysCompleted;
    private Integer targetDays;
    private String status;
}
