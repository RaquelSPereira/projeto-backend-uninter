# 🏥 SGSHS – Sistema de Gestão de Saúde e Serviços Hospitalares

### Projeto Backend – TCC Uninter
**Java | Spring Boot | PostgreSQL | Docker | JWT**

---

## 📌 Sumário
- [Sobre o Projeto](#-sobre-o-projeto)
- [Arquitetura](#-arquitetura)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Como Rodar o Projeto](#-como-rodar-o-projeto)
   - [Rodando com Docker](#️-rodando-com-docker-recomendado)
- [Banco de Dados & Migrations](#-banco-de-dados--migrations)
- [Autenticação e Segurança (JWT)](#-autenticação-e-segurança-jwt)
- [Perfis de Usuário (Roles)](#-perfis-de-usuário-roles)
- [Principais Endpoints](#-principais-endpoints)
- [Testes](#-testes)
- [Autor](#-autor)

---

## 📝 Sobre o Projeto

O **SGSHS – Sistema de Gestão de Saúde e Serviços Hospitalares** é um backend monolítico que oferece funcionalidades para:

✔ Gestão de Pacientes  
✔ Gestão de Profissionais de Saúde  
✔ Agendamento de Consultas  
✔ Autenticação e Autorização via JWT  
✔ Controle de acesso baseado em perfis (roles)

O objetivo do projeto é demonstrar boas práticas de arquitetura, segurança e documentação de uma API profissional.

---

## 🧱 Arquitetura

O sistema segue o padrão **MVC** em uma arquitetura monolítica:

- **Controllers** → Entrada das requisições REST
- **Services** → Regras de negócio
- **Repositories** → Acesso ao banco via Spring Data JPA
- **Entities / DTOs** → Modelos e objetos de transporte
- **Security** → JWT, filtros e regras de autorização
- **Migrations** → Gerenciadas pelo Flyway
- **Infraestrutura** → Docker, PostgreSQL, application.yml

### Boas práticas aplicadas:
- SOLID
- Injeção de Dependências
- Bean Validation
- DTOs para transporte seguro de dados
- Tratamento centralizado de exceções
- Camada de segurança isolada

---

## 🛠 Tecnologias Utilizadas

### **Backend**
- Java 21
- Spring Boot 3.x
- Spring Web
- Spring Data JPA
- Spring Security (JWT)
- Lombok
- Flyway
- Hibernate Validator

### **Banco**
- PostgreSQL
- Docker & Docker Compose

### **Outros**
- Maven
- Git / GitHub
- Postman

---

## 🚀 Como Rodar o Projeto

---

### ▶️ Rodando com Docker (RECOMENDADO)

1. Instale:
   - Docker
   - Docker Compose

2. Suba o banco:
```bash
docker-compose up -d
```
3. Rodar a aplicação:
```bash
mvn spring-boot:run
```

## 🗂 Banco de Dados & Migrations

O banco de dados é versionado utilizando **Flyway**, garantindo consistência e controle de evolução entre ambientes.

### 📁 Local das Migrations
As migrations estão localizadas em: 
```text
src/main/resources/db/migration
```


### 📌 O que as migrations incluem:
- Criação de tabelas
- Definição de relacionamentos
- Inserção do usuário **ADMIN** inicial

## 👥 Perfis de Usuário (Roles)

O sistema possui três perfis:

| Role | Permissão |
|------|-----------|
| **ADMIN** | Pode tudo |
| **PROFISSIONAL** | Gerencia consultas |
| **PACIENTE** | Acessa e agenda suas próprias consultas |

## 📌 Principais Endpoints

### 🔐 Autenticação

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/auth/register` | Criar usuário (somente ADMIN) |
| POST | `/api/auth/login` | Login e geração de token |

### 🧑‍⚕️ Pacientes

| Método | Endpoint | Permissão |
|--------|----------|-----------|
| POST | `/api/pacientes` | ADMIN |
| GET | `/api/pacientes/{id}` | Autenticado |
| GET | `/api/pacientes` | Autenticado |
| PUT | `/api/pacientes/{id}` | ADMIN |
| DELETE | `/api/pacientes/{id}` | ADMIN |

### 👨‍⚕️ Profissionais de Saúde

| Método | Endpoint | Permissão |
|--------|----------|-----------|
| POST | `/api/profissionais` | ADMIN |
| GET | `/api/profissionais` | Autenticado |
| GET | `/api/profissionais/{id}` | Autenticado |
| PUT | `/api/profissionais/{id}` | ADMIN |
| DELETE | `/api/profissionais/{id}` | ADMIN |

### 📅 Consultas

| Método | Endpoint | Permissão |
|--------|----------|-----------|
| GET | `/api/consultas` | Todos com login |
| POST | `/api/consultas` | ADMIN, PROFISSIONAL |
| PUT | `/api/consultas/{id}` | ADMIN, PROFISSIONAL |
| DELETE | `/api/consultas/{id}` | ADMIN |

## 🧪 Testes

Os testes incluem:

- ✅ **Testes unitários de Services**
- ✅ **Testes manuais no Postman**
- ✅ **Testes de autenticação (JWT válido / inválido)**

---

## 👩‍💻 Autor

**Raquel Silva Pereira**

Projeto desenvolvido para fins educacionais – TCC Uninter.

