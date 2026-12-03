package app;

import dao.BancoDadosException;
import dao.ProdutoDAO;
import modelo.Produto;
import modelo.ProdutoNaoEncontradoException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class MenuEstoque {

    private static final int LIMITE_PADRAO = 5;

    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm:ss");

    private final Scanner scanner;
    private final ProdutoDAO produtoDAO = new ProdutoDAO();

    public MenuEstoque(Scanner scanner) {
        this.scanner = scanner;
    }

    public void buscarPorNome() {
        try {
            String trecho = lerTexto("Trecho do nome: ");
            if (trecho.isBlank()) {
                throw new IllegalArgumentException("Digite pelo menos uma letra do nome.");
            }

            List<Produto> produtos = produtoDAO.buscarPorNome(trecho);
            if (produtos.isEmpty()) {
                System.out.println("Nenhum produto encontrado com \"" + trecho + "\".");
                return;
            }

            System.out.println(produtos.size() + " produto(s) encontrado(s):");
            for (Produto p : produtos) {
                System.out.println(descrever(p));
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (BancoDadosException e) {
            System.out.println("Erro no banco de dados: " + e.getMessage());
        }
    }

    public void listarEstoqueBaixo() {
        try {
            String texto = lerTexto("Limite [" + LIMITE_PADRAO + "]: ");
            int limite = texto.isBlank() ? LIMITE_PADRAO : converterInteiro(texto, "O limite");
            if (limite < 0) {
                throw new IllegalArgumentException("O limite não pode ser negativo.");
            }

            List<Produto> produtos = produtoDAO.listarEstoqueBaixo(limite);
            if (produtos.isEmpty()) {
                System.out.println("Nenhum produto ativo com estoque até " + limite + ".");
                return;
            }

            System.out.println("Produtos ativos com estoque até " + limite + ":");
            for (Produto p : produtos) {
                System.out.println(descrever(p));
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (BancoDadosException e) {
            System.out.println("Erro no banco de dados: " + e.getMessage());
        }
    }

    public void reporEstoque() {
        try {
            int id = converterInteiro(lerTexto("Id do produto: "), "O id");
            Produto produto = produtoDAO.buscarPorId(id);
            if (produto == null) {
                throw new ProdutoNaoEncontradoException("Produto não encontrado.");
            }
            System.out.println("Produto: " + descrever(produto));

            int quantidade = converterInteiro(lerTexto("Quantidade a repor: "), "A quantidade");
            LocalDateTime data = produtoDAO.reporEstoque(id, quantidade);

            Produto atualizado = produtoDAO.buscarPorId(id);
            System.out.println("Reposição registrada: +" + quantidade + " unidade(s) de " + atualizado.getNome() + ".");
            System.out.println("Estoque atual: " + atualizado.getQuantidadeEstoque());
            System.out.println("Data da reposição: " + data.format(FORMATO_DATA_HORA));
        } catch (IllegalArgumentException | ProdutoNaoEncontradoException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (BancoDadosException e) {
            System.out.println("Erro no banco de dados: " + e.getMessage());
        }
    }

    private String descrever(Produto p) {
        return String.format("%d - %s - %s - R$ %.2f - estoque %d%s",
                p.getId(), p.getNome(), p.getTipo(), p.getPrecoBase(), p.getQuantidadeEstoque(),
                p.isAtivo() ? "" : " [DESATIVADO]");
    }

    private String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }

    private int converterInteiro(String texto, String campo) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + " deve ser um número inteiro.");
        }
    }
}
