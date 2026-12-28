# LeiloesTDSat

Projeto desktop em Java para apoiar a rotina de uma casa de leilões. A versão
fornecida contém telas iniciais para cadastrar e listar produtos, classes de
acesso a dados e a estrutura do banco para armazenar produtos e seu status de
venda.

## Tecnologias

- Java e Java Swing
- Apache NetBeans com projeto Ant
- MySQL/MariaDB e JDBC (MySQL Connector/J)

## Banco de dados

O script `database/uc11.sql` contém a tabela `produtos` e registros de exemplo.
No MySQL Workbench, crie o schema `uc11` e importe/execute esse script nele.

## Abrir o projeto

No Apache NetBeans, escolha **File > Open Project** e selecione a pasta
`LeiloesTDSat`. As bibliotecas Connector/J fornecidas estão em `lib`.
