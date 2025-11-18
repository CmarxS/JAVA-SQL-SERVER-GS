package br.com.fiap.Goals.dto.transaction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionResponseDTO {

    private Long id;
    private Long userId;
    private String userName;
    private Long categoryId;
    private String categoryName;
    private Long goalId;
    private String goalTitle;
    private String type;
    private BigDecimal value;
    private String description;
    private String merchant;
    private LocalDateTime transactionDate;
    private LocalDateTime createdAt;
}
