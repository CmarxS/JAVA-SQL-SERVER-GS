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
public class CategorySpending {
    private String categoryName;
    private BigDecimal amount;
    private Integer transactionCount;
    private BigDecimal percentageOfTotal;
}
