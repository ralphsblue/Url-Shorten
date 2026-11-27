# Url Shorten

API de encurtamento de URLs desenvolvida em Java 21 com Spring Boot.

O projeto recebe uma URL, gera um identificador curto em Base62 e redireciona o hash para o endereço original. PostgreSQL mantém os registros e Redis é usado para gerar IDs, armazenar o cache das URLs e aplicar rate limiting distribuído.

## Recursos

- Criação de URLs encurtadas
- Redirecionamento HTTP por hash
- Identificadores Base62
- Cache de redirecionamentos no Redis por 60 minutos
- Proteção contra cache stampede
- Fallback para geração de IDs no PostgreSQL
- Limite de 10 requisições por minuto por endereço IP
- Suporte ao cabeçalho `X-Forwarded-For`

## Tecnologias

- Java 21
- Spring Boot 4.0.2
- Spring Web MVC
- Spring Data JPA / Hibernate
- PostgreSQL
- Redis
- Bucket4j
- MapStruct
- Lombok
- Maven
- JUnit 5

## Pré-requisitos

- JDK 21 ou superior
- Maven
- PostgreSQL
- Redis

## Configuração

Defina as propriedades da aplicação por variáveis de ambiente ou crie `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/urlshorten
spring.datasource.username=urlshorten
spring.datasource.password=urlshorten
spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false

spring.data.redis.host=localhost
spring.data.redis.port=6379
```

Exemplo com variáveis de ambiente:

```bash
export SPRING_DATASOURCE_URL='jdbc:postgresql://localhost:5432/urlshorten'
export SPRING_DATASOURCE_USERNAME='urlshorten'
export SPRING_DATASOURCE_PASSWORD='urlshorten'
export SPRING_JPA_HIBERNATE_DDL_AUTO='update'
export SPRING_DATA_REDIS_HOST='localhost'
export SPRING_DATA_REDIS_PORT='6379'
```

## Executando PostgreSQL e Redis

Com Docker:

```bash
docker run --name urlshorten-postgres \
  -e POSTGRES_DB=urlshorten \
  -e POSTGRES_USER=urlshorten \
  -e POSTGRES_PASSWORD=urlshorten \
  -p 5432:5432 \
  -d postgres:16

docker run --name urlshorten-redis \
  -p 6379:6379 \
  -d redis:7-alpine
```

## Executando a aplicação

```bash
mvn spring-boot:run
```

Por padrão, o Spring Boot inicia em `http://localhost:8080`.

Para gerar e executar o artefato:

```bash
mvn clean package
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

## API

### Criar URL curta

```http
POST /shorten
Content-Type: application/json
```

```json
{
  "url": "https://example.com/pagina"
}
```

Exemplo com `curl`:

```bash
curl -X POST http://localhost:8080/shorten \
  -H 'Content-Type: application/json' \
  -d '{"url":"https://example.com/pagina"}'
```

Resposta:

```json
{
  "url": "https://example.com/pagina",
  "hash": "q7A9mF0"
}
```

### Redirecionar por hash

```http
GET /{hash}
```

Exemplo:

```bash
curl -I http://localhost:8080/q7A9mF0
```

Quando o hash existe, a API responde com `302 FOUND` e informa a URL original no cabeçalho `Location`. Quando o hash não existe, responde com `404 NOT FOUND`.

## Limite de requisições

Todas as rotas passam pelo interceptor de rate limiting. Cada endereço IP possui até 10 requisições por janela de 1 minuto.

Quando o limite é excedido, a API responde com `429 Too Many Requests`. Respostas permitidas incluem o cabeçalho:

```http
X-Rate-Limit-Remaining: <tokens-restantes>
```

## Estrutura do projeto

```text
src/main/java/com/example/demo/
├── config/          Configuração de web e rate limiting
├── controller/      Endpoints REST
├── core/            Geração de hashes Base62
├── dto/             Objetos de entrada e saída da API
├── entity/          Entidade persistida com JPA
├── mapper/          Conversão entre entidade e DTO
├── redis/           Configuração, cache e geração de IDs no Redis
├── repository/      Acesso aos dados com Spring Data JPA
├── service/         Regras de aplicação
└── UrlShortenApplication.java
```
