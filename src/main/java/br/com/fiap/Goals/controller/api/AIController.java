package br.com.fiap.Goals.controller.api;

import br.com.fiap.Goals.dto.ai.FinancialAnalysisRequest;
import br.com.fiap.Goals.dto.ai.FinancialAnalysisResponse;
import br.com.fiap.Goals.service.FinancialAIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AIController {

    private final FinancialAIService financialAIService;

    /**
     * POST /api/ai/analyze
     * Analisa os dados financeiros do usuário e retorna insights personalizados
     */
    @PostMapping("/analyze")
    public ResponseEntity<FinancialAnalysisResponse> analyzeFinances(
            @RequestBody FinancialAnalysisRequest request) {
        
        log.info("Received financial analysis request for user: {}", request.getUserName());
        
        FinancialAnalysisResponse response = financialAIService.analyzeFinances(request);
        
        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/ai/recommendations/{category}
     * Gera recomendações de economia para uma categoria específica
     */
    @GetMapping("/recommendations/{category}")
    public ResponseEntity<Map<String, Object>> getSavingRecommendations(
            @PathVariable String category,
            @RequestParam(required = false, defaultValue = "0") String currentSpending) {
        
        log.info("Generating recommendations for category: {}", category);
        
        List<String> recommendations = financialAIService.getSavingRecommendations(
                category, 
                currentSpending.isEmpty() ? "R$ 0,00" : "R$ " + currentSpending
        );
        
        return ResponseEntity.ok(Map.of(
                "category", category,
                "recommendations", recommendations
        ));
    }

    /**
     * GET /api/ai/goal-insight
     * Gera insight motivacional sobre uma meta específica
     */
    @GetMapping("/goal-insight")
    public ResponseEntity<Map<String, String>> getGoalInsight(
            @RequestParam String goalTitle,
            @RequestParam Integer progress,
            @RequestParam Integer daysRemaining) {
        
        log.info("Generating goal insight for: {}", goalTitle);
        
        String insight = financialAIService.getGoalInsight(goalTitle, progress, daysRemaining);
        
        return ResponseEntity.ok(Map.of(
                "goalTitle", goalTitle,
                "insight", insight
        ));
    }

    /**
     * POST /api/ai/ask
     * Assistente financeiro: responde perguntas sobre finanças pessoais
     */
    @PostMapping("/ask")
    public ResponseEntity<Map<String, String>> askFinancialQuestion(
            @RequestBody Map<String, String> request) {
        
        String question = request.get("question");
        String userContext = request.get("context");
        
        log.info("Processing financial question");
        
        String answer = financialAIService.askFinancialQuestion(question, userContext);
        
        return ResponseEntity.ok(Map.of(
                "question", question,
                "answer", answer
        ));
    }

    /**
     * GET /api/ai/health-check
     * Verifica se o serviço de IA está disponível
     */
    @GetMapping("/health-check")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "available",
                "service", "Financial AI Assistant",
                "version", "1.0"
        ));
    }
}
