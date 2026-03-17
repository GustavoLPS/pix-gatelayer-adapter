# Tomadas de Decisões

### Liquibase

- O liquibase é um gerenciador de banco de dados via código, não muito difundido na comunidade, porém muito mais robusto que o flyway, pois em sua versão opensource ele já permite rollback automático e é muito performático. Usar ferramentas como o flyway e liquibase, facilitam o gerenciamento do banco de dados via código com segurança, permitindo que as atualizações possam ser controladas de forma manual ou até mesmo via automática em deploy por CI.

### Jooq

- O jooq é um Orm que permite controle total do Sql, diferente do JPA/Hibernate, é possível escrever queries com autocompletar para aumentar a produtividade, tipagem e validação em tempo de compilação.
- Possui uma performance previsível, uma vez que ele executa exatamente o que foi definido para ele, sem overhead como o Hibernate(omo caching, dirty checking ou lazy loading).
- Permite também realização de testes unitários, garantindo qualidade.

### Redis / Redisson

- O Redis é um banco de dados em memória super rápido, ideal para cache de dados, 
contagem de acessos, armazenamento de sessões, fila simples e locks distribuídos. 
- Porém usar somente a API nativa do Redis tem algumas limitações como a necessidade de implementar 
manualmente os locks distribuídos.
- O Redisson é uma biblioteca Java que abstrai o Redis, adicionando estruturas de dados avançadas como 
o lock distribuído. Isso me facilitou no momento de fazer o lock da request da transação.

### RabbitMQ

- O RabbitMQ é um Message Broker tradicional que atua com sistema de filas.
- Ele é excelente para processamento assíncrono clássico, fila -> worker -> ack.
- Possui alguns pontos fortes como Retry nativo, Routing, Baixa latência e uma ótima integração com o Springboot.
- Considerando o cenário do teste, ele se encaixou perfeitamente para a aplicação do Outbox Pattern, Idempotência e Filas de processamento.

### Decisões de projeto

No projeto procurei entender bem os conceitos utilizados em Api's financeiras. Busquei a forma mais adequada de aplicar a idempotência.

Uma forma de garantir idempotência que eu encontrei, eu começo recebendo uma chave idempotencyKey do tipo UUID na request do cliente.
Com essa chave eu faço um lock de transação utilizando Redis com a biblioteca Redisson, 
isso já me faz garantir que o cliente não mande a mesma request de forma duplicada.

Garantido o lock, eu inicio o processamento da minha transação, onde eu gero um transactionId, 
que também é uma chave UUID, valido se essa chave ou a chave idempotencyKey já foram criadas, 
passando pela validação eu permito a criação da nova transação e crio em conjunto um evento no 
Outbox e concluindo com sucesso esse processamento, ele retorna para o cliente a transação criada 
com status code 202 e libera o lock feito no Redis.

Com o evento criado no Outbox, eu começo o processamento assincrono, o meu publisher, que fica monitorando 
a base de dados dos eventos, verifica quais eventos foram criados recentemente e que ainda estão com status 
de pendente e percorre a lista de eventos chamando a integração com o RabbitMQ para gerar a fila de mensagens 
com as transações pendentes.

Se acontecer algum erro no momento de publicação das mensagens na fila, o processo transacional faz com que o evento do 
outbox não seja marcado como publicado. Aqui é outra fase do processo de idempotência, onde o Outbox Pattern 
me ajuda a garantir que haja coerência entre o banco de dados e a mensageria, resolvendo o problema de mensagens 
perdidas ou duplicadas.

Gerada a fila de mensagens, o consumer verifica as mensagens não processadas e chama o processor 
para processar de fato as transações pendentes. No processor, assim que se inicia um processamento 
ele já atualiza a transação para o status de em processamento, chama a integração com o Wiremock, 
simulando a integração com a Api SOAP do banco e ao receber o status de sucesso, também atualiza 
a transação e o evento para o status de sucesso, concluindo a transação.

O status das transações podem ser consultados pelo id da transação, permitindo visualizar o atual status do processo.