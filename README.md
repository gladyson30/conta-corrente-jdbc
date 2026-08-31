Conta Corrente — JDBC puro

Sistema de conta corrente construído deliberadamente sem framework: sem Spring, sem Hibernate, sem Lombok. O acesso ao banco é feito com JDBC puro e o controle de transação é manual.

O objetivo não foi entregar a solução mais produtiva, e sim entender o que ferramentas como Spring Data e @Transactional fazem por baixo — e me aproximar de ecossistemas legados, comuns em instituições financeiras.

Tecnologias
Java 8 — o JDK 5 não é mais distribuído publicamente, então usei o 8 e me limitei ao subconjunto de recursos disponíveis no Java 5 (ver Decisões técnicas)
JDBC — Connection, PreparedStatement, ResultSet
PostgreSQL 16
JUnit 4
Maven
Funcionalidades
Operação	Descrição
Abrir conta	Cria conta com saldo inicial zero
Depositar	Credita valor e registra movimentação
Sacar	Debita valor, validando saldo disponível
Transferir	Move valor entre contas, de forma atômica
Consultar saldo	Retorna o saldo atual
Extrato	Lista as movimentações da conta

Interface via menu no console.

Arquitetura
Main (menu)
   ↓
ContaService     regra de negócio e controle transacional
   ↓
ContaDAO / MovimentacaoDAO     acesso ao banco
   ↓
PostgreSQL

O Main não conhece SQL. Os DAOs não conhecem regra de negócio. O service faz a ponte e é o único responsável por abrir, confirmar ou desfazer a transação.

Controle transacional

A transferência é o núcleo do projeto. Ela executa quatro escritas que precisam acontecer juntas ou não acontecer:

UPDATE no saldo da origem
UPDATE no saldo do destino
INSERT da movimentação de saída
INSERT da movimentação de entrada

Se o processo falhasse entre a primeira e a segunda, o dinheiro sairia de uma conta sem chegar na outra. Por isso:

java
conexao.setAutoCommit(false);
try {
    // as quatro operações
    conexao.commit();
} catch (Exception e) {
    conexao.rollback();
    throw e;
}

Por padrão o JDBC confirma cada comando individualmente (autoCommit = true). Desligar esse comportamento e assumir o controle é exatamente o que a anotação @Transactional do Spring faz internamente.

Detalhe que viabiliza tudo: os DAOs recebem a Connection pelo construtor em vez de abrirem a própria. Se cada um abrisse a sua, seriam transações independentes e o rollback() desfaria apenas parte da operação.

Verificação do rollback

O comportamento foi verificado manualmente: injetei uma exceção entre a segunda e a terceira operação, executei uma transferência de R$ 100,00 entre duas contas com saldos de R$ 1000,00 e R$ 500,00, e confirmei no banco que ambos permaneceram inalterados. Removida a exceção, a mesma transferência resultou em R$ 900,00 e R$ 600,00, com as duas movimentações registradas.

Decisões técnicas

BigDecimal para valores monetários. double usa ponto flutuante binário, que não representa decimais exatamente — o erro acumula ao longo de milhares de operações. Comparações usam compareTo() e não equals(), porque este último também considera a escala (10.00 e 10.0 seriam diferentes).

Sem Lombok. Getters, setters e construtores escritos manualmente, como em código legado.

java.sql.Timestamp em vez de LocalDateTime. A API de data do Java 8 não existia no Java 5, e o Timestamp é o que o ResultSet devolve diretamente.

Restrição deliberada ao Java 5. Sem lambda, stream, Optional, try-with-resources, operador diamante ou switch com String. O fechamento de recursos é feito em blocos finally explícitos, na ordem inversa da abertura.

Sem Class.forName("org.postgresql.Driver"). Essa chamada era obrigatória no Java 5 para registrar o driver; desde o JDBC 4 o registro é automático via SPI.

Sem DTO. DTOs existem para atravessar fronteiras de serialização. Como a aplicação é de console e não expõe API, não há fronteira — adicioná-los seria complexidade sem contrapartida.

Testes de integração, não unitários com mock. O comportamento central sob teste é transacional, e mock de DAO não exercita commit ou rollback — os testes passariam sem provar nada. Mockito estava disponível (2008), mas não resolveria o problema. Os testes rodam contra um PostgreSQL real, com limpeza das tabelas antes de cada cenário.

Como rodar

1. Subir o PostgreSQL

bash
docker run --name pg-conta \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=conta_corrente \
  -p 5433:5432 -d postgres:16

2. Criar as tabelas

bash
docker exec -i pg-conta psql -U postgres -d conta_corrente < src/main/resources/schema.sql

3. Executar

bash
mvn compile exec:java -Dexec.mainClass="com.gladyson.contacorrente.Main"

Ou rodar a classe Main diretamente pela IDE.

4. Testes

bash
mvn test

Os testes exigem o banco em execução.

Melhorias futuras
Controle de concorrência com SELECT ... FOR UPDATE. Hoje, duas transferências simultâneas da mesma conta podem ler o mesmo saldo e resultar em saque acima do disponível (lost update).
Log4j no lugar de printStackTrace().
Injeção de dependência dos DAOs no service, permitindo automatizar o teste de rollback com um DAO que falha sob demanda.
Autenticação. Fora do escopo por escolha: em arquitetura bancária, autenticação é responsabilidade da camada de aplicação, não do núcleo transacional.

Desenvolvido por Gladyson Gabriel Barbosa de Freitas
