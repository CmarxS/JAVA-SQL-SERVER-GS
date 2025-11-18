package br.com.fiap.Goals.listener;

import br.com.fiap.Goals.config.RabbitMQConfig;
import br.com.fiap.Goals.dto.message.EmailMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class EmailNotificationListener {

    @RabbitListener(queues = RabbitMQConfig.QUEUE_EMAIL_NOTIFICATIONS)
    public void handleEmailNotification(EmailMessage message) {
        try {
            log.info("Received email notification for: {}", message.getTo());
            
            sendEmail(message);
            
            log.info("Email sent successfully to: {}", message.getTo());
        } catch (Exception e) {
            log.error("Error processing email notification", e);
        }
    }

    private void sendEmail(EmailMessage message) {
        log.info("=== SENDING EMAIL ===");
        log.info("To: {}", message.getTo());
        log.info("Subject: {}", message.getSubject());
        log.info("Body: {}", message.getBody());
        log.info("User: {}", message.getUserName());
        log.info("====================");
        
        // TODO: Implementar envio real usando JavaMailSender
    }
}
