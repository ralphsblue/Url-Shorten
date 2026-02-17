# Project Context: Backend Enterprise (Java 21 + Spring Boot)

## 1. Tech Stack & Environment (2026 Standards)
- **JDK:** Java 21+ (Baseline). Use Virtual Threads (`Thread-per-request`) for all I/O operations.
- **Framework:** Spring Boot 3.4+ / 4.x. Prefer Spring AI for any LLM integrations.
- **Data:** Spring Data JPA + Hibernate 6.x.
- **Concurrency:** Enable `spring.threads.virtual.enabled=true` by default.

## 2. Clean Architecture Rules
Siga rigorosamente a separação de camadas. O agente deve falhar se houver vazamento de dependência.

- **Domain Layer (Core):** Deve ser Java puro. Zero dependências de frameworks (Spring, JPA). Contém Entities e Use Cases (Interfaces).
- **Application Layer:** Contém implementações de Services/Use Cases. Orquestra a lógica de negócio.
- **Infrastructure Layer:** Contém implementações de Repository (JPA), Clientes API, e configurações de Framework.
- **Web/API Layer:** Apenas Controllers e mapeamento de DTOs. Controllers devem ser "thin" (máximo 5 linhas por método).

## 3. Coding Standards (AI Enforcement)
- **Naming:** PascalCase para classes, camelCase para métodos. Suffixes obrigatórios: `Service`, `Repository`, `Controller`, `DTO`.
- **Exception Handling:** Use `@RestControllerAdvice` global. Proibido try-catch genérico em Services.
- **Lombok:** Permitido apenas `@Data`, `@Slf4j`, e geradores de construtores.
- **Functional Style:** Use Streams API e `Optional` extensivamente. Evite `null` a todo custo.

## 4. Agentic Behavior (Instructions for Junie/Claude)
- **Validation First:** Antes de criar qualquer código, verifique se a Entidade de Domínio já existe.
- **Test-Driven:** Ao criar um UseCase, gere automaticamente o teste unitário correspondente em `src/test/java` usando JUnit 5 e Mockito.
- **Documentation:** Todo novo endpoint deve ser acompanhado de uma atualização no contrato OpenAPI (`swagger.yaml`).
- **MCP Context:** Se precisar de informações de arquitetura externa, utilize os servidores MCP conectados para ler o Jira/Confluence do projeto.