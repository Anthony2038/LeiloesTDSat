# LeiloesTDSat

Aplicação desktop em Java para apoiar a rotina de uma casa de leilões. A tela
principal permite cadastrar produtos, e a tela de listagem consulta os
registros persistidos no banco e exibe ID, nome, valor e status.

## Funcionalidades

- A tela `cadastroVIEW` é a classe principal configurada no projeto NetBeans.
- O botão **Salvar** valida o nome e o valor e grava o produto com status
  inicial **A Venda**.
- A interface confirma o cadastro ou informa erros de validação e conexão.
- **Consultar Produtos** abre a listagem de produtos consultados no banco.
- Na listagem, informe o ID e use **Vender** para atualizar o status para
  **Vendido**; produtos já vendidos ou IDs inexistentes são informados.
- **Consultar Vendas** abre a tela de produtos vendidos, filtrados no banco.

## Tecnologias

- Java e Java Swing
- Apache NetBeans com projeto Ant
- MySQL/MariaDB e JDBC (MySQL Connector/J)

## Banco de dados

O script `database/uc11.sql` contém a tabela `produtos` e registros de exemplo.
No MySQL Workbench, crie o schema `uc11` e importe/execute esse script nele. A
conexão local está configurada em `src/conectaDAO.java` para o usuário `root`
sem senha; ajuste-a se as credenciais locais forem diferentes.

## Abrir o projeto

No Apache NetBeans, escolha **File > Open Project** e selecione a pasta
`LeiloesTDSat`. As bibliotecas Connector/J fornecidas estão em `lib`.

Os testes do DAO podem ser executados compilando `src` e `test` com Java 18 ou
mais recente e executando a classe `ProdutosDAOTest`. O teste usa um driver JDBC
simulado para verificar cadastro, venda, listagens e propagação de falhas sem
precisar de um servidor MySQL.
