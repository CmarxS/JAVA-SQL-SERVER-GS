package br.com.fiap.Goals.service;

import br.com.fiap.Goals.dto.ai.FinancialAnalysisRequest;
import br.com.fiap.Goals.dto.ai.FinancialAnalysisResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FinancialAIService {

    private final ChatClient.Builder chatClientBuilder;
    private final ObjectMapper objectMapper;

    /**
     * Analisa os dados financeiros do usuário e gera insights personalizados
     */
    public FinancialAnalysisResponse analyzeFinances(FinancialAnalysisRequest request) {
        log.info("Starting AI financial analysis for user: {}", request.getUserName());

        try {
            String prompt = buildFinancialAnalysisPrompt(request);
            
            ChatClient chatClient = chatClientBuilder.build();
            
            String aiResponse = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();

            log.info("AI analysis completed successfully");
            return parseAIResponse(aiResponse);
            
        } catch (Exception e) {
            log.error("Error during AI financial analysis", e);
            return createFallbackResponse();
        }
    }

    /**
     * Gera recomendações específicas para economia baseadas em categoria
     */
    public List<String> getSavingRecommendations(String category, String currentSpending) {
        log.info("Generating saving recommendations for category: {}", category);

        String prompt = String.format(
                "Como consultor financeiro, dê 3 dicas práticas e específicas para economizar " +
                "na categoria '%s'. O usuário gasta atualmente %s nesta categoria. " +
                "Seja direto, prático e realista. Retorne apenas as 3 dicas, uma por linha.",
                category, currentSpending
        );

        try {
            ChatClient chatClient = chatClientBuilder.build();
            String response = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();

            return parseRecommendationsList(response);
        } catch (Exception e) {
            log.error("Error generating saving recommendations", e);
            return List.of(
                    "Revise seus gastos nesta categoria",
                    "Compare preços antes de comprar",
                    "Estabeleça um limite mensal"
            );
        }
    }

    /**
     * Gera insights sobre progresso de metas
     */
    public String getGoalInsight(String goalTitle, Integer progressPercentage, Integer daysRemaining) {
        log.info("Generating goal insight for: {}", goalTitle);

        String prompt = String.format(
                "Como coach financeiro motivacional, dê uma mensagem curta (máximo 2 frases) sobre " +
                "uma meta financeira chamada '%s' que está %d%% completa com %d dias restantes. " +
                "Seja motivador mas realista.",
                goalTitle, progressPercentage, daysRemaining
        );

        try {
            ChatClient chatClient = chatClientBuilder.build();
            return chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("Error generating goal insight", e);
            return String.format("Continue focado em '%s'! Você já alcançou %d%% da meta.", 
                    goalTitle, progressPercentage);
        }
    }

    /**
     * Responde perguntas gerais sobre finanças pessoais
     */
    public String askFinancialQuestion(String question, String userContext) {
        log.info("Processing financial question");

        String prompt = String.format(
                "Você é um assistente financeiro pessoal especializado em finanças pessoais brasileiras. " +
                "Contexto do usuário: %s\n\n" +
                "Pergunta: %s\n\n" +
                "Forneça uma resposta clara, prática e adaptada à realidade brasileira. " +
                "Seja conciso (máximo 150 palavras).",
                userContext != null ? userContext : "Usuário geral",
                question
        );

        try {
            ChatClient chatClient = chatClientBuilder.build();
            return chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("Error answering financial question", e);
            return "Desculpe, não foi possível processar sua pergunta no momento. " +
                   "Tente novamente mais tarde.";
        }
    }

    private String buildFinancialAnalysisPrompt(FinancialAnalysisRequest request) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Você é um consultor financeiro especializado em finanças pessoais.\n\n");
        prompt.append("Analise os seguintes dados financeiros do usuário ").append(request.getUserName()).append(":\n\n");
        
        prompt.append("RECEITAS E DESPESAS:\n");
        prompt.append("- Receita mensal: R$ ").append(request.getMonthlyIncome()).append("\n");
        prompt.append("- Total de despesas: R$ ").append(request.getTotalExpenses()).append("\n");
        prompt.append("- Total de receitas: R$ ").append(request.getTotalIncome()).append("\n\n");
        
        if (request.getCategorySpending() != null && !request.getCategorySpending().isEmpty()) {
            prompt.append("GASTOS POR CATEGORIA:\n");
            request.getCategorySpending().forEach(cat -> 
                prompt.append("- ").append(cat.getCategoryName())
                      .append(": R$ ").append(cat.getAmount())
                      .append(" (").append(cat.getPercentageOfTotal()).append("%)\n")
            );
            prompt.append("\n");
        }
        
        if (request.getActiveGoals() != null && !request.getActiveGoals().isEmpty()) {
            prompt.append("METAS ATIVAS:\n");
            request.getActiveGoals().forEach(goal -> 
                prompt.append("- ").append(goal.getGoalTitle())
                      .append(": ").append(goal.getProgressPercentage()).append("% completo")
                      .append(" (R$ ").append(goal.getCurrentAmount())
                      .append(" de R$ ").append(goal.getTargetAmount()).append(")\n")
            );
            prompt.append("\n");
        }
        
        prompt.append("Forneça uma análise estruturada no seguinte formato JSON:\n");
        prompt.append("{\n");
        prompt.append("  \"summary\": \"Resumo geral da situação financeira em 2-3 frases\",\n");
        prompt.append("  \"insights\": [\"insight 1\", \"insight 2\", \"insight 3\"],\n");
        prompt.append("  \"recommendations\": [\"recomendação 1\", \"recomendação 2\", \"recomendação 3\"],\n");
        prompt.append("  \"warnings\": [\"alerta 1 se houver problemas\"],\n");
        prompt.append("  \"savingsSuggestion\": \"Sugestão principal de economia\",\n");
        prompt.append("  \"healthScore\": 75\n");
        prompt.append("}\n\n");
        prompt.append("O healthScore deve ser de 0 a 100, considerando: equilíbrio receita/despesa, ");
        prompt.append("diversificação de gastos, progresso em metas e hábitos financeiros.");
        
        return prompt.toString();
    }

    private FinancialAnalysisResponse parseAIResponse(String response) {
        try {
            String jsonStr = extractJSON(response);
            JsonNode jsonNode = objectMapper.readTree(jsonStr);
            
            return FinancialAnalysisResponse.builder()
                    .summary(jsonNode.get("summary").asText())
                    .insights(parseJsonArray(jsonNode.get("insights")))
                    .recommendations(parseJsonArray(jsonNode.get("recommendations")))
                    .warnings(parseJsonArray(jsonNode.get("warnings")))
                    .savingsSuggestion(jsonNode.get("savingsSuggestion").asText())
                    .healthScore(jsonNode.get("healthScore").asInt())
                    .build();
                    
        } catch (Exception e) {
            log.error("Error parsing AI response, using fallback", e);
            return createFallbackResponse();
        }
    }

    private String extractJSON(String response) {
        String cleaned = response.trim();
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        }
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        return cleaned.trim();
    }

    private List<String> parseJsonArray(JsonNode arrayNode) {
        List<String> result = new ArrayList<>();
        if (arrayNode != null && arrayNode.isArray()) {
            arrayNode.forEach(node -> result.add(node.asText()));
        }
        return result;
    }

    private List<String> parseRecommendationsList(String response) {
        List<String> recommendations = new ArrayList<>();
        String[] lines = response.split("\n");
        
        for (String line : lines) {
            String cleaned = line.trim()
                    .replaceFirst("^[0-9]+\\.\\s*", "") // Remove "1. ", "2. "
                    .replaceFirst("^[-*]\\s*", "");     // Remove "- ", "* "
            if (!cleaned.isEmpty()) {
                recommendations.add(cleaned);
            }
        }
        
        return recommendations.isEmpty() ? 
                List.of("Revise seus gastos regularmente") : 
                recommendations;
    }

    private FinancialAnalysisResponse createFallbackResponse() {
        return FinancialAnalysisResponse.builder()
                .summary("Análise automática temporariamente indisponível. Seus dados estão seguros.")
                .insights(List.of(
                        "Revise seus gastos mensalmente",
                        "Mantenha um fundo de emergência",
                        "Acompanhe o progresso de suas metas"
                ))
                .recommendations(List.of(
                        "Estabeleça um orçamento mensal",
                        "Reduza gastos desnecessários",
                        "Priorize o pagamento de dívidas"
                ))
                .warnings(List.of())
                .savingsSuggestion("Economize pelo menos 10% da sua renda mensal")
                .healthScore(70)
                .build();
    }
}
