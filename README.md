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
| POST | `/api/auth/register/paciente` | Registrar usuário com a permissão de paciente |
| POST | `/api/auth/register` | Criar usuário como administrador ou profissional(somente ADMIN) |
| POST | `/api/auth/login` | Login e geração de token |

### 🧑‍⚕️ Pacientes

| Método | Endpoint | Permissão | Descrição |
|--------|----------|-----------|-----------|
| POST | `/api/pacientes` | ADMIN, PROFISSIONAL, PACIENTE | Criar paciente |
| GET | `/api/pacientes/{id}` | ADMIN, PROFISSIONAL | Buscar paciente por ID |
| GET | `/api/pacientes` | ADMIN, PROFISSIONAL | Listar todos pacientes |
| PUT | `/api/pacientes/{id}` | PACIENTE, PROFISSIONAL | Atualizar registro do paciente |

### 👨‍⚕️ Profissionais de Saúde

| Método | Endpoint | Permissão | Descrição |
|--------|----------|-----------|-----------|
| POST | `/api/profissionais` | ADMIN, PROFISSIONAL | Criar profissional |
| GET | `/api/profissionais` | ADMIN | Listar todos os profissionais |
| PUT | `/api/profissionais/{id}` | ADMIN, PROFISSIONAL | Atualizar registro do profissional |
| DELETE | `/api/profissionais/{id}` | ADMIN | Deletar profissional |
| GET | `/api/profissionais/{area}` | Todas as roles | Buscar por área de atuação |
| PATCH | `/api/profissionais/{id}` | ADMIN | Ativar ou desativar profissional |

### 📅 Consultas

| Método | Endpoint | Permissão | Descrição |
|--------|----------|-----------|-----------|
| POST | `/api/consultas` | Todas as roles | Marcar consulta |
| GET | `/api/consultas/{id}` | ADMIN, PROFISSIONAL | Buscar consulta por ID |
| GET | `/api/consultas` | ADMIN, PROFISSIONAL | Lista todas as consultas |
| GET | `/api/consultas/paciente/{cpf}` | Todas as roles | Buscar consulta para determinado paciente |
| PUT | `/api/consultas/{id}` | ADMIN, PROFISSIONAL | Atualizar consulta |
| DELETE | `/api/consultas/{id}` | ADMIN, PROFISSIONAL | Deletar consulta |

### 📅 Exame

| Método | Endpoint | Permissão | Descrição |
|--------|----------|-----------|-----------|
| POST | `/api/exames` |Todas as roles | Marcar um exame |
| GET | `/api/exames/{id}` | ADMIN, PROFISSIONAL | Buscar exame por ID |
| GET | `/api/exames` | ADMIN, PROFISSIONAL | Lista todas os exames |
| GET | `/api/exames/paciente/{cpf}` | Todas as roles | Buscar exame para determinado paciente |
| PUT | `/api/exames/{id}` | ADMIN, PROFISSIONAL | Atualizar exame |
| DELETE | `/api/exames/{id}` | ADMIN, PROFISSIONAL | Deletar exame |

### 📅 Prontuário

| Método | Endpoint | Permissão | Descrição |
|--------|----------|-----------|-----------|
| POST | `/api/prontuario` |ADMIN, PROFISSIONAL | Criar um prontuário |
| GET | `/api/prontuario/{id}` | ADMIN, PROFISSIONAL | Buscar prontuário por ID |
| GET | `/api/prontuario` | ADMIN, PROFISSIONAL | Lista todas os prontuários |
| PUT | `/api/prontuario/{id}` | ADMIN, PROFISSIONAL | Atualizar prontuários |

### 📅 Receita

| Método | Endpoint | Permissão | Descrição |
|--------|----------|-----------|-----------|
| POST | `/api/receita` |ADMIN, PROFISSIONAL | Criar uma receita |
| GET | `/api/receita/{id}` | ADMIN, PROFISSIONAL | Buscar receita por ID |
| GET | `/api/receita` | ADMIN, PROFISSIONAL | Lista todas as receitas |
| PUT | `/api/receita/{id}` | ADMIN, PROFISSIONAL | Atualizar receita |

## 🧪 Testes

Os testes incluem:

- ✅ **Testes unitários de Services**
- ✅ **Testes manuais no Postman**
- ✅ **Testes de autenticação (JWT válido / inválido)**

---

## 👩‍💻 Autor

**Raquel Silva Pereira**

Projeto desenvolvido para fins educacionais – TCC Uninter.

