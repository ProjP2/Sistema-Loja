#  Sistema-Loja — Loja com Estoque

Sistema de gerenciamento de uma loja com controle de estoque em console, desenvolvido como projeto da disciplina Programação 2 do curso de Engenharia da Computação da UFRPE (Projeto 6: Loja com estoque).

>  **Status:** Entrega 4 — sistema completo, com menu, banco de dados MySQL, nota de venda em TXT e consultas.

---

##  Sobre o projeto

O Sistema-Loja permite que uma loja pequena controle produtos, estoque, clientes e vendas pelo console, sem telas gráficas. Cada tipo de produto tem a própria regra de preço e desconto, cada venda tira os produtos do estoque numa única transação e gera uma nota em arquivo TXT.

---

##  Funcionalidades

| Código | Funcionalidade | Onde está |
|---|---|---|
| RF6.1 | Cadastrar, listar, editar e remover (ou desativar) produtos perecíveis, eletrônicos e de vestuário | `Menu` → Produtos |
| RF6.2 | Cadastrar, listar, editar e remover clientes | `Menu` → Clientes |
| RF6.3 | Registrar uma venda com vários itens para um cliente | `Menu` → Nova venda |
| RF6.4 | Calcular o preço de cada item pela regra do tipo de produto e o total da venda | `Produto.calcularPreco()`, `Venda.calcularTotal()` |
| RF6.5 | Tirar do estoque os produtos vendidos | `VendaDAO.inserir()` |
| RF6.6 | Gerar a nota de venda em arquivo TXT | `arquivo.NotaVenda` |
| RF6.7 | Buscar produtos pelo nome e listar os que estão com pouco estoque | `MenuEstoque` |
| RF6.8 | Listar as vendas por cliente e por período, com o total | `MenuConsultas` |
| RF6.9 | Repor o estoque e guardar a data da reposição (extra) | `MenuEstoque`, tabela `reposicao` |

### Regras de negócio

- **RN6.1** Perecível tem 20% de desconto quando faltam 7 dias ou menos para vencer. Produto vencido não pode ser vendido.
- **RN6.2** Eletrônico tem 5% de desconto a partir de 3 unidades do mesmo item.
- **RN6.3** Vestuário não tem desconto automático, mas pode ter um preço promocional ligado pela loja.
- **RN6.4** Não se vende mais do que o estoque tem.
- **RN6.5** O item guarda o preço da hora da venda. Mudar o preço do produto depois não altera as vendas antigas.
- **RN6.6** Gravar a venda e tirar do estoque acontecem numa única transação JDBC. Se algo falhar, nada é gravado.
- **RN6.7** Produto que já apareceu em alguma venda não pode ser removido, só desativado.
- **RN6.8** Toda venda precisa de pelo menos um item.

### Erros tratados

As exceções de regra são lançadas no pacote `modelo` (`EstoqueInsuficienteException`, `ProdutoNaoEncontradoException`, `ProdutoVencidoException` e `VendaInvalidaException`) e tratadas nos menus. Os DAOs transformam `SQLException` em `BancoDadosException`. Em qualquer erro o programa mostra uma mensagem clara e volta ao menu, sem fechar.

---

##  Menu do console

```
=== MENU PRINCIPAL ===
1 - Produtos      Cadastrar, Listar, Buscar por nome, Editar, Remover ou desativar, Repor estoque
2 - Clientes      Cadastrar, Listar, Editar, Remover
3 - Nova venda    CPF do cliente, adicionar itens, confirmar e gerar a nota
4 - Consultas     Vendas por cliente, Vendas por período, Produtos com estoque baixo
5 - Sair
```

---

##  Como executar

1. Instale o **Java 17** ou mais novo e o **MySQL** rodando em `localhost:3306`, com o usuário `root`.
2. Defina a variável de ambiente `DB_SENHA` com a senha do `root` do MySQL. No IntelliJ: *Run → Edit Configurations → Environment variables*.
3. Abra o projeto no IntelliJ e adicione o driver `lib/mysql-connector-j-9.7.0.jar` como biblioteca (*File → Project Structure → Libraries*).
4. Rode a classe `app.Main`.

O banco `sistema_loja` e as tabelas são criados sozinhos na primeira execução (`dao.CriadorBanco`). As notas de venda são salvas na pasta `notas/`, com o nome `nota_venda_<id>.txt`.

---

##  Estrutura do código

| Pacote | Conteúdo |
|---|---|
| `modelo` | `Produto` (abstrata), `ProdutoPerecivel`, `ProdutoEletronico`, `ProdutoVestuario`, `Cliente`, `Venda`, `ItemVenda`, `Estoque` e as exceções de regra |
| `dao` | `ConexaoBanco`, `CriadorBanco`, `ProdutoDAO`, `ClienteDAO`, `VendaDAO`, `ItemVendaDAO` e `BancoDadosException` |
| `arquivo` | `NotaVenda`, que gera a nota da venda em TXT |
| `app` | `Main`, `Menu`, `MenuEstoque` e `MenuConsultas` |

### Banco de dados

Tabelas `produto` (com a coluna `tipo`), `produto_perecivel`, `produto_eletronico`, `produto_vestuario`, `cliente`, `venda`, `item_venda` e `reposicao`. O `ProdutoDAO` recria o objeto da classe certa a partir do tipo guardado.

---

##  Modelagem

Todos os diagramas estão no arquivo editável **`docs/Projeto P2.drawio`** (draw.io), com 4 páginas exportadas em PNG na mesma pasta:

| Página | Conteúdo |
|---|---|
| **UML** | Diagrama de classes final, igual ao código, com atributos, métodos, pacotes e relacionamentos |
| **Menu Principal** | Estrutura e opções do menu do sistema |
| **Tabela SQL** | Modelagem das tabelas do banco de dados |
| **Explicação de venda** | Fluxo de como uma venda é realizada e como afeta o estoque |

---

##  Tecnologias

- **Linguagem:** Java 17+
- **Banco de dados:** MySQL, com JDBC (driver MySQL Connector/J 9.7.0)
- **Modelagem:** UML, com diagramas feitos no draw.io
- **Versionamento:** Git e GitHub

---

##  Equipe

| Nome | GitHub |
|---|---|
| Antonio Alves | [@Smolk-ke](https://github.com/Smolk-ke) |
| Arthur Fernandes | [@arthurr8264](https://github.com/arthurr8264) |
| Ian Araújo | [@Ian-Araujo-Silva](https://github.com/Ian-Araujo-Silva) |

---

##  Informações acadêmicas

- **Instituição:** Universidade Federal Rural de Pernambuco (UFRPE)
- **Curso:** Bacharelado em Engenharia da Computação
- **Disciplina:** Programação 2
- **Professor(a):** Michael Oliveira da Cruz
