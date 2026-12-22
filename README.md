
# lab-padroes-projeto-spring (`trainingSpringFramework`)

Laboratório prático de padrões de projeto com **Spring Boot** (baseado no ecossistema de estudos/DIO, adaptado localmente para **Spring Boot 4.2.1**, **Java 27**, **Hibernate ORM 7.4.18.Final**, **H2** em memória e **Spring Cloud OpenFeign** para consulta de CEP via ViaCEP).

## Visão geral

O projeto modela o cadastro de `Cliente` associado a `Endereco` (chaveado por `cep`), expondo endpoints REST sob `ClienteRestController` e consumindo dados externos da API do ViaCEP. Durante os testes locais no IntelliJ IDEA, o foco tem sido manter o contexto subindo sem quebras de mapeamento JPA, injeção de dependência ou roteamento.

## Stack e ambiente observados

- **Linguagem / Runtime:** Java 27 (`openjdk-27.0.1.1`)
- **Framework:** Spring Boot `4.2.1` (Spring Framework `7.1.1`, Spring Web MVC, Spring Data JPA, H2 Console)
- **Persistência:** Hibernate ORM `7.4.18.Final` + HikariCP + H2 (`jdbc:h2:mem:...`)
- **Cliente HTTP:** Spring Cloud OpenFeign (`5.1.1`)
- **Documentação (em ajuste):** `springdoc-openapi-ui` (`1.5.10` presente no classpath; avaliar migração para starter compatível com Spring Boot 4 / Jakarta)
- **IDE / Build:** IntelliJ IDEA (`2026.3`), Maven (`target/classes`)

## Estrutura esperada de pacotes

```text
src/main/java/lab_padroes_projeto_spring/
├── Application.java
├── controller/
│   └── ClienteRestController.java
├── model/
│   ├── Cliente.java
│   └── Endereco.java
├── service/
│   ├── ClienteService.java
│   └── impl/
│       └── ClienteServiceImpl.java
└── repository/   # interfaces JPA (2 repositórios detectados no startup)
```


## Como executar localmente

1. Garanta que o JDK 27 esteja configurado no projeto/IntelliJ.
2. Recompile o projeto para evitar classes antigas em `target/classes` (ex.: **Build → Rebuild Project** no IntelliJ ou `mvn clean compile`).
3. Execute `lab_padroes_projeto_spring.Application`.
4. Servidor HTTP sobe em `http://127.0.0.1:8080` (context path `/`).

## Troubleshooting e decisões aplicadas no lab

* **`JdbcTypeRecommendationException` em `Endereco` (`Map<String, Object>`):** campos gerados pelo `jsonschema2pojo` (`additionalProperties`) exigem mapeamento explícito no Hibernate 7 (por exemplo, `@JdbcTypeCode(SqlTypes.JSON)` no campo quando há *field access* via `@Id`, ou remoção/isolamento em DTO caso não deva ir para o banco).
* **Falha de injeção em `ClienteRestController` (`ClienteService`):** `ClienteServiceImpl` precisa estar anotada com `@Service` do Spring (e não com `@Server` do OpenAPI/Swagger) dentro do escopo de component scan.
* **Rota inválida em `atualizar` (`/{/id}`):** corrigir a chave duplicada no mapeamento (`{id}`, sem `/{/id}`).
* **404 em `/swagger-ui.html`:** o artefato legado `springdoc-openapi-ui:1.5.10` não registra a UI adequadamente em apps Spring Boot 4 / Jakarta; trocar para o starter correspondente da linha `springdoc-openapi-starter-webmvc-ui` ao validar o Swagger.
* **Validação (`NoProviderFoundException`):** o log informa ausência de provedor de Bean Validation no classpath; não bloqueou a subida atual, mas adicione um provedor (ex.: starter de validação do Spring Boot) se passar a usar `@Valid`.
