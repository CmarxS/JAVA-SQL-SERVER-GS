package br.com.fiap.Goals.dto.goal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoalResponseDTO {

    private Long id;
    private Long userId;
    private String userName;
    private String title;
    private String type;
    private BigDecimal targetValue;
    private Integer targetDays;
    private Integer completedDays;
    private BigDecimal dailyTargetQty;
    private String unit;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}
