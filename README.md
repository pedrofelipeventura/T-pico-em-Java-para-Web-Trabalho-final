# EventIF — Sistema de Gestão de Eventos Acadêmicos

Tópicos em Java para a Web — Prof. Corneli Gomes Furtado Júnior — IFCE Campus Fortaleza

**Integrante:** Pedro Felipe Monteiro Ventura

**Vídeo:** https://youtu.be/Bs8BSTbUBkw

## Tecnologias

Java 21, Spring Boot 3.5, Spring MVC + Thymeleaf, Spring Data JPA, Spring Security 6, PostgreSQL 16, Maven.

## Como subir com Docker (recomendado)

Pré-requisito: Docker com Docker Compose v2.

```bash
git clone https://github.com/pedrofelipeventura/T-pico-em-Java-para-Web-Trabalho-final.git eventif
cd eventif
docker compose up --build
```

Acesse **http://localhost:8080**. A primeira execução demora, pois baixa as dependências.

- Parar: `Ctrl+C` ou `docker compose down`
- Apagar o banco e recriar os dados de exemplo: `docker compose down -v`

## Como subir sem Docker

Pré-requisitos: JDK 21, Maven 3.9+ e PostgreSQL 14+.

1. Crie o usuário e o banco (no `psql`, como superusuário):

   ```sql
   CREATE USER eventif WITH PASSWORD 'eventif';
   CREATE DATABASE eventif OWNER eventif;
   ```

2. Execute `mvn spring-boot:run`
3. Acesse http://localhost:8080

## Variáveis de ambiente

Todas são opcionais; os valores padrão servem para desenvolvimento local.

| Variável | Padrão |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/eventif` |
| `DB_USER` | `eventif` |
| `DB_PASSWORD` | `eventif` |
| `ADMIN_EMAIL` | `admin@eventif.com` |
| `ADMIN_PASSWORD` | `admin123` |

No Docker, os valores ficam em `docker-compose.yml`.

## Usuários de teste

| Perfil | Email | Senha |
|---|---|---|
| Administrador | admin@eventif.com | admin123 |
| Organizador | organizador@eventif.com | org123 |
| Organizador (segundo, para testar o 403) | organizador2@eventif.com | org123 |
| Participante | participante@eventif.com | part123 |

São senhas apenas de demonstração.

## Testes

Usam H2 em memória; não precisam de PostgreSQL.

```bash
mvn test
```

Ou, somente com Docker (Linux, macOS ou PowerShell):

```bash
docker run --rm -v "${PWD}:/app" -w /app maven:3.9-eclipse-temurin-21 mvn -B test
```

## Estrutura

Pacote base `br.edu.ifce.eventif`:

| Pacote | Conteúdo |
|---|---|
| `model` | Entidades JPA e enums |
| `repository` | Interfaces Spring Data JPA |
| `service` | Regras de negócio (RN01–RN07) |
| `controller` | Rotas Spring MVC |
| `dto` | Objetos de formulário (Bean Validation) e de tela |
| `security` | `SecurityConfig` e `UsuarioDetailsService` |
| `config` | Dados iniciais e relógio |
| `exception` | Exceções da aplicação |

Telas em `src/main/resources/templates` (layout comum em `fragments/layout.html`).

## Decisões

- Quem recebe o perfil de organizador mantém o de participante. A mudança vale no próximo login.
- Evento encerrado não pode ser editado, mas a presença ainda pode ser registrada.
- Não é possível excluir categoria com eventos, nem evento ou atividade com inscrições.

## Extras

- **EX02:** impede inscrição em atividades com horários sobrepostos.
- **EX04:** testes JUnit das regras de negócio e da segurança.

Não implementados: EX01 (lista de espera) e EX03 (certificado em PDF).
