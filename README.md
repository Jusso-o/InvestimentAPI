# Investment Portfolio API

Uma aplicação Spring Boot 3 para gerenciar transações de investimento, calcular preços médios, validar saldos e calcular lucros/perdas com arquitetura em camadas bem definida.

## 🎯 Características

- **Gerenciamento de Transações**: Registre compras e vendas de ativos (ações, FIIs, cripto).
- **Cálculo Automático de Preço Médio**: Baseado em transações de compra.
- **Validação de Saldo**: Impede venda acima da quantidade possuída.
- **Cálculo de Lucro/Perda Não Realizado**: Com preços atuais mockados.
- **Histórico de Transações**: Lista completa de transações por ativo.
- **Portfólio Completo**: Visão geral de todos os ativos.
- **Soft Delete**: Mantém auditoria com exclusão suave de transações.
- **JPA Auditing**: Timestamps automáticos de criação e modificação.
- **Tratamento Global de Exceções**: Respostas JSON padronizadas.
- **Documentação Swagger**: `/swagger-ui.html` para explorar endpoints.
- **Testes Completos**: JUnit 5 + Mockito com cobertura de serviços e controllers.

## 🏗️ Arquitetura em Camadas

```
┌─────────────────────────────────────┐
│   REST Controller (Camada Apresentação)│
│   ├─ /api/transactions (POST)       │
│   ├─ /api/transactions/{ticker}/info│
│   ├─ /api/transactions/{ticker}/...│
└──────────────┬──────────────────────┘
               │
┌──────────────▼────────────────────────┐
│   Services (Lógica de Negócio)       │
│   ├─ TransactionService              │
│   │  └─ Orquestra operações          │
│   │  └─ Validações                   │
│   └─ AssetService                    │
│      └─ Cálculos puros               │
│      └─ Sem dependências de BD       │
└──────────────┬──────────────────────┘
               │
┌──────────────▼────────────────────────┐
│   Repository (Acesso a Dados)        │
│   └─ TransactionRepository           │
│      └─ Queries customizadas         │
└──────────────┬──────────────────────┘
               │
┌──────────────▼────────────────────────┐
│   Entity (Modelo de Domínio)         │
│   └─ Transaction                     │
│      └─ Soft Delete                  │
│      └─ JPA Auditing                 │
└─────────────────────────────────────┘
```

### Responsabilidades

- **Controller**: Recebe requisições, valida entrada, retorna DTOs
- **Service**: Orquestra lógica, valida regras de negócio
- **AssetService**: Cálculos puros (testáveis, sem estado)
- **Repository**: Acesso ao banco de dados
- **Entity**: Modelo persistente com auditing
- **Exception Handler**: Trata erros globalmente
- **DTOs**: Transferência de dados sem expor entidades

## 🔧 Tecnologias

- **Java**: 17
- **Spring Boot**: 3.2.0
- **Spring Data JPA**: Com Auditing
- **H2 Database**: Em memória
- **SpringDoc OpenAPI**: Swagger 3.0
- **Lombok**: Reduz boilerplate
- **JUnit 5**: Testes unitários
- **Mockito**: Mocks e stubs

## 📋 Pré-requisitos

- JDK 17+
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
- **Swagger**: http://localhost:8080/swagger-ui.html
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
  "ticker": "AAPL",
  "quantity": 10,
  "price": 150.00,
  "type": "BUY"
}
```

**Response (200):**
```json
{
  "id": 1,
  "ticker": "AAPL",
  "quantity": 10,
  "price": 150.00,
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
  "message": "Insufficient balance for ticker: AAPL. Available: 5, Requested: 10"
}
```

---

### GET /api/transactions/{ticker}/info
Obtém informações agregadas de um ativo.

**Response (200):**
```json
{
  "ticker": "AAPL",
  "averagePrice": 145.00,
  "totalQuantity": 25,
  "totalInvested": 3625.00
}
```

---

### GET /api/transactions/{ticker}/average-price
Obtém o preço médio de um ativo.

**Response (200):** `145.00`

---

### GET /api/transactions/{ticker}/balance
Obtém o saldo (quantidade) de um ativo.

**Response (200):** `25`

---

### GET /api/transactions/{ticker}/profit-loss
Calcula o lucro ou perda não realizado de um ativo.

**Response (200):**
```json
{
  "ticker": "AAPL",
  "profitLoss": 500.00
}
```

---

### GET /api/transactions/history
Obtém o histórico completo de transações.

**Response (200):**
```json
[
  {
    "id": 1,
    "ticker": "AAPL",
    "quantity": 10,
    "price": 150.00,
    "type": "BUY",
    "timestamp": "2026-05-05T10:30:00"
  },
  {
    "id": 2,
    "ticker": "AAPL",
    "quantity": 5,
    "price": 160.00,
    "type": "SELL",
    "timestamp": "2026-05-06T10:30:00"
  }
]
```

---

### GET /api/portfolio
Obtém a visão geral do portfólio.

**Response (200):**
```json
{
  "totalInvested": 3625.00,
  "totalBalance": 5000.00,
  "assets": [
    {
      "ticker": "AAPL",
      "averagePrice": 145.00,
      "totalQuantity": 25,
      "totalInvested": 3625.00
    }
  ]
}
```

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
│   │  ├─ testCalculateAveragePrice
│   │  ├─ testCalculateAveragePriceNoBuys
│   │  ├─ testCalculateAveragePriceOnlyBuys
│   │  ├─ testCalculateTotalInvested
│   │  ├─ testCalculateTotalBalance
│   │  ├─ testCalculateTotalBalanceNegative
│   │  ├─ testCalculateUnrealizedPL
│   │  └─ testCalculateUnrealizedPLZeroQuantity
│   │
│   ├── TransactionServiceTest (8 testes)
│   │  ├─ testExecuteTransactionBuy
│   │  ├─ testExecuteTransactionSellInsufficientBalance
│   │  ├─ testExecuteTransactionSellSufficientBalance
│   │  ├─ testGetBalance
│   │  ├─ testExecuteTransactionValidation
│   │  ├─ testDeleteTransaction
│   │  ├─ testDeleteTransactionNotFound
│   │  ├─ testGetAllTickers
│   │  ├─ testGetPortfolio
│   │  └─ testGetTransactionHistory
│   │
│   └── PriceServiceTest (3 testes)
│      ├─ testGetCurrentPriceKnownTicker
│      ├─ testGetCurrentPriceUnknownTicker
│      └─ testGetCurrentPriceCaseInsensitive
│
└── controller/
   ├── TransactionControllerTest (6 testes)
   │  ├─ testExecuteTransactionBuy
   │  ├─ testGetAssetInfo
   │  ├─ testGetBalance
   │  ├─ testGetTransactionHistory
   │  ├─ testDeleteTransaction
   │  └─ testGetProfitLoss
   │
   └── PortfolioControllerTest (1 teste)
      └─ testGetPortfolio
```

**Total**: 25 testes cobrindo Services, Controllers e novas funcionalidades

## 📊 Regras de Negócio

1. **Precisão Decimal**: Todos os valores usam `BigDecimal`
2. **Preço Médio**: Calculado apenas de transações BUY
3. **Validação de Venda**: Valida saldo antes de executar SELL
4. **Histórico**: Soft Delete mantém rastro completo
5. **Auditing**: Timestamps automáticos de criação/modificação
6. **Rounding**: Preço médio com 2 casas decimais (HALF_UP)

## 🔒 Tratamento de Erros

| Erro | Status | Mensagem |
|------|--------|----------|
| Saldo Insuficiente | 400 | "Insufficient balance for ticker: X. Available: Y, Requested: Z" |
| Validação Invalid | 400 | Listagem de campos inválidos |
| Erro Geral | 500 | "Internal Server Error" |

## 📦 DTOs

### TransactionRequestDTO
- `ticker`: String (não nulo, não vazio)
- `quantity`: BigDecimal (obrigatório, positivo)
- `price`: BigDecimal (obrigatório, positivo)
- `type`: TransactionType (BUY, SELL)

### TransactionResponseDTO
- Expõe: id, ticker, quantity, price, type, timestamp, createdDate, lastModifiedDate
- Factory method: `fromEntity(Transaction)`

### AssetInfoDTO
- `ticker`: String
- `averagePrice`: BigDecimal
- `totalQuantity`: BigDecimal
- `totalInvested`: BigDecimal

### ProfitLossDTO
- `ticker`: String
- `profitLoss`: BigDecimal

## 🏅 Padrões de Design

- **Dependency Injection**: Todos os services injetados via Constructor
- **Repository Pattern**: Abstração de dados com Spring Data JPA
- **DTO Pattern**: Separação entre entidades e DTOs
- **Factory Pattern**: `TransactionResponseDTO.fromEntity()`
- **Service Locator**: TransactionService orquestra outros services
- **Global Exception Handler**: `@ControllerAdvice`
- **Pure Functions**: AssetService com lógica determinística

## 📝 Exemplo de Fluxo

### 1. Comprar 100 ações AAPL a R$150
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "ticker": "AAPL",
    "quantity": 100,
    "price": 150.00,
    "type": "BUY"
  }'
```

### 2. Verificar informações
```bash
curl http://localhost:8080/api/transactions/AAPL/info
# Response: {"ticker":"AAPL", "averagePrice":150.00, "totalQuantity":100, "totalInvested":15000}
```

### 3. Vender 30 ações a R$160
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "ticker": "AAPL",
    "quantity": 30,
    "price": 160.00,
    "type": "SELL"
  }'
```

### 4. Verificar novo saldo
```bash
curl http://localhost:8080/api/transactions/AAPL/balance
# Response: 70
```

### 5. Calcular lucro/perda
```bash
curl http://localhost:8080/api/transactions/AAPL/profit-loss
# Response: {"ticker":"AAPL", "profitLoss":500.00}
```

### 6. Obter histórico de transações
```bash
curl http://localhost:8080/api/transactions/history
# Response: [{"id":1,"ticker":"AAPL","quantity":10,"price":150.00,"type":"BUY","timestamp":"2026-05-05T10:30:00"},{"id":2,"ticker":"AAPL","quantity":5,"price":160.00,"type":"SELL","timestamp":"2026-05-06T10:30:00"}]
```

### 7. Obter visão geral do portfólio
```bash
curl http://localhost:8080/api/portfolio
# Response: {"totalInvested":3625.00,"totalBalance":5000.00,"assets":[{"ticker":"AAPL","averagePrice":145.00,"totalQuantity":25,"totalInvested":3625.00}]}
```

## 💡 Princípios de Design

1. **Separação de Responsabilidades**: Cada classe tem um propósito claro
2. **Testabilidade**: Services puros e mockáveis
3. **Imutabilidade**: DTOs e entidades bem definidas
4. **Validação**: Em múltiplas camadas (Request, Service)
5. **Auditoria**: Timestamps automáticos
6. **Precisão**: BigDecimal para valores financeiros

## 📚 Referências

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [SpringDoc OpenAPI](https://springdoc.org/)
- [JUnit 5](https://junit.org/junit5/)

## 📄 Licença

MIT

---



