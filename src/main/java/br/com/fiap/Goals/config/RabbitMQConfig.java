package br.com.fiap.Goals.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NOTIFICATIONS = "gostwi.notifications.exchange";
    public static final String EXCHANGE_TRANSACTIONS = "gostwi.transactions.exchange";
    public static final String EXCHANGE_GOALS = "gostwi.goals.exchange";

    public static final String QUEUE_EMAIL_NOTIFICATIONS = "gostwi.queue.email";
    public static final String QUEUE_TRANSACTION_CREATED = "gostwi.queue.transaction.created";
    public static final String QUEUE_GOAL_PROGRESS = "gostwi.queue.goal.progress";
    public static final String QUEUE_GOAL_COMPLETED = "gostwi.queue.goal.completed";

    public static final String ROUTING_KEY_EMAIL = "notification.email";
    public static final String ROUTING_KEY_TRANSACTION_CREATED = "transaction.created";
    public static final String ROUTING_KEY_GOAL_PROGRESS = "goal.progress";
    public static final String ROUTING_KEY_GOAL_COMPLETED = "goal.completed";

    @Bean
    public TopicExchange notificationsExchange() {
        return new TopicExchange(EXCHANGE_NOTIFICATIONS);
    }

    @Bean
    public TopicExchange transactionsExchange() {
        return new TopicExchange(EXCHANGE_TRANSACTIONS);
    }

    @Bean
    public TopicExchange goalsExchange() {
        return new TopicExchange(EXCHANGE_GOALS);
    }

    @Bean
    public Queue emailQueue() {
        return QueueBuilder.durable(QUEUE_EMAIL_NOTIFICATIONS)
                .withArgument("x-message-ttl", 86400000)
                .build();
    }

    @Bean
    public Queue transactionCreatedQueue() {
        return QueueBuilder.durable(QUEUE_TRANSACTION_CREATED)
                .build();
    }

    @Bean
    public Queue goalProgressQueue() {
        return QueueBuilder.durable(QUEUE_GOAL_PROGRESS)
                .build();
    }

    @Bean
    public Queue goalCompletedQueue() {
        return QueueBuilder.durable(QUEUE_GOAL_COMPLETED)
                .build();
    }

    @Bean
    public Binding emailBinding() {
        return BindingBuilder
                .bind(emailQueue())
                .to(notificationsExchange())
                .with(ROUTING_KEY_EMAIL);
    }

    @Bean
    public Binding transactionCreatedBinding() {
        return BindingBuilder
                .bind(transactionCreatedQueue())
                .to(transactionsExchange())
                .with(ROUTING_KEY_TRANSACTION_CREATED);
    }

    @Bean
    public Binding goalProgressBinding() {
        return BindingBuilder
                .bind(goalProgressQueue())
                .to(goalsExchange())
                .with(ROUTING_KEY_GOAL_PROGRESS);
    }

    @Bean
    public Binding goalCompletedBinding() {
        return BindingBuilder
                .bind(goalCompletedQueue())
                .to(goalsExchange())
                .with(ROUTING_KEY_GOAL_COMPLETED);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}
