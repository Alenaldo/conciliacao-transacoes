# Conciliação de Transações

![CI](https://github.com/Alenaldo/conciliacao-transacoes/actions/workflows/ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-21-orange)
![JUnit](https://img.shields.io/badge/testes-JUnit%205-green)

Ferramenta de linha de comando em Java que compara o **extrato do banco** com os **lançamentos do sistema** e aponta o que não bate.

É o tipo de rotina que todo financeiro faz no fim do dia: conferir se o que entrou e saiu da conta é o mesmo que foi registrado.

## O que ela encontra

| Divergência | Quando acontece |
|---|---|
| `FALTA_NO_SISTEMA` | Está no extrato, mas ninguém lançou no sistema |
| `FALTA_NO_BANCO` | Foi lançada no sistema, mas não aparece no extrato |
| `VALOR_DIFERENTE` | Existe nos dois lados com valores diferentes |
| `DATA_DIFERENTE` | Mesmo valor, mas em datas diferentes |

Ela também soma a diferença total em reais (banco menos sistema).

## Decisões de projeto

- **`BigDecimal` para dinheiro.** `double` perde centavos em arredondamento, e `10.0` e `10.00` precisam ser o mesmo valor.
- **Busca por `HashMap`.** A conciliação custa O(n + m), não O(n × m). Um dos testes concilia 1 milhão de transações.
- **`record` do Java 21** para os dados, imutáveis e com `equals` pronto.
- **Erros com número da linha.** Um CSV ruim diz em que linha está o problema e por quê.
- **Código de saída.** `0` quando tudo bate e `1` quando há divergência, para usar em scripts e pipelines.

## Como usar

Requisitos: Java 21 e Maven.

```bash
mvn verify
java -jar target/conciliacao-transacoes-1.0.0.jar exemplos/extrato-banco.csv exemplos/lancamentos-sistema.csv
```

Saída com os arquivos de exemplo:

```
Conciliadas: 2
Divergências: 4
  VALOR_DIFERENTE   1
  FALTA_NO_SISTEMA  1
  FALTA_NO_BANCO    1
  DATA_DIFERENTE    1
  TX-1002  VALOR_DIFERENTE
  TX-1003  FALTA_NO_SISTEMA
  TX-1004  DATA_DIFERENTE
  TX-1006  FALTA_NO_BANCO
Diferença total (banco - sistema): -539.81
```

## Formato do CSV

Separado por ponto e vírgula, com cabeçalho. A descrição é opcional.

```
id;data;valor;descricao
TX-1001;2026-12-01;1500.00;Recebimento cliente Alfa
```

## Testes

Testes unitários com JUnit 5, incluindo testes parametrizados para os erros de formato:

```bash
mvn test
```

## Estrutura

```
src/main/java/io/github/alenaldo/conciliacao/
├── App.java                   # linha de comando
├── Conciliador.java           # regra de conciliação
├── LeitorCsv.java             # leitura e validação do CSV
├── Transacao.java             # record da transação
├── Divergencia.java           # record + tipos de divergência
└── ResultadoConciliacao.java  # totais e agrupamentos
```

## Licença

MIT
