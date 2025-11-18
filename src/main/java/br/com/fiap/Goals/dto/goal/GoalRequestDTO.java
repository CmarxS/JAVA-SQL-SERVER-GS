package br.com.fiap.Goals.dto.goal;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoalRequestDTO {

    @NotNull(message = "{goal.userId.notnull}")
    private Long userId;

    @NotBlank(message = "{goal.title.notblank}")
    @Size(max = 100, message = "{goal.title.size}")
    private String title;

    @Size(max = 12, message = "{goal.type.size}")
    private String type;

    @DecimalMin(value = "0.0", inclusive = false, message = "{goal.targetValue.min}")
    private BigDecimal targetValue;

    @Min(value = 1, message = "{goal.targetDays.min}")
    private Integer targetDays;

    @DecimalMin(value = "0.0", inclusive = false, message = "{goal.dailyTargetQty.min}")
    private BigDecimal dailyTargetQty;

    @Size(max = 10, message = "{goal.unit.size}")
    private String unit;

    private LocalDate startDate;

    private LocalDate endDate;

    @Size(max = 12, message = "{goal.status.size}")
    private String status;
}
