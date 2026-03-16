# Teste Técnico BASA - Pix Gatelayer Adapter

## Tecnologias

- Java: 17
- Springbot: 3.5.11
- Postgres: 15
- Redis
- Redisson
- Jooq
- RabbitMQ
- Wiremock

## Executando o projeto

### Executar os containers

Com o terminal aberto na raiz do projeto, executar o comando do docker compose:

> docker compose up -d

### Iniciar o projeto

Dependencias:
- Java 17
- Gradle 8

A depender da sua IDE, configure-a para executar a classe PixGatelayerAdapterApplication.java

Ao iniciar o projeto, ele executará automaticamente as migrations
Caso não aconteça, execute o seguinte comando:

> ./gradlew update

Em seguida precisamos atualizar as classes do Jooq.
Pare o projeto momentaneamente e execute o seguinte comando:

> ./gradlew generateJooq

Feito isso, só executar o projeto novamente.

### Documentação da Api com Swagger

O projeto possui documentação da Api. No seu navegador abra a seguinte url:

> http://localhost:8080/swagger-ui/index.html

### Conexão com a base de dados Postgres

> http://localhost:5432

Banco: pixgatelayer
Usuário: basa
Senha: pixgatelayer

### Conexão com o Redis

> http://localhost:6379

### Dashboard do RabbitMQ

> http://localhost:15672/

Usuário/Senha: guest