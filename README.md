# Investment Portfolio API

Uma aplicação Spring Boot para gerenciar transações de investimento, calcular preços médios, validar saldos e calcular lucros/perdas com arquitetura em camadas bem definida.

## 🎯 Características

- **Gerenciamento de Transações**: Registre compras e vendas de ativos (ações, FIIs, cripto).
- **Cálculo Automático de Preço Médio**: Baseado em transações de compra.
- **Validação de Saldo**: Impede venda acima da quantidade possuída.
- **Cálculo de Lucro/Perda Não Realizado**: Com preços mockados (ver seção de Preços).
- **Histórico de Transações por Ativo**: Lista completa de transações por ticker.
- **Portfólio Completo**: Visão geral de todos os ativos.
- **Soft Delete**: Mantém auditoria com exclusão suave de transações.
- **JPA Auditing**: Timestamps automáticos de criação e modificação.
- **Tratamento Global de Exceções**: Respostas JSON padronizadas.
- **Documentação Swagger**: `/swagger-ui/index.html` para explorar endpoints.
- **Testes Completos**: JUnit 5 + Mockito com cobertura de serviços e controllers.

## 🏗️ Arquitetura em Camadas

```
┌─────────────────────────────────────┐
│   REST Controller (Apresentação)    │
│   ├─ /api/transactions              │
│   └─ /api/portfolio                 │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│   Services (Lógica de Negócio)      │
│   ├─ TransactionService             │
│   │  └─ Orquestra operações         │
│   │  └─ Validações de negócio       │
│   ├─ AssetService                   │
│   │  └─ Cálculos puros financeiros  │
│   │  └─ Sem dependências de BD      │
│   └─ PriceService                   │
│      └─ Preços mockados (demo)      │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│   Repository (Acesso a Dados)       │
│   └─ TransactionRepository          │
│      └─ Queries customizadas        │
└──────────────┬──────────────────────┘
               │
┌──────────────▼──────────────────────┐
│   Entity (Modelo de Domínio)        │
│   └─ Transaction                    │
│      └─ Soft Delete                 │
│      └─ JPA Auditing                │
└─────────────────────────────────────┘
```

### Responsabilidades

- **Controller**: Recebe requisições, valida entrada, retorna DTOs
- **TransactionService**: Orquestra lógica, valida regras de negócio
- **AssetService**: Cálculos puros (testáveis, sem estado)
- **PriceService**: Fornece preços atuais (mockados para demonstração)
- **Repository**: Acesso ao banco de dados
- **Entity**: Modelo persistente com auditing
- **Exception Handler**: Trata erros globalmente com `@ControllerAdvice`
- **DTOs**: Transferência de dados sem expor entidades

## 🔧 Tecnologias

- **Java**: 8
- **Spring Boot**: 2.7.18
- **Spring Data JPA**: Com Auditing
- **H2 Database**: Em memória (desenvolvimento)
- **springdoc-openapi-ui**: Swagger 1.7.0
- **Lombok**: Reduz boilerplate
- **JUnit 5 + Mockito**: Testes unitários e de controller

## 📋 Pré-requisitos

- JDK 8+
- Maven 3.8+

## 🚀 Rodando a Aplicação

### 1. Clone o repositório
```bash
git clone https://github.com/seu-usuario/InvestimentAp.git
cd InvestimentAp
```

### 2. Execute
```bash
# Windows
mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```

### 3. Acesse
- **API**: http://localhost:8080/api/transactions
- **Swagger**: http://localhost:8080/swagger-ui/index.html
- **H2 Console**: http://localhost:8080/h2-console
    - JDBC URL: `jdbc:h2:mem:testdb`
    - User: `sa`
    - Password: `password`

## 📡 Endpoints

### POST /api/transactions
Executa uma transação (compra ou venda).

**Request:**
```json
{
  "ticker": "PETR4",
  "quantity": 10,
  "price": 25.50,
  "type": "BUY"
}
```

**Response (200):**
```json
{
  "id": 1,
  "ticker": "PETR4",
  "quantity": 10,
  "price": 25.50,
  "type": "BUY",
  "timestamp": "2026-05-05T10:30:00",
  "createdDate": "2026-05-05T10:30:00",
  "lastModifiedDate": "2026-05-05T10:30:00"
}
```

**Response (400) - Saldo Insuficiente:**
```json
{
  "error": "Insufficient Balance",
  "message": "Insufficient balance for ticker: PETR4. Available: 5, Requested: 10"
}
```

---

### GET /api/transactions/{ticker}/info
Obtém informações agregadas de um ativo, incluindo preço atual mockado e P&L não realizado.

**Response (200):**
```json
{
  "ticker": "PETR4",
  "averagePrice": 25.50,
  "totalQuantity": 10,
  "totalInvested": 255.00,
  "currentPrice": 25.50,
  "unrealizedPL": 0.00
}
```

---

### GET /api/transactions/{ticker}/average-price
Obtém o preço médio de compra de um ativo.

**Response (200):** `25.50`

---

### GET /api/transactions/{ticker}/balance
Obtém o saldo (quantidade disponível) de um ativo.

**Response (200):** `10`

---

### GET /api/transactions/{ticker}/profit-loss
Calcula o lucro ou perda não realizado de um ativo.

**Response (200):** `0.00`

---

### GET /api/transactions/{ticker}/history
Obtém o histórico de transações de um ativo específico.

**Response (200):**
```json
[
  {
    "id": 1,
    "ticker": "PETR4",
    "quantity": 10,
    "price": 25.50,
    "type": "BUY",
    "timestamp": "2026-05-05T10:30:00",
    "createdDate": "2026-05-05T10:30:00",
    "lastModifiedDate": "2026-05-05T10:30:00"
  }
]
```

---

### DELETE /api/transactions/{id}
Remove uma transação via soft delete (mantém o registro no banco com `deleted = true`).

**Response:** `204 No Content`

---

### GET /api/portfolio
Obtém a visão geral de todos os ativos com posição ativa.

**Response (200):**
```json
[
  {
    "ticker": "PETR4",
    "averagePrice": 25.50,
    "totalQuantity": 10,
    "totalInvested": 255.00,
    "currentPrice": 25.50,
    "unrealizedPL": 0.00
  }
]
```

## 💰 Preços Mockados

O `PriceService` utiliza preços fixos para fins de demonstração. Os tickers suportados e seus preços de referência são:

| Ticker | Preço (R$/USD) |
|--------|---------------|
| PETR4  | R$ 25,50      |
| VALE3  | R$ 60,00      |
| ITUB4  | R$ 30,00      |
| BBDC4  | R$ 15,00      |
| WEGE3  | R$ 35,00      |
| BTC    | $ 45.000,00   |
| ETH    | $ 2.500,00    |
| AAPL   | $ 180,00      |
| TSLA   | $ 220,00      |
| GOOGL  | $ 140,00      |

Qualquer outro ticker retorna o preço padrão de `100.00`. Em produção, este serviço seria substituído por integração com uma API de cotações (ex: Alpha Vantage, Brapi).

## 🧪 Testes

### Executar todos os testes
```bash
# Windows
mvnw.cmd test

# Linux/Mac
./mvnw test
```

### Estrutura de Testes

```
src/test/java/investimentoAPI/InvestimentAp/
├── service/
│   ├── AssetServiceTest (7 testes)
│   ├── TransactionServiceTest (8 testes)
│   └── PriceServiceTest (3 testes)
└── controller/
    ├── TransactionControllerTest (6 testes)
    └── PortfolioControllerTest (1 teste)
```

**Total**: 25 testes cobrindo Services e Controllers.

## 📊 Regras de Negócio

1. **Precisão Decimal**: Todos os valores usam `BigDecimal`
2. **Preço Médio**: Calculado apenas a partir de transações BUY
3. **Validação de Venda**: Saldo é verificado antes de executar qualquer SELL
4. **Histórico**: Soft Delete mantém rastreabilidade completa
5. **Auditing**: Timestamps automáticos via JPA Auditing
6. **Rounding**: Preço médio com 2 casas decimais (HALF_UP)

## 🔒 Tratamento de Erros

| Erro                | Status | Mensagem                                                              |
|---------------------|--------|-----------------------------------------------------------------------|
| Saldo Insuficiente  | 400    | "Insufficient balance for ticker: X. Available: Y, Requested: Z"    |
| Validação Inválida  | 400    | Listagem de campos inválidos                                          |
| Erro Geral          | 500    | "Internal Server Error"                                               |

## 📦 DTOs

### TransactionRequestDTO
- `ticker`: String (não nulo, não vazio)
- `quantity`: BigDecimal (obrigatório, positivo)
- `price`: BigDecimal (obrigatório, positivo)
- `type`: TransactionType (`BUY` ou `SELL`)

### TransactionResponseDTO
- Expõe: `id`, `ticker`, `quantity`, `price`, `type`, `timestamp`, `createdDate`, `lastModifiedDate`
- Factory method: `fromEntity(Transaction)`

### AssetInfoDTO
- `ticker`, `averagePrice`, `totalQuantity`, `totalInvested`, `currentPrice`, `unrealizedPL`

## 🏅 Padrões de Design

- **Dependency Injection**: Via construtor (`@RequiredArgsConstructor`)
- **Repository Pattern**: Abstração de dados com Spring Data JPA
- **DTO Pattern**: Separação entre entidades e camada de apresentação
- **Factory Method**: `TransactionResponseDTO.fromEntity()`
- **Global Exception Handler**: `@ControllerAdvice`
- **Pure Functions**: `AssetService` com lógica determinística e sem estado

## 📝 Exemplo de Fluxo

### 1. Comprar 100 ações PETR4 a R$25,50
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{"ticker":"PETR4","quantity":100,"price":25.50,"type":"BUY"}'
```

### 2. Verificar informações do ativo
```bash
curl http://localhost:8080/api/transactions/PETR4/info
```

### 3. Vender 30 ações a R$28,00
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{"ticker":"PETR4","quantity":30,"price":28.00,"type":"SELL"}'
```

### 4. Verificar saldo restante
```bash
curl http://localhost:8080/api/transactions/PETR4/balance
# Response: 70
```

### 5. Ver P&L não realizado
```bash
curl http://localhost:8080/api/transactions/PETR4/profit-loss
```

### 6. Ver portfólio completo
```bash
curl http://localhost:8080/api/portfolio
```

## 🔒 Princípios SOLID Aplicados

- **S**: Cada classe tem responsabilidade única
- **O**: Extensível sem modificação (novos DTOs, novos serviços)
- **L**: Services são substituíveis via interfaces
- **I**: DTOs específicos por caso de uso
- **D**: Dependências injetadas via Spring, fáceis de mockar

## 🚀 Próximos Passos (Roadmap)

- [ ] Migrar de H2 para PostgreSQL
- [ ] Integrar PriceService com API de cotações real (ex: Brapi, Alpha Vantage)
- [ ] Adicionar Spring Security (JWT)
- [ ] Paginação nos endpoints de listagem
- [ ] Docker + docker-compose
- [ ] CI/CD com GitHub Actions
- [ ] Logging estruturado (Logback/SLF4J)
- [ ] Monitoramento com Micrometer + Actuator

## 📚 Referências

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [springdoc-openapi](https://springdoc.org/)
- [JUnit 5](https://junit.org/junit5/)

## 📄 Licença

MIT