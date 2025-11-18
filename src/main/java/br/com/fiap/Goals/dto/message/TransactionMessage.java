package br.com.fiap.Goals.dto.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long transactionId;
    private Long userId;
    private String userEmail;
    private String userName;
    private BigDecimal amount;
    private String type; // RECEITA ou DESPESA
    private String category;
    private String description;
    private LocalDateTime transactionDate;
}
