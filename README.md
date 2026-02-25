# Email Microservices

Projeto de estudo com dois microservicos Spring Boot que se comunicam de forma assincrona via RabbitMQ:

- `event-microservice`: gerencia eventos e inscricoes.
- `email-microservice`: consome mensagens e envia e-mail de confirmacao.

## Arquitetura

Fluxo principal:

1. Cliente chama `POST /events/{eventId}/register` no `event-microservice`.
2. O servico valida lotacao do evento e salva a inscricao.
3. O servico publica uma mensagem `EmailRequestDTO` na fila RabbitMQ `fila.confirmacao.inscricao`.
4. O `email-microservice` escuta essa fila com `@RabbitListener`.
5. O `email-microservice` envia o e-mail via SMTP.

Comunicacao entre servicos:

- Transporte: RabbitMQ (AMQP).
- Fila usada em ambos os servicos: `fila.confirmacao.inscricao`.
- Conversao de mensagem: `JacksonJsonMessageConverter`.

## Estrutura do Repositorio

```text
email-microservices/
  docker-compose.yml
  .env.example
  email-microservice/
    Dockerfile
    .dockerignore
  event-microservice/
    Dockerfile
    .dockerignore
```

## Stack Tecnologica

- Java 25 (conforme `pom.xml` dos dois servicos)
- Spring Boot 4.0.3
- Spring Web MVC
- Spring AMQP
- Spring Data JPA (apenas no `event-microservice`)
- H2 in-memory (apenas no `event-microservice`)
- Spring Mail (apenas no `email-microservice`)
- RabbitMQ
- Maven Wrapper (`mvnw`, `mvnw.cmd`)
- Docker e Docker Compose

## Containerizacao

Foram adicionados:

- `event-microservice/Dockerfile` (multi-stage: build com Maven + runtime JRE)
- `email-microservice/Dockerfile` (multi-stage: build com Maven + runtime JRE)
- `.dockerignore` em ambos os servicos (reduz contexto e acelera build)
- `docker-compose.yml` com RabbitMQ + os dois microservicos

Pontos de otimizacao aplicados:

- Build multi-stage para nao levar Maven/arquivos de compilacao para imagem final.
- Runtime com imagem JRE (mais enxuta que JDK completo).
- Execucao com usuario nao-root dentro dos containers.
- Contexto de build reduzido com `.dockerignore`.

## Pre-requisitos

### Opcao A: executar com Docker (recomendado)

- Docker Desktop (ou Docker Engine + Compose plugin).

### Opcao B: executar local sem Docker

- JDK 25 configurado no ambiente (`JAVA_HOME`).
- RabbitMQ em execucao na porta `5672`.
- Conta SMTP valida para envio de e-mails.

## Variaveis de Ambiente

Existe um arquivo base na raiz:

- `.env.example`

Crie seu `.env` a partir dele:

```powershell
Copy-Item .env.example .env
```

Variaveis usadas no `docker-compose.yml`:

- `RABBITMQ_DEFAULT_USER` (default `guest`)
- `RABBITMQ_DEFAULT_PASS` (default `guest`)
- `EMAIL_USER` (obrigatoria para envio SMTP)
- `EMAIL_PASS` (obrigatoria para envio SMTP)

## Subindo Tudo com Docker Compose

Na raiz do projeto:

```powershell
docker compose up --build -d
```

Ver logs:

```powershell
docker compose logs -f
```

Parar e remover containers/rede:

```powershell
docker compose down
```

Parar e remover tambem volumes:

```powershell
docker compose down -v
```

Servicos expostos:

- `event-microservice`: `http://localhost:8081`
- `email-microservice`: `http://localhost:8080`
- RabbitMQ Management: `http://localhost:15672`

## Executando Localmente (sem Docker)

Abra dois terminais, um para cada servico.

### 1) Subir `email-microservice`

```powershell
cd email-microservice
.\mvnw.cmd spring-boot:run
```

Porta: `8080`.

### 2) Subir `event-microservice`

```powershell
cd event-microservice
.\mvnw.cmd spring-boot:run
```

Porta: `8081`.

## Endpoints

## `event-microservice` (`http://localhost:8081`)

- `GET /events` -> lista eventos.
- `GET /events/upcoming` -> lista proximos eventos.
- `POST /events` -> cria evento.
- `POST /events/{eventId}/register` -> registra participante e dispara email assincrono.

### Exemplo: criar evento

```bash
curl -X POST http://localhost:8081/events \
  -H "Content-Type: application/json" \
  -d '{
    "maxParticipants": 100,
    "registeredParticipants": 0,
    "date": "31/12/2026",
    "title": "Workshop Spring",
    "description": "Evento de testes"
  }'
```

### Exemplo: registrar participante

```bash
curl -X POST http://localhost:8081/events/{eventId}/register \
  -H "Content-Type: application/json" \
  -d '{
    "participantEmail": "usuario@exemplo.com"
  }'
```

Resposta do registro:

```json
{
  "success": true,
  "message": "Inscricao confirmada!",
  "status": "CREATED"
}
```

## `email-microservice` (`http://localhost:8080`)

- `POST /api/v1/email/send` -> envio direto de email (teste manual sem RabbitMQ).

### Exemplo: envio direto

```bash
curl -X POST http://localhost:8080/api/v1/email/send \
  -H "Content-Type: application/json" \
  -d '{
    "to": "usuario@exemplo.com",
    "subject": "Teste",
    "body": "Mensagem de teste"
  }'
```

## Persistencia e Mensageria

- `event-microservice` usa H2 em memoria (`jdbc:h2:mem:testdb`).
- Console H2 habilitado em: `http://localhost:8081/h2-console`.
- Fila RabbitMQ e duravel (`new Queue(..., true)`).

## Observabilidade Basica

Logs esperados no fluxo:

- `event-microservice`: log de envio para RabbitMQ (`EmailProducer`).
- `email-microservice`: log de consumo e processamento (`EmailListener`).

## Troubleshooting

1. `docker compose up` falha no build:
   - confira se Docker esta em execucao;
   - rode `docker compose build --no-cache`.

2. Registro nao dispara email:
   - confirme se o evento nao esta lotado;
   - confirme se o `eventId` existe;
   - valide credenciais/host do RabbitMQ nos dois servicos.

3. Mensagem fica na fila e email nao sai:
   - verifique `EMAIL_USER` e `EMAIL_PASS` no `.env`;
   - confira autenticacao SMTP (senha de app no Gmail);
   - confira logs do `email-microservice`.

4. Erro de build `release version 25 not supported` fora do Docker:
   - instale/configure JDK 25;
   - ou ajuste `java.version` no `pom.xml` para a versao instalada.

## Melhorias Recomendadas

- Adicionar testes de integracao para fluxo completo (registro -> fila -> envio).
- Adicionar OpenAPI/Swagger para documentacao automatica.
- Implementar DLQ/retry para falhas no envio de email.
- Externalizar configuracoes sensiveis com Secret Manager.
