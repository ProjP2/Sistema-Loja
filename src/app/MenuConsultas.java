package app;

import dao.BancoDadosException;
import dao.ClienteDAO;
import dao.VendaDAO;
import modelo.Cliente;
import modelo.ItemVenda;
import modelo.Venda;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Scanner;

public class MenuConsultas {

    private static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMATO_DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");

    private final Scanner scanner;
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final VendaDAO vendaDAO = new VendaDAO();

    public MenuConsultas(Scanner scanner) {
        this.scanner = scanner;
    }

    public void vendasPorCliente() {
        try {
            String cpf = validarCpf(lerTexto("CPF do cliente: "));
            Cliente cliente = clienteDAO.buscarPorCpf(cpf);
            if (cliente == null) {
                System.out.println("Nenhum cliente cadastrado com o CPF " + cpf + ".");
                return;
            }
            System.out.println("\nVendas de " + cliente.getNome() + ":");
            mostrarVendas(vendaDAO.listarPorCliente(cliente.getId()));
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (BancoDadosException e) {
            System.out.println("Erro no banco de dados: " + e.getMessage());
        }
    }

    public void vendasPorPeriodo() {
        try {
            LocalDate inicio = lerData("Data inicial (dd/mm/aaaa): ");
            LocalDate fim = lerData("Data final (dd/mm/aaaa): ");
            if (inicio.isAfter(fim)) {
                System.out.println("Erro: a data inicial não pode ser depois da data final.");
                return;
            }
            System.out.println("\nVendas de " + inicio.format(FORMATO_DATA) + " a " + fim.format(FORMATO_DATA) + ":");
            mostrarVendas(vendaDAO.listarPorPeriodo(inicio, fim));
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        } catch (BancoDadosException e) {
            System.out.println("Erro no banco de dados: " + e.getMessage());
        }
    }

    private void mostrarVendas(List<Venda> vendas) {
        if (vendas.isEmpty()) {
            System.out.println("Nenhuma venda encontrada.");
            return;
        }

        double totalGeral = 0;
        for (Venda venda : vendas) {
            System.out.printf("%nVenda #%d - %s - %s%n",
                    venda.getId(), venda.getData().format(FORMATO_DATA_HORA), venda.getCliente().getNome());
            for (ItemVenda item : venda.getItens()) {
                System.out.printf("  %-25s %3d x R$ %9.2f = R$ %10.2f%n",
                        item.getProduto().getNome(), item.getQuantidade(),
                        item.getPrecoUnitario(), item.getSubtotal());
            }
            System.out.printf("  Total da venda: R$ %.2f%n", venda.calcularTotal());
            totalGeral += venda.calcularTotal();
        }
        System.out.printf("%n%d venda(s). Total geral: R$ %.2f%n", vendas.size(), totalGeral);
    }

    private String lerTexto(String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }

    private LocalDate lerData(String mensagem) {
        String texto = lerTexto(mensagem);
        try {
            return LocalDate.parse(texto, FORMATO_DATA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data inválida: \"" + texto + "\". Use o formato dd/mm/aaaa.");
        }
    }

    private String validarCpf(String texto) {
        String digitos = texto.replaceAll("[^0-9]", "");
        if (digitos.length() != 11) {
            throw new IllegalArgumentException("O CPF deve ter 11 dígitos.");
        }
        return digitos;
    }
}