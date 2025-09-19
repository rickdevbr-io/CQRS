# CQRS Banking - Desafio Santander

Sistema bancário implementado com padrão CQRS (Command Query Responsibility Segregation) usando Java 21 e Spring Boot.

## 🏗️ Arquitetura

O sistema segue o padrão CQRS separando:

- **Camada de Comando (Write)**: Responsável pelas operações que modificam dados (cadastro, depósito, pagamento)
  - Persistência: H2 Database (SQL em memória)
  - Processamento de transações e regras de negócio

- **Camada de Consulta (Read)**: Responsável pelas consultas (saldo e histórico)
  - Cache: Redis para consultas otimizadas
  - Dados sincronizados automaticamente após comandos

## 🚀 Como Executar

### Pré-requisitos
- Java 21
- Maven 3.6+
- Redis (opcional - o sistema funciona sem)

### Execução Simples
```bash
python start.py
```

### Execução Manual
```bash
# Compilar
mvn clean compile

# Executar testes
mvn test

# Iniciar aplicação
mvn spring-boot:run
```

A aplicação estará disponível em: http://localhost:8080

## 📋 Endpoints da API

### Autenticação
- `POST /api/auth/register` - Cadastro de usuário
- `POST /api/auth/login` - Login

### Comandos (Write)
- `POST /api/commands/deposit` - Depósito
- `POST /api/commands/payment` - Pagamento de conta

### Consultas (Read)
- `GET /api/queries/balance` - Consultar saldo e histórico

### Outros
- `GET /h2-console` - Console do banco H2 (dev)

## 🔧 Funcionalidades

### ✅ Implementadas
- [x] Cadastro de usuário com validação de CPF
- [x] Autenticação JWT
- [x] Depósitos com controle de centavos
- [x] Pagamentos (permite saldo negativo)
- [x] Consulta de saldo e histórico
- [x] Cobrança de juros (2%) em saldo negativo
- [x] Cache Redis para consultas otimizadas
- [x] Padrão CQRS completo

### 🔐 Segurança
- Spring Security com JWT
- Validação de entrada com Bean Validation
- Criptografia de senhas com BCrypt

### 📊 Regras de Negócio
- CPF validado com algoritmo oficial
- Saldo negativo permitido em pagamentos
- Juros de 2% aplicados automaticamente no próximo depósito
- Histórico completo de transações

## 🧪 Testes

```bash
# Executar todos os testes
mvn test

# Executar testes específicos
mvn test -Dtest=CpfValidatorTest
mvn test -Dtest=TransactionCommandServiceTest
```

## 📝 Exemplos de Uso

### 1. Cadastro
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "João Silva",
    "cpf": "12345678909",
    "login": "joao@example.com",
    "password": "senha123"
  }'
```

### 2. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "login": "joao@example.com",
    "password": "senha123"
  }'
```

### 3. Depósito
```bash
curl -X POST http://localhost:8080/api/commands/deposit \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer SEU_JWT_TOKEN" \
  -d '{
    "amount": 100.50,
    "description": "Depósito inicial"
  }'
```

### 4. Pagamento
```bash
curl -X POST http://localhost:8080/api/commands/payment \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer SEU_JWT_TOKEN" \
  -d '{
    "amount": 50.25,
    "description": "Pagamento conta de luz"
  }'
```

### 5. Consultar Saldo
```bash
curl -X GET http://localhost:8080/api/queries/balance \
  -H "Authorization: Bearer SEU_JWT_TOKEN"
```

## 🏛️ Estrutura do Projeto

```
src/main/java/com/santander/cqrs/
├── application/
│   ├── dto/
│   │   ├── command/          # DTOs para comandos
│   │   ├── query/            # DTOs para consultas
│   │   └── response/         # DTOs de resposta
│   └── service/
│       ├── command/          # Serviços de comando
│       ├── query/            # Serviços de consulta
│       └── validation/       # Validadores
├── domain/
│   └── model/               # Entidades de domínio
├── infrastructure/
│   ├── cache/               # Serviços de cache Redis
│   ├── config/              # Configurações
│   ├── repository/          # Repositórios JPA
│   └── security/            # Configurações de segurança
└── presentation/
    └── controller/          # Controllers REST
```

## 🔍 Tecnologias Utilizadas

- **Java 21** - Linguagem principal
- **Spring Boot 3.2** - Framework principal
- **Spring Security** - Segurança e JWT
- **Spring Data JPA** - Persistência SQL
- **Spring Data Redis** - Cache
- **H2 Database** - Banco em memória
- **Maven** - Gerenciamento de dependências
- **JUnit 5** - Testes unitários

## 📈 Monitoramento

### Banco H2
- Console: http://localhost:8080/h2-console
- URL: `jdbc:h2:mem:banking_db`
- User: `sa`
- Password: `password`

### Redis
- Host: localhost:6379
- Chaves: `balance:user:{userId}`

## 🚨 Observações Importantes

1. **Saldo Negativo**: O sistema permite saldo negativo em pagamentos
2. **Juros**: Aplicados automaticamente (2%) no próximo depósito
3. **Cache**: Invalidado automaticamente após operações de escrita
4. **CPF**: Validação completa com dígitos verificadores
5. **JWT**: Token expira em 24 horas

## 🤝 Contribuição

Este projeto foi desenvolvido como parte do desafio técnico do Santander, implementando fielmente todos os requisitos solicitados com foco em:

- Arquitetura CQRS
- Boas práticas de desenvolvimento
- Testes automatizados
- Documentação completa
- Código limpo e manutenível
