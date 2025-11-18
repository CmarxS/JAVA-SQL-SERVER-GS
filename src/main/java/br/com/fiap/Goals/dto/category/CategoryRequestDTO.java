package br.com.fiap.Goals.dto.category;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryRequestDTO {

    @NotBlank(message = "{category.name.notblank}")
    @Size(max = 50, message = "{category.name.size}")
    private String name;

    @Size(max = 20, message = "{category.type.size}")
    private String type;

    @DecimalMin(value = "0.0", inclusive = false, message = "{category.monthlyLimit.min}")
    private BigDecimal monthlyLimit;
}
