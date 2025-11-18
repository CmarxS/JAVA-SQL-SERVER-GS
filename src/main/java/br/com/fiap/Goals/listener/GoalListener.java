package br.com.fiap.Goals.listener;

import br.com.fiap.Goals.config.RabbitMQConfig;
import br.com.fiap.Goals.dto.message.EmailMessage;
import br.com.fiap.Goals.dto.message.GoalProgressMessage;
import br.com.fiap.Goals.service.MessagePublisherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GoalListener {

    private final MessagePublisherService messagePublisher;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_GOAL_PROGRESS)
    public void handleGoalProgress(GoalProgressMessage message) {
        try {
            log.info("Processing goal progress event");
            log.info("Goal: {} - Progress: {}%", message.getGoalTitle(), message.getProgressPercentage());
            log.info("Current: {} / Target: {}", message.getCurrentAmount(), message.getTargetAmount());
            
            if (shouldNotifyProgress(message)) {
                sendProgressNotification(message);
            }
            
            log.info("Goal progress processed successfully");
        } catch (Exception e) {
            log.error("Error processing goal progress", e);
        }
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_GOAL_COMPLETED)
    public void handleGoalCompleted(GoalProgressMessage message) {
        try {
            log.info("🎉 Processing goal completed event");
            log.info("Goal: {} - Completed!", message.getGoalTitle());
            log.info("User: {} achieved their goal!", message.getUserName());
            
            sendCompletionNotification(message);
            
            log.info("Goal completion processed successfully");
        } catch (Exception e) {
            log.error("Error processing goal completion", e);
        }
    }

    private boolean shouldNotifyProgress(GoalProgressMessage message) {
        Integer progress = message.getProgressPercentage();
        return progress != null && (progress == 25 || progress == 50 || progress == 75);
    }

    private void sendProgressNotification(GoalProgressMessage message) {
        EmailMessage email = EmailMessage.builder()
                .to(message.getUserEmail())
                .userName(message.getUserName())
                .subject("Progresso da Meta: " + message.getGoalTitle())
                .body(String.format(
                        "Olá %s!\n\n" +
                        "Você já alcançou %d%% da sua meta '%s'!\n\n" +
                        "Progresso: R$ %.2f de R$ %.2f\n" +
                        "Dias completados: %d de %d\n\n" +
                        "Continue assim!",
                        message.getUserName(),
                        message.getProgressPercentage(),
                        message.getGoalTitle(),
                        message.getCurrentAmount(),
                        message.getTargetAmount(),
                        message.getDaysCompleted(),
                        message.getTargetDays()
                ))
                .build();

        messagePublisher.publishEmailNotification(email);
        log.info("Progress notification sent to: {}", message.getUserEmail());
    }

    private void sendCompletionNotification(GoalProgressMessage message) {
        EmailMessage email = EmailMessage.builder()
                .to(message.getUserEmail())
                .userName(message.getUserName())
                .subject("🎉 Parabéns! Meta Alcançada: " + message.getGoalTitle())
                .body(String.format(
                        "Parabéns %s! 🎉\n\n" +
                        "Você completou sua meta '%s'!\n\n" +
                        "Meta alcançada: R$ %.2f\n" +
                        "Dias para completar: %d dias\n\n" +
                        "Excelente trabalho! Continue estabelecendo e alcançando suas metas financeiras!",
                        message.getUserName(),
                        message.getGoalTitle(),
                        message.getTargetAmount(),
                        message.getDaysCompleted()
                ))
                .build();

        messagePublisher.publishEmailNotification(email);
        log.info("Completion notification sent to: {}", message.getUserEmail());
    }
}
