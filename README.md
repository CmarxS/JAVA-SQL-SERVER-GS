# 🏦 GOALS - Sistema de Gestão Financeira Inteligente

> Plataforma completa de gerenciamento financeiro pessoal com **IA Generativa**, **mensageria assíncrona** e **interface web moderna**.

📌 **Autores:** 
- Felipe Camargo - RM 556325,
- Caio Amarante - RM558640, 
- Caio Marques - RM555997    
---

## 🔗 Link deploy: 


---

## 📋 Sobre o Projeto

**GOALS** é um sistema enterprise de gestão financeira que integra:

- 🤖 **Inteligência Artificial** (Spring AI + OpenAI GPT-4o-mini) para análise financeira personalizada
- 📨 **Mensageria Assíncrona** (RabbitMQ) para processamento de eventos
- 🔐 **Autenticação JWT** com Spring Security
- 🌐 **Interface Web** responsiva com Thymeleaf e Bootstrap 5
- 🔄 **API REST** completa para integração
- 📊 **Dashboard** interativo com estatísticas em tempo real

---

## 🚀 Tecnologias

**Backend**
- Java 21
- Spring Boot 3.5.7
- Spring AI (OpenAI GPT-4o-mini)
- Spring AMQP (RabbitMQ)
- Spring Security + JWT
- Spring Data JPA
- SQL Server (Azure)
- Caffeine Cache

**Frontend**
- Thymeleaf
- Bootstrap 5.3
- Bootstrap Icons

**Infraestrutura**
- Docker (RabbitMQ)
- Maven

---

## ⚡ Início Rápido

### 1. Pré-requisitos
```bash
- Java 21
- Docker Desktop
- Maven 3.9+
```

### 2. Iniciar RabbitMQ
```bash
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3.13.7-management
```

### 3. Configurar Variáveis de Ambiente
Configure as seguintes variáveis de ambiente:
```bash
# Windows (CMD)
set OPENAI_API_KEY=sua-chave-aqui
set DB_USERNAME=seu-usuario-db
set DB_PASSWORD=sua-senha-db
set DB_URL=jdbc:sqlserver://seu-servidor:1433;databaseName=seu-banco

# Windows (PowerShell)
$env:OPENAI_API_KEY="sua-chave-aqui"
$env:DB_USERNAME="seu-usuario-db"
$env:DB_PASSWORD="sua-senha-db"
$env:DB_URL="jdbc:sqlserver://seu-servidor:1433;databaseName=seu-banco"
```

### 4. Executar Aplicação
```bash
.\mvnw.cmd spring-boot:run
```

### 5. Acessar Sistema
- **Web:** http://localhost:8080
- **Login:** admin@goals.com / admin123
- **RabbitMQ:** http://localhost:15672 (guest/guest)

---

## 🎯 Funcionalidades

### ✅ Gestão Financeira
- Controle de receitas e despesas
- Categorização de transações
- Definição e acompanhamento de metas
- Dashboard com resumo financeiro

### 🤖 Inteligência Artificial
- Análise financeira personalizada com IA
- Recomendações de economia por categoria
- Insights motivacionais sobre metas
- Assistente financeiro interativo (chatbot)

### 📨 Mensageria Assíncrona
- Processamento de eventos de transações
- Notificações de progresso de metas
- Sistema de emails (simulado)
- Filas dedicadas por tipo de evento

### 🔐 Segurança
- Autenticação JWT
- Controle de acesso por roles (USER/ADMIN)
- Proteção de rotas e endpoints
- Criptografia de senhas (BCrypt)

---

## 📡 API REST

### Autenticação
```http
POST /api/auth/login       # Login e geração de JWT
POST /api/auth/register    # Cadastro de novo usuário
```

### Inteligência Artificial 🤖
```http
POST /api/ai/analyze                    # Análise financeira completa
POST /api/ai/recommendations/{category} # Dicas de economia
POST /api/ai/goal-insight               # Insights sobre metas
POST /api/ai/ask                        # Perguntar ao assistente
```

### CRUD Entidades
```http
GET/POST/PUT/DELETE /api/users          # Usuários
GET/POST/PUT/DELETE /api/categories     # Categorias
GET/POST/PUT/DELETE /api/goals          # Metas
GET/POST/PUT/DELETE /api/transactions   # Transações
```

**Documentação completa:** `/api-docs` (quando disponível)

---

## 🌐 Interface Web

| Página | URL | Descrição |
|--------|-----|-----------|
| Dashboard | `/` | Estatísticas e resumo financeiro |
| Usuários | `/users` | Gerenciar usuários (Admin) |
| Categorias | `/categories` | Categorias de receitas/despesas |
| Metas | `/goals` | Acompanhar objetivos financeiros |
| Transações | `/transactions` | Histórico de movimentações |

---

## 📊 Arquitetura

```
┌─────────────┐     ┌──────────────┐     ┌─────────────┐
│   Client    │────▶│  Spring Boot │────▶│  SQL Server │
│ (Browser/API)│    │  Application │     │   Database  │
└─────────────┘     └──────┬───────┘     └─────────────┘
                           │
                    ┌──────┴───────┬──────────────┐
                    │              │              │
              ┌─────▼─────┐  ┌─────▼──────┐ ┌────▼──────┐
              │ RabbitMQ  │  │  Spring AI │ │  Spring   │
              │ Messages  │  │  (OpenAI)  │ │  Security │
              └───────────┘  └────────────┘ └───────────┘
```

---

## 🧪 Testes

```bash
# Executar todos os testes
.\mvnw.cmd test

# Testes implementados
- 8 testes unitários (JwtUtil)
- 7 testes de integração (Authentication)
- Total: 15 testes automatizados
```

## 🔧 Configuração Avançada

### Banco de Dados
Credenciais SQL Server (application.properties) definidas via variáveis de ambiente:
```properties
spring.datasource.url={$DB_URL}
spring.datasource.username={$DB_USERNAME}
spring.datasource.password={$DB_PASSWORD}
```

### RabbitMQ
Filas configuradas automaticamente:
- `gostwi.queue.email` - Notificações por email
- `gostwi.queue.transaction.created` - Eventos de transações
- `gostwi.queue.goal.progress` - Progresso de metas
- `gostwi.queue.goal.completed` - Metas concluídas

---

## 👨‍💻 Desenvolvimento

### Estrutura do Projeto
```
src/main/java/br/com/fiap/Goals/
├── config/          # Configurações (Security, RabbitMQ, AI)
├── controller/      # Controllers REST e Web
├── dto/            # Data Transfer Objects
├── listener/       # RabbitMQ Listeners
├── model/          # Entidades JPA
├── repository/     # Repositórios Spring Data
├── security/       # JWT, Filters, UserDetailsService
└── service/        # Lógica de negócio
```

### CI/CD
GitHub Actions configurado:
- Build automático
- Execução de testes
- Upload de artefatos

---

### 🤖 Análise Financeira com IA

```bash
POST http://localhost:8080/api/ai/analyze
Content-Type: application/json

{
  "userId": 1,
  "userName": "João Silva",
  "monthlyIncome": 5000.00,
  "totalExpenses": 4200.00,
  "totalIncome": 5000.00,
  "categorySpending": [
    {
      "categoryName": "Alimentação",
      "amount": 1200.00,
      "transactionCount": 45,
      "percentageOfTotal": 28.5
    }
  ],
  "activeGoals": [
    {
      "goalTitle": "Fundo de Emergência",
      "targetAmount": 10000.00,
      "currentAmount": 3500.00,
      "progressPercentage": 35,
      "daysRemaining": 180,
      "status": "IN_PROGRESS"
    }
  ],
  "timeperiod": "month"
}
```

**Resposta:**
```json
{
  "summary": "Sua situação financeira está razoavelmente equilibrada...",
  "insights": [
    "Gastos com alimentação representam 28.5% do total...",
    "Você está economizando 16% da renda mensal..."
  ],
  "recommendations": [
    "Reduza gastos com alimentação fora de casa...",
    "Aumente a contribuição para o Fundo de Emergência..."
  ],
  "warnings": ["Taxa de economia próxima do limite mínimo"],
  "savingsSuggestion": "Economize R$ 400/mês reduzindo alimentação...",
  "healthScore": 72
}
```

## 🌍 Internacionalização

A API suporta português (BR) e inglês. Use o header `Accept-Language` ou o parâmetro `?lang=`:

```bash
# Português (padrão)
GET http://localhost:8080/api/users
Accept-Language: pt-BR

# Inglês
GET http://localhost:8080/api/users?lang=en
Accept-Language: en
```

## 📦 Paginação

Todos os endpoints de listagem suportam paginação:

```bash
GET http://localhost:8080/api/transactions?page=0&size=20&sort=transactionDate,desc
```

Parâmetros:
- `page`: Número da página (começa em 0)
- `size`: Itens por página (padrão: 20)
- `sort`: Campo e direção (asc/desc)

## 🔍 Validação

A API valida automaticamente os dados de entrada. Exemplo de erro:

```json
{
  "timestamp": "2025-11-13T14:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Erro de validação",
  "path": "/api/users",
  "fieldErrors": [
    {
      "field": "email",
      "message": "Email inválido"
    }
  ]
}
```

## 🧪 Testes

### Executar testes
```bash
.\mvnw.cmd test
```

### Cobertura Atual
- ✅ 8 testes - JwtUtil
- ✅ 7 testes - AuthenticationIntegration  
- ✅ 1 teste - Application Context
- **Total: 16 testes passando** ✅
