package br.com.fiap.Goals.service;

import br.com.fiap.Goals.config.RabbitMQConfig;
import br.com.fiap.Goals.dto.message.EmailMessage;
import br.com.fiap.Goals.dto.message.GoalProgressMessage;
import br.com.fiap.Goals.dto.message.TransactionMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessagePublisherService {

    private final RabbitTemplate rabbitTemplate;

    /**
     * Publica mensagem de email para fila de notificações
     */
    public void publishEmailNotification(EmailMessage message) {
        try {
            log.info("Publishing email notification to: {}", message.getTo());
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_NOTIFICATIONS,
                    RabbitMQConfig.ROUTING_KEY_EMAIL,
                    message
            );
            log.info("Email notification published successfully");
        } catch (Exception e) {
            log.error("Error publishing email notification", e);
            throw new RuntimeException("Failed to publish email notification", e);
        }
    }

    /**
     * Publica mensagem de transação criada
     */
    public void publishTransactionCreated(TransactionMessage message) {
        try {
            log.info("Publishing transaction created event for user: {}", message.getUserEmail());
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_TRANSACTIONS,
                    RabbitMQConfig.ROUTING_KEY_TRANSACTION_CREATED,
                    message
            );
            log.info("Transaction created event published successfully");
        } catch (Exception e) {
            log.error("Error publishing transaction created event", e);
            throw new RuntimeException("Failed to publish transaction event", e);
        }
    }

    /**
     * Publica progresso de meta
     */
    public void publishGoalProgress(GoalProgressMessage message) {
        try {
            log.info("Publishing goal progress for goal: {}", message.getGoalTitle());
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_GOALS,
                    RabbitMQConfig.ROUTING_KEY_GOAL_PROGRESS,
                    message
            );
            log.info("Goal progress published successfully");
        } catch (Exception e) {
            log.error("Error publishing goal progress", e);
            throw new RuntimeException("Failed to publish goal progress", e);
        }
    }

    /**
     * Publica meta completada
     */
    public void publishGoalCompleted(GoalProgressMessage message) {
        try {
            log.info("Publishing goal completed for goal: {}", message.getGoalTitle());
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.EXCHANGE_GOALS,
                    RabbitMQConfig.ROUTING_KEY_GOAL_COMPLETED,
                    message
            );
            log.info("Goal completed published successfully");
        } catch (Exception e) {
            log.error("Error publishing goal completed", e);
            throw new RuntimeException("Failed to publish goal completed", e);
        }
    }
}
