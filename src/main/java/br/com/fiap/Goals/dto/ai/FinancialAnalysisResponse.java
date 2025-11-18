package br.com.fiap.Goals.dto.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialAnalysisResponse {
    private String summary;
    private List<String> insights;
    private List<String> recommendations;
    private List<String> warnings;
    private String savingsSuggestion;
    private Integer healthScore; // 0-100
}
