# Job Application Tracker API

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-JWT-6DB33F?style=flat-square&logo=springsecurity&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=flat-square&logo=docker&logoColor=white)
![CI](https://github.com/Ramon-BG/job-application-tracker-api/actions/workflows/ci.yml/badge.svg)

API REST para acompanhar candidaturas de emprego: empresas, vagas, histórico de etapas do processo seletivo e estatísticas de conversão.

## Motivação

Comecei esse projeto enquanto eu mesmo estava organizando minha busca de vaga em planilhas soltas. Decidi construir a ferramenta que eu precisava — e ao mesmo tempo, usar esse domínio (que eu entendo bem, na prática) para praticar as partes do ecossistema Spring que eu não tinha exercitado a fundo no trabalho: autenticação com JWT, testes automatizados de ponta a ponta e containerização.

## Funcionalidades

- Cadastro e login com autenticação **JWT** (Spring Security)
- CRUD de candidaturas, vinculadas ao usuário autenticado
- Empresas criadas automaticamente a partir do nome informado (get-or-create)
- **Histórico de status**: cada mudança de etapa (aplicado → triagem → teste técnico → entrevista → oferta/recusa) fica registrada com data e observações
- Filtro de candidaturas por status e empresa, com paginação
- Endpoint de **estatísticas**: total de candidaturas, distribuição por status, taxa de resposta, taxa de entrevista e taxa de oferta — calculadas a partir do histórico real, não só do status atual
- Documentação interativa via Swagger UI

## Arquitetura

```mermaid
erDiagram
    USER ||--o{ JOB_APPLICATION : "possui"
    COMPANY ||--o{ JOB_APPLICATION : "recebe"
    JOB_APPLICATION ||--o{ STATUS_HISTORY : "registra"

    USER {
        Long id
        String name
        String email
        String passwordHash
    }
    COMPANY {
        Long id
        String name
        String website
    }
    JOB_APPLICATION {
        Long id
        String position
        String status
        LocalDate appliedDate
    }
    STATUS_HISTORY {
        Long id
        String status
        String notes
        Instant changedAt
    }
```

Camadas: `controller` → `service` → `repository`, com DTOs dedicados para request/response (as entidades JPA nunca são expostas diretamente pela API) e um `GlobalExceptionHandler` centralizando o tratamento de erros.

## Como rodar

### Opção 1 — Docker Compose (recomendado)

```bash
docker compose up --build
```

A API sobe em `http://localhost:8080`, já conectada a um PostgreSQL provisionado junto.

### Opção 2 — Local, com H2 em memória

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=test
```

Não requer banco de dados instalado — usa H2 em memória (o mesmo perfil usado pelos testes automatizados).

### Documentação da API

Com a aplicação rodando, a documentação interativa (Swagger UI) fica disponível em:

```
http://localhost:8080/docs
```

## Exemplo de uso

```bash
# Registrar usuário
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Ramon","email":"ramon@example.com","password":"senha12345"}'

# Login (retorna o token JWT)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"ramon@example.com","password":"senha12345"}'

# Criar uma candidatura (substitua TOKEN pelo token retornado acima)
curl -X POST http://localhost:8080/api/applications \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"companyName":"Nubank","position":"Desenvolvedor Backend Júnior","appliedDate":"2026-08-01"}'

# Ver estatísticas
curl http://localhost:8080/api/stats/summary -H "Authorization: Bearer TOKEN"
```

## Testes

```bash
mvn test
```

15 testes automatizados: testes unitários da camada de serviço (JUnit 5 + Mockito) e testes de integração ponta a ponta via MockMvc (registro → login → criação de candidatura → mudança de status → estatísticas), rodando contra H2 em memória. A suíte roda automaticamente em CI a cada push (ver badge acima).

## Stack técnica

| Camada | Tecnologias |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 3.3 (Web, Data JPA, Security, Validation) |
| Autenticação | JWT (jjwt) + BCrypt |
| Banco de dados | PostgreSQL (produção/Docker) · H2 (testes) |
| Testes | JUnit 5, Mockito, MockMvc, AssertJ |
| Documentação | springdoc-openapi / Swagger UI |
| Containerização | Docker, Docker Compose (build multi-stage) |
| CI | GitHub Actions |

## Possíveis evoluções

- Paginação e ordenação configuráveis via query params na listagem de candidaturas
- Refresh tokens (hoje o JWT expira e exige novo login)
- Testcontainers para rodar os testes de integração contra PostgreSQL real, não só H2
- Endpoint de exportação (CSV) dos dados de candidaturas

## Licença

MIT
