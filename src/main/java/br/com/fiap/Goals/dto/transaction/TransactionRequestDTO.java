package br.com.fiap.Goals.dto.transaction;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionRequestDTO {

    @NotNull(message = "{transaction.userId.notnull}")
    private Long userId;

    @NotNull(message = "{transaction.categoryId.notnull}")
    private Long categoryId;

    private Long goalId;

    @NotBlank(message = "{transaction.type.notblank}")
    @Size(max = 12, message = "{transaction.type.size}")
    private String type;

    @NotNull(message = "{transaction.value.notnull}")
    @DecimalMin(value = "0.01", message = "{transaction.value.min}")
    private BigDecimal value;

    @Size(max = 200, message = "{transaction.description.size}")
    private String description;

    @Size(max = 100, message = "{transaction.merchant.size}")
    private String merchant;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate transactionDate;
}
