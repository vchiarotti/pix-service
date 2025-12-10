# Pix Service

Microserviço de carteira digital com suporte a Pix implementado em Java/Spring Boot seguindo arquitetura hexagonal (portos e adaptadores).

## Requisitos

- Java 17+
- Maven 3.6+
- PostgreSQL 15+
- Docker e Docker Compose (opcional)

## Execução

### Banco de Dados

```bash
docker-compose up -d
```

### Aplicação

```bash
mvn clean install
mvn spring-boot:run
```

Aplicação disponível em `http://localhost:8080`

## Endpoints

### Carteira

#### Criar carteira
```bash
curl -X POST http://localhost:8080/wallets \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123"
  }'
```

#### Registrar chave Pix
```bash
curl -X POST http://localhost:8080/wallets/550e8400-e29b-41d4-a716-446655440000/pix-keys \
  -H "Content-Type: application/json" \
  -d '{
    "keyValue": "user@example.com",
    "keyType": "EMAIL"
  }'
```

**Tipos de chave**: `EMAIL`, `PHONE`, `EVP`

**Exemplo com telefone**:
```bash
curl -X POST http://localhost:8080/wallets/550e8400-e29b-41d4-a716-446655440000/pix-keys \
  -H "Content-Type: application/json" \
  -d '{
    "keyValue": "+5511999999999",
    "keyType": "PHONE"
  }'
```

#### Consultar saldo atual
```bash
curl -X GET http://localhost:8080/wallets/550e8400-e29b-41d4-a716-446655440000/balance
```

#### Consultar saldo histórico
```bash
curl -X GET "http://localhost:8080/wallets/550e8400-e29b-41d4-a716-446655440000/balance?at=2025-01-15T10:00:00Z"
```

#### Depósito
```bash
curl -X POST http://localhost:8080/wallets/550e8400-e29b-41d4-a716-446655440000/deposit \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 100.00
  }'
```

#### Saque
```bash
curl -X POST http://localhost:8080/wallets/550e8400-e29b-41d4-a716-446655440000/withdraw \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 50.00
  }'
```

### Pix

#### Transferência Pix
```bash
curl -X POST http://localhost:8080/pix/transfers \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: 123e4567-e89b-12d3-a456-426614174000" \
  -d '{
    "fromWalletId": "550e8400-e29b-41d4-a716-446655440000",
    "toPixKey": "user@example.com",
    "amount": 25.50
  }'
```

**Importante**: Sempre inclua o header `Idempotency-Key` com um UUID único.

#### Webhook (simulado)
```bash
curl -X POST http://localhost:8080/pix/webhook \
  -H "Content-Type: application/json" \
  -d '{
    "endToEndId": "E123456789012345678901234567890",
    "eventId": "550e8400-e29b-41d4-a716-446655440001",
    "eventType": "CONFIRMED",
    "occurredAt": "2025-01-15T10:00:00Z"
  }'
```

**Tipos de evento**: `CONFIRMED`, `REJECTED`

**Exemplo de rejeição**:
```bash
curl -X POST http://localhost:8080/pix/webhook \
  -H "Content-Type: application/json" \
  -d '{
    "endToEndId": "E123456789012345678901234567890",
    "eventId": "550e8400-e29b-41d4-a716-446655440002",
    "eventType": "REJECTED",
    "occurredAt": "2025-01-15T10:05:00Z"
  }'
```

## Testes

```bash
mvn test
```

## Métricas

Disponíveis em `http://localhost:8080/actuator/prometheus`

Principais métricas:
- `pix.transfer.created` - Transferências criadas
- `pix.transfer.confirmed` - Transferências confirmadas
- `pix.transfer.rejected` - Transferências rejeitadas
- `pix.webhook.received` - Webhooks recebidos
- `pix.webhook.duplicate` - Webhooks duplicados
- `pix.concurrency.conflict` - Conflitos de concorrência

## Arquitetura

O projeto segue arquitetura hexagonal com separação em:

- **Domain**: Entidades de negócio e portos (interfaces)
- **Application**: Casos de uso (orquestração)
- **Infrastructure**: Adaptadores de persistência (JPA)
- **Presentation**: Adaptadores de entrada (REST)

## Decisões Técnicas

- **Ledger Pattern**: Todas operações registradas em `transactions` para auditoria
- **Optimistic Locking**: Controle de concorrência com campo `version`
- **Idempotência**: Tabela dedicada com constraint única por scope+key
- **Retry**: Spring Retry com backoff exponencial para conflitos

Detalhes completos em [DECISIONS.md](DECISIONS.md)

## Critérios de Avaliação

Ver [CRITERIOS_AVALIACAO.md](CRITERIOS_AVALIACAO.md) para checklist completo demonstrando como cada critério está contemplado.

## Exemplo de Fluxo Completo

### 1. Criar duas carteiras
```bash
# Carteira 1
curl -X POST http://localhost:8080/wallets \
  -H "Content-Type: application/json" \
  -d '{"userId": "user1"}'

# Carteira 2
curl -X POST http://localhost:8080/wallets \
  -H "Content-Type: application/json" \
  -d '{"userId": "user2"}'
```

**Salve os IDs retornados** (ex: `wallet1Id` e `wallet2Id`)

### 2. Registrar chave Pix na carteira 2
```bash
curl -X POST http://localhost:8080/wallets/{wallet2Id}/pix-keys \
  -H "Content-Type: application/json" \
  -d '{
    "keyValue": "user2@example.com",
    "keyType": "EMAIL"
  }'
```

### 3. Fazer depósito na carteira 1
```bash
curl -X POST http://localhost:8080/wallets/{wallet1Id}/deposit \
  -H "Content-Type: application/json" \
  -d '{"amount": 1000.00}'
```

### 4. Consultar saldo da carteira 1
```bash
curl -X GET http://localhost:8080/wallets/{wallet1Id}/balance
```

### 5. Transferir Pix da carteira 1 para carteira 2
```bash
curl -X POST http://localhost:8080/pix/transfers \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: 123e4567-e89b-12d3-a456-426614174000" \
  -d '{
    "fromWalletId": "{wallet1Id}",
    "toPixKey": "user2@example.com",
    "amount": 250.00
  }'
```

**Salve o `endToEndId` retornado**

### 6. Simular webhook de confirmação
```bash
curl -X POST http://localhost:8080/pix/webhook \
  -H "Content-Type: application/json" \
  -d '{
    "endToEndId": "{endToEndId}",
    "eventId": "550e8400-e29b-41d4-a716-446655440001",
    "eventType": "CONFIRMED",
    "occurredAt": "2025-01-15T10:00:00Z"
  }'
```

### 7. Verificar saldos finais
```bash
# Saldo carteira 1 (deve ter 750.00)
curl -X GET http://localhost:8080/wallets/{wallet1Id}/balance

# Saldo carteira 2 (deve ter 250.00)
curl -X GET http://localhost:8080/wallets/{wallet2Id}/balance
```
