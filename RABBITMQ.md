# RabbitMQ - Implementação de Mensageria

## 📋 Visão Geral

Sistema de mensageria assíncrona implementado com RabbitMQ para processar eventos do Goals de forma desacoplada e escalável.

## 🏗️ Arquitetura

### Exchanges
- **notifications.exchange** (Topic): Gerencia notificações por email
- **transactions.exchange** (Topic): Gerencia eventos de transações
- **goals.exchange** (Topic): Gerencia eventos de metas

### Queues
- **queue.email.notifications**: Processa envio de emails (TTL: 24h)
- **queue.transaction.created**: Processa criação de transações
- **queue.goal.progress**: Processa progresso de metas
- **queue.goal.completed**: Processa conclusão de metas

### Routing Keys
- `email.notification` → Email notifications
- `transaction.created` → Transaction created events
- `goal.progress` → Goal progress updates
- `goal.completed` → Goal completion events

## 📦 Componentes

### 1. Configuração
**RabbitMQConfig.java**
- Define exchanges, queues e bindings
- Configura JSON message converter
- Define TTL para email queue (24 horas)

### 2. DTOs de Mensagens
**EmailMessage.java**
- to, subject, body, userName

**TransactionMessage.java**
- transactionId, userId, userEmail, userName
- amount, type, category, description, transactionDate

**GoalProgressMessage.java**
- goalId, userId, userEmail, userName
- goalTitle, targetAmount, currentAmount
- progressPercentage, daysCompleted, targetDays, status

### 3. Publisher
**MessagePublisherService.java**
- `publishEmailNotification()`: Envia notificação de email
- `publishTransactionCreated()`: Publica evento de transação criada
- `publishGoalProgress()`: Publica progresso de meta
- `publishGoalCompleted()`: Publica conclusão de meta

### 4. Listeners (Consumers)
**EmailNotificationListener.java**
- Processa emails da fila
- Simula envio (TODO: integrar JavaMailSender)

**TransactionListener.java**
- Processa eventos de transações
- Pode atualizar analytics e estatísticas

**GoalListener.java**
- Processa progresso de metas (notifica a cada 25%)
- Processa conclusão de metas
- Envia emails automáticos de parabéns

## 🚀 Como Usar

### Pré-requisitos
1. Instalar RabbitMQ localmente ou via Docker:
```bash
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
```

2. Acessar interface web: http://localhost:15672
   - Usuário: guest
   - Senha: guest

### Publicar Mensagens
```java
@Autowired
private MessagePublisherService messagePublisher;

// Enviar email
EmailMessage email = EmailMessage.builder()
    .to("user@example.com")
    .userName("João")
    .subject("Bem-vindo!")
    .body("Bem-vindo ao Goals!")
    .build();
messagePublisher.publishEmailNotification(email);

// Publicar transação
TransactionMessage transaction = TransactionMessage.builder()
    .transactionId(1L)
    .userId(1L)
    .userEmail("user@example.com")
    .amount(new BigDecimal("100.00"))
    .type("EXPENSE")
    .category("Alimentação")
    .build();
messagePublisher.publishTransactionCreated(transaction);
```

## ⚙️ Configurações

**application.properties**
```properties
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
spring.rabbitmq.virtual-host=/
spring.rabbitmq.listener.simple.acknowledge-mode=auto
spring.rabbitmq.listener.simple.prefetch=1
spring.rabbitmq.listener.simple.retry.enabled=true
spring.rabbitmq.listener.simple.retry.initial-interval=3000
spring.rabbitmq.listener.simple.retry.max-attempts=3
spring.rabbitmq.listener.simple.retry.multiplier=2
```

## 🔄 Fluxo de Eventos

### Criação de Transação
1. Usuário cria transação via API
2. TransactionService publica evento `transaction.created`
3. TransactionListener processa evento
4. Analytics são atualizados
5. Metas relacionadas são verificadas

### Progresso de Meta
1. Sistema detecta progresso de meta
2. GoalService publica evento `goal.progress`
3. GoalListener processa evento
4. Email de notificação é enviado (25%, 50%, 75%)

### Conclusão de Meta
1. Sistema detecta conclusão de meta
2. GoalService publica evento `goal.completed`
3. GoalListener processa evento
4. Email de parabéns é enviado automaticamente

## 📊 Monitoramento

Acesse o RabbitMQ Management Console:
- URL: http://localhost:15672
- Monitore filas, exchanges e mensagens
- Visualize taxa de processamento
- Identifique gargalos


### Verificar Filas Manualmente
1. Acesse http://localhost:15672
2. Vá em "Queues"
3. Verifique mensagens pendentes
4. Teste publicação manual

