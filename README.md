# api-user — API REST de Usuários

API REST completa de gerenciamento de usuários construída com **Java 21**, **Spring Boot 3.3** e **Clean Architecture**. Persistência em **PostgreSQL** usando **JDBC puro** (`JdbcTemplate`), versionamento de banco com **Flyway**, logs estruturados em **JSON**, **Correlation ID** por requisição, documentação **Swagger/OpenAPI 3.0** e empacotamento com **Docker**.

---

## ✨ Características

- **Clean Architecture** com separação clara de camadas (Domain, Application, Infrastructure)
- **Java 21** usando `record` para DTOs e entidades
- **Injeção de dependência apenas via construtor** (sem `@Autowired` em campos)
- **Sem Lombok** — código nativo e limpo
- **JDBC puro** (`JdbcTemplate`) — sem JPA/Hibernate
- **Flyway** para versionamento do schema
- **Bean Validation** nos dados de entrada
- **Global Exception Handler** com respostas de erro padronizadas
- **Spring Security** usado **apenas** para hash de senha com **BCrypt** (sem autenticação de endpoints)
- **Logs estruturados em JSON** (logstash-logback-encoder) com **Correlation ID**
- **Swagger/OpenAPI 3.0**
- **Testes unitários** (JUnit 5 + Mockito) no padrão **AAA**
- **Docker** e **docker-compose** (sobe app + PostgreSQL com um comando)

---

## 🏛️ Arquitetura (Clean Architecture)

```
com.example.apiuser
├── domain                      # Núcleo do negócio (sem dependência de frameworks)
│   ├── model
│   │   └── User                # Entidade (record imutável)
│   ├── repository
│   │   └── UserRepository      # Porta de persistência (interface)
│   └── exception
│       ├── UsuarioNaoEncontradoException
│       └── RecursoDuplicadoException
│
├── application                 # Casos de uso e regras de aplicação
│   ├── dto                     # Records: CreateUserRequest, UpdateUserRequest,
│   │                           #          PatchUserRequest, UserResponse
│   ├── port
│   │   └── PasswordEncoderPort # Porta de criptografia de senha
│   └── usecase
│       ├── CreateUserUseCase
│       ├── GetUserUseCase
│       ├── UpdateUserUseCase
│       └── DeleteUserUseCase
│
└── infrastructure              # Detalhes técnicos (adaptadores)
    ├── persistence
    │   ├── UserRepositoryImpl  # Adaptador JDBC da porta UserRepository
    │   └── UserRowMapper
    ├── web
    │   ├── UserController       # Endpoints REST
    │   ├── GlobalExceptionHandler
    │   └── ErrorResponse
    ├── config
    │   ├── SecurityConfig       # BCrypt + libera endpoints
    │   ├── BCryptPasswordEncoderAdapter
    │   └── OpenApiConfig
    └── filter
        └── CorrelationIdFilter  # Correlation ID por requisição
```

**Regra de dependência:** as dependências apontam sempre para dentro. O `domain` não conhece o `application`, e nenhum dos dois conhece a `infrastructure`. As interfaces (portas) são definidas nas camadas internas e implementadas pela infraestrutura (inversão de dependência).

---

## 📋 Pré-requisitos

- **Para rodar com Docker (recomendado):** Docker e Docker Compose
- **Para rodar localmente:** Java 21, Maven 3.9+ e PostgreSQL 16

---

## 🚀 Execução com Docker (recomendado)

Sobe a aplicação **e** o PostgreSQL com um único comando:

```bash
docker-compose up --build
```

A aplicação ficará disponível em `http://localhost:8080`.

Para parar e remover os containers:

```bash
docker-compose down
```

Para remover também o volume de dados do banco:

```bash
docker-compose down -v
```

---

## 💻 Execução local (sem Docker)

1. Suba um PostgreSQL e crie o banco/usuário:

   ```sql
   CREATE USER apiuser WITH PASSWORD 'apiuser';
   CREATE DATABASE apiuser OWNER apiuser;
   ```

2. Ajuste as variáveis de ambiente (ou use os valores padrão de `application.yml`):

   ```bash
   export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/apiuser
   export SPRING_DATASOURCE_USERNAME=apiuser
   export SPRING_DATASOURCE_PASSWORD=apiuser
   ```

3. Compile e execute:

   ```bash
   mvn clean package
   java -jar target/api-user-1.0.0.jar
   ```

   Ou, em modo desenvolvimento:

   ```bash
   mvn spring-boot:run
   ```

O Flyway aplica automaticamente a migration `V1__create_users_table.sql` no start.

---

## 🧪 Testes

```bash
mvn test
```

Os testes unitários do `CreateUserUseCase` usam **JUnit 5 + Mockito** e seguem o padrão **AAA (Arrange, Act, Assert)**.

---

## 📚 Documentação da API (Swagger)

Com a aplicação no ar:

- **Swagger UI:** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON:** http://localhost:8080/v3/api-docs

---

## 🔌 Endpoints

| Método | Caminho                | Descrição                       | Status sucesso |
|--------|------------------------|---------------------------------|----------------|
| POST   | `/api/users`           | Cria um usuário                 | 201 Created    |
| GET    | `/api/users/{uuid}`    | Busca usuário por ID            | 200 OK         |
| GET    | `/api/users`           | Lista todos os usuários         | 200 OK         |
| PUT    | `/api/users/{uuid}`    | Atualiza completamente          | 200 OK         |
| PATCH  | `/api/users/{uuid}`    | Atualiza parcialmente           | 200 OK         |
| DELETE | `/api/users/{uuid}`    | Remove um usuário               | 204 No Content |

### Exemplos com `curl`

**Criar usuário:**

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"login":"joao.silva","email":"joao@email.com","senha":"senha123"}'
```

**Buscar por ID:**

```bash
curl http://localhost:8080/api/users/{uuid}
```

**Listar todos:**

```bash
curl http://localhost:8080/api/users
```

**Atualização completa (PUT):**

```bash
curl -X PUT http://localhost:8080/api/users/{uuid} \
  -H "Content-Type: application/json" \
  -d '{"login":"joao.santos","email":"joao.santos@email.com","senha":"novaSenha456"}'
```

**Atualização parcial (PATCH):**

```bash
curl -X PATCH http://localhost:8080/api/users/{uuid} \
  -H "Content-Type: application/json" \
  -d '{"email":"novo@email.com"}'
```

**Deletar:**

```bash
curl -X DELETE http://localhost:8080/api/users/{uuid}
```

---

## ⚠️ Tratamento de erros

Respostas de erro padronizadas pelo `GlobalExceptionHandler`:

| Situação                          | Status            |
|-----------------------------------|-------------------|
| Dados de entrada inválidos        | 400 Bad Request   |
| UUID/parâmetro com formato inválido | 400 Bad Request |
| Usuário não encontrado            | 404 Not Found     |
| Login ou email já cadastrado      | 409 Conflict      |
| Erro inesperado                   | 500 Internal Error|

Exemplo de corpo de erro de validação:

```json
{
  "timestamp": "2026-06-13T11:08:50.81Z",
  "status": 400,
  "erro": "Bad Request",
  "mensagem": "Um ou mais campos sao invalidos",
  "caminho": "/api/users",
  "detalhes": [
    "login: O login deve ter entre 3 e 50 caracteres",
    "senha: A senha deve ter entre 6 e 100 caracteres",
    "email: O email deve ter um formato valido"
  ]
}
```

---

## 🔐 Segurança

O Spring Security é configurado **exclusivamente** para fornecer o `PasswordEncoder` **BCrypt**, usado para gerar o hash da senha antes de persistir (`senha_cripto`). **Não há autenticação/autorização de endpoints** — todas as rotas são liberadas, conforme o requisito do projeto.

---

## 📊 Observabilidade

- **Logs estruturados em JSON** (perfil `prod`) via `logstash-logback-encoder`. No perfil `dev`, os logs são em texto legível.
- **Correlation ID:** o `CorrelationIdFilter` lê o cabeçalho `X-Correlation-Id` (ou gera um UUID) por requisição, coloca no MDC do SLF4J (propagando em **todos** os logs) e o devolve no cabeçalho da resposta.
- **Actuator:** endpoints `health`, `info` e `metrics` em `/actuator`.

Exemplo de log JSON:

```json
{"timestamp":"2026-06-13T11:09:13.77Z","mensagem":"Usuario criado com sucesso. uuid=...","logger":"com.example.apiuser.application.usecase.CreateUserUseCase","nivel":"INFO","correlationId":"meu-teste-123","aplicacao":"api-user"}
```

---

## ⚙️ Configuração

Variáveis de ambiente suportadas (com valores padrão):

| Variável                      | Padrão                                          |
|-------------------------------|-------------------------------------------------|
| `SPRING_PROFILES_ACTIVE`      | `dev`                                           |
| `SPRING_DATASOURCE_URL`       | `jdbc:postgresql://localhost:5432/apiuser`      |
| `SPRING_DATASOURCE_USERNAME`  | `apiuser`                                        |
| `SPRING_DATASOURCE_PASSWORD`  | `apiuser`                                        |

**Profiles:**
- `dev` — logs em texto, nível de log mais verboso.
- `prod` — logs em JSON, nível de log mais enxuto (usado no `docker-compose`).

---

## 🗃️ Schema do banco (Flyway)

`src/main/resources/db/migration/V1__create_users_table.sql`:

| Coluna         | Tipo           | Restrição          |
|----------------|----------------|--------------------|
| `uuid`         | `UUID`         | PK                 |
| `login`        | `VARCHAR(50)`  | NOT NULL, UNIQUE   |
| `email`        | `VARCHAR(100)` | NOT NULL, UNIQUE   |
| `senha_cripto` | `VARCHAR(255)` | NOT NULL           |

---

## 🛠️ Tecnologias

- Java 21 · Spring Boot 3.3.5
- Spring Web · Spring JDBC · Spring Security (BCrypt)
- PostgreSQL · Flyway
- logstash-logback-encoder
- springdoc-openapi (Swagger UI)
- JUnit 5 · Mockito · AssertJ
- Docker · Docker Compose
