package br.com.fiap.Goals.listener;

import br.com.fiap.Goals.config.RabbitMQConfig;
import br.com.fiap.Goals.dto.message.TransactionMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class TransactionListener {

    @RabbitListener(queues = RabbitMQConfig.QUEUE_TRANSACTION_CREATED)
    public void handleTransactionCreated(TransactionMessage message) {
        try {
            log.info("Processing transaction created event");
            log.info("Transaction ID: {}", message.getTransactionId());
            log.info("User: {} ({})", message.getUserName(), message.getUserEmail());
            log.info("Amount: {} - Type: {}", message.getAmount(), message.getType());
            log.info("Category: {}", message.getCategory());
            
            processTransactionAnalytics(message);
            
            log.info("Transaction event processed successfully");
        } catch (Exception e) {
            log.error("Error processing transaction event", e);
        }
    }

    private void processTransactionAnalytics(TransactionMessage message) {
        log.info("Analyzing transaction for user: {}", message.getUserEmail());
        
        // TODO: Implementar lógicas de negócio (totais mensais, orçamentos, dashboards, alertas)
    }
}
