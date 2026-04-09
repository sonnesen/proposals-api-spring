# Proposals API

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.java.net/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.6-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-3.8+-blue.svg)](https://maven.apache.org/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Uma API REST para gerenciamento de propostas financeiras, desenvolvida com Spring Boot seguindo os princípios de Clean Architecture e boas práticas de desenvolvimento Java.

## 📋 Índice

- [Sobre o Projeto](#sobre-o-projeto)
- [Funcionalidades](#funcionalidades)
- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Pré-requisitos](#pré-requisitos)
- [Instalação](#instalação)
- [Execução](#execução)
- [Uso da API](#uso-da-api)
- [Documentação](#documentação)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Testes](#testes)
- [Monitoramento](#monitoramento)
- [Contribuição](#contribuição)
- [Licença](#licença)

## 🎯 Sobre o Projeto

A Proposals API é uma aplicação de gerenciamento de propostas financeiras que permite criar, atualizar, listar e gerenciar o ciclo de vida de propostas. O projeto foi desenvolvido seguindo os princípios de Clean Architecture, garantindo alta testabilidade, manutenibilidade e baixo acoplamento.

### ✨ Funcionalidades

- ✅ **Criar proposta** - Criação de novas propostas com validações de negócio
- ✅ **Listar propostas** - Listagem paginada de propostas
- ✅ **Buscar proposta** - Consulta de proposta por ID
- ✅ **Atualizar proposta** - Atualização de propostas em progresso
- ✅ **Aprovar proposta** - Aprovação de propostas
- ✅ **Rejeitar proposta** - Rejeição de propostas
- ✅ **Cancelar proposta** - Cancelamento de propostas
- ✅ **Validações de estado** - Transições de estado controladas
- ✅ **Validações de domínio** - Regras de negócio aplicadas

### 🛠 Tecnologias

| Tecnologia | Versão | Descrição |
|-----------|--------|-----------|
| **Java** | 21 | Linguagem de programação |
| **Spring Boot** | 3.5.6 | Framework principal |
| **Spring Data JPA** | 3.5.6 | Persistência de dados |
| **Spring Web** | 3.5.6 | API REST |
| **Spring Validation** | 3.5.6 | Validação de dados |
| **Spring Actuator** | 3.5.6 | Monitoramento e métricas |
| **H2 Database** | 2.x | Banco de dados em memória |
| **Lombok** | 1.18.x | Redução de boilerplate |
| **SpringDoc OpenAPI** | 2.8.13 | Documentação da API |
| **Maven** | 3.8+ | Gerenciamento de dependências |

## 🏗 Arquitetura

O projeto segue os princípios de **Clean Architecture** (Arquitetura Hexagonal), organizando o código em camadas bem definidas:

```
src/main/java/com/sonnesen/proposals/
├── application/          # Casos de uso e regras de aplicação
│   └── proposal/
│       ├── gateway/      # Interfaces de saída
│       └── usecase/      # Implementação dos casos de uso
├── domain/              # Entidades de domínio e regras de negócio
│   ├── exception/       # Exceções de domínio
│   ├── pagination/      # Objetos de valor para paginação
│   └── proposal/        # Agregado Proposal
└── infrastructure/      # Adaptadores e configurações
    ├── api/            # Controllers REST
    ├── configuration/  # Configurações Spring
    └── proposal/       # Adaptadores de persistência
```

### Benefícios da Arquitetura

- **Independência de Framework**: O domínio não depende de frameworks externos
- **Testabilidade**: Fácil criação de testes unitários e de integração
- **Flexibilidade**: Mudanças na infraestrutura não afetam o domínio
- **Manutenibilidade**: Código organizado e fácil de entender

## 📦 Pré-requisitos

Antes de executar o projeto, certifique-se de ter instalado:

- **Java 21** ou superior ([OpenJDK](https://adoptium.net/) recomendado)
- **Maven 3.8+** ([Download](https://maven.apache.org/download.cgi))
- **Git** ([Download](https://git-scm.com/downloads))

### Verificação dos Pré-requisitos

```bash
# Verificar versão do Java
java -version

# Verificar versão do Maven
mvn -version

# Verificar versão do Git
git --version
```

## 🚀 Instalação

1. **Clone o repositório**
   ```bash
   git clone https://github.com/seu-usuario/proposals-api.git
   cd proposals-api
   ```

2. **Compile o projeto**
   ```bash
   mvn clean compile
   ```

3. **Execute os testes**
   ```bash
   mvn test
   ```

4. **Gere o JAR executável**
   ```bash
   mvn clean package
   ```

## ▶️ Execução

### Desenvolvimento

```bash
# Execução com Maven
mvn spring-boot:run

# Ou usando o wrapper (Linux/Mac)
./mvnw spring-boot:run

# Ou usando o wrapper (Windows)
mvnw.cmd spring-boot:run
```

### Produção

```bash
# Executar o JAR gerado
java -jar target/proposals-api-0.0.1-SNAPSHOT.jar

# Com perfil específico
java -jar target/proposals-api-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

A aplicação estará disponível em: **http://localhost:8080**

## 📖 Uso da API

### Endpoints Principais

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/proposals` | Lista todas as propostas (paginado) |
| `POST` | `/proposals` | Cria uma nova proposta |
| `GET` | `/proposals/{id}` | Busca proposta por ID |
| `PUT` | `/proposals/{id}` | Atualiza uma proposta |
| `PATCH` | `/proposals/{id}/approve` | Aprova uma proposta |
| `PATCH` | `/proposals/{id}/reject` | Rejeita uma proposta |
| `PATCH` | `/proposals/{id}/cancel` | Cancela uma proposta |

### Exemplos de Uso

#### Criar uma nova proposta
```bash
curl -X POST http://localhost:8080/proposals \
  -H "Content-Type: application/json" \
  -d '{
    "customer_name": "João Silva",
    "amount": 10000.00,
    "term_in_months": 24
  }'
```

#### Listar propostas
```bash
curl -X GET "http://localhost:8080/proposals?page=0&size=10"
```

#### Aprovar uma proposta
```bash
curl -X PATCH http://localhost:8080/proposals/1/approve
```

### Formato das Respostas

**Proposta criada com sucesso (201 Created):**
```json
{
  "proposal_id": 1,
  "customer_name": "João Silva",
  "amount": 10000.00,
  "term_in_months": 24,
  "status": "IN_PROGRESS",
  "created_at": "2025-10-18T10:30:00Z",
  "updated_at": "2025-10-18T10:30:00Z"
}
```

**Lista paginada de propostas (200 OK):**
```json
{
  "items": [
    {
      "proposal_id": 1,
      "customer_name": "João Silva",
      "amount": 10000.00,
      "term_in_months": 24,
      "status": "APPROVED",
      "created_at": "2025-10-18T10:30:00Z",
      "updated_at": "2025-10-18T11:00:00Z"
    }
  ],
  "currentPage": 0,
  "perPage": 10,
  "total": 1
}
```

## 📚 Documentação

A documentação interativa da API está disponível através do Swagger UI:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs
- **OpenAPI YAML**: http://localhost:8080/v3/api-docs.yaml

## 📁 Estrutura do Projeto

```
proposals-api/
├── src/
│   ├── main/
│   │   ├── java/com/sonnesen/proposals/
│   │   │   ├── application/           # Camada de aplicação
│   │   │   │   └── proposal/
│   │   │   │       ├── gateway/       # Interfaces dos gateways
│   │   │   │       └── usecase/       # Casos de uso
│   │   │   ├── domain/               # Camada de domínio
│   │   │   │   ├── exception/        # Exceções de domínio
│   │   │   │   ├── pagination/       # Objetos de paginação
│   │   │   │   └── proposal/         # Entidade Proposal
│   │   │   └── infrastructure/       # Camada de infraestrutura
│   │   │       ├── api/             # Controllers REST
│   │   │       ├── configuration/   # Configurações
│   │   │       └── proposal/        # Adapters de persistência
│   │   └── resources/
│   │       └── application.properties
│   └── test/                        # Testes unitários e integração
├── target/                          # Arquivos compilados
├── pom.xml                         # Configuração Maven
├── mvnw                           # Maven Wrapper (Linux/Mac)
├── mvnw.cmd                       # Maven Wrapper (Windows)
├── requests.http                  # Exemplos de requisições HTTP
└── README.md                      # Este arquivo
```

## 🧪 Testes

### Executar todos os testes
```bash
mvn test
```

### Executar testes com relatório de cobertura
```bash
mvn test jacoco:report
```

### Executar testes de integração
```bash
mvn verify
```

### Executar teste específico
```bash
mvn test -Dtest=ProposalTest
```

## 📊 Monitoramento

O projeto inclui Spring Boot Actuator para monitoramento e observabilidade:

- **Health Check**: http://localhost:8080/actuator/health
- **Métricas**: http://localhost:8080/actuator/metrics
- **Info**: http://localhost:8080/actuator/info

### Configurações de Monitoramento

Para habilitar mais endpoints do Actuator em produção, configure no `application.properties`:

```properties
management.endpoints.web.exposure.include=health,info,metrics
management.endpoint.health.show-details=when-authorized
```