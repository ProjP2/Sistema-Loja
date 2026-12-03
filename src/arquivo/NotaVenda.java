package arquivo;

import modelo.ItemVenda;
import modelo.Venda;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class NotaVenda {

    private static final Path PASTA = Path.of("notas");
    private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String LINHA = "-".repeat(72);

    public static Path gerar(Venda venda) throws IOException {
        if (venda == null || venda.getId() <= 0) {
            throw new IllegalArgumentException("Só é possível gerar a nota de uma venda já registrada.");
        }

        Files.createDirectories(PASTA);
        Path arquivo = PASTA.resolve("nota_venda_" + venda.getId() + ".txt");
        Files.writeString(arquivo, montarTexto(venda), StandardCharsets.UTF_8);
        return arquivo;
    }

    static String montarTexto(Venda venda) {
        StringBuilder nota = new StringBuilder();
        nota.append("LOJA COM ESTOQUE - NOTA DE VENDA\n");
        nota.append(LINHA).append('\n');
        nota.append("Venda nº: ").append(venda.getId()).append('\n');
        nota.append("Data:     ").append(venda.getData().format(FORMATO_DATA)).append('\n');
        nota.append("Cliente:  ").append(venda.getCliente().getNome())
                .append(" (CPF ").append(formatarCpf(venda.getCliente().getCpf())).append(")\n");
        nota.append(LINHA).append('\n');
        nota.append(String.format("%-34s %5s %14s %14s%n", "Produto", "Qtd", "Preço unit.", "Subtotal"));

        for (ItemVenda item : venda.getItens()) {
            nota.append(String.format("%-34s %5d %14s %14s%n",
                    item.getProduto().getNome(), item.getQuantidade(),
                    dinheiro(item.getPrecoUnitario()), dinheiro(item.getSubtotal())));
        }

        nota.append(LINHA).append('\n');
        nota.append(String.format("%-34s %5s %14s %14s%n", "TOTAL", "", "", dinheiro(venda.calcularTotal())));
        return nota.toString();
    }

    private static String dinheiro(double valor) {
        return String.format(BRASIL, "R$ %.2f", valor);
    }

    private static String formatarCpf(String cpf) {
        if (cpf == null || cpf.length() != 11) {
            return cpf;
        }
        return cpf.substring(0, 3) + "." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-" + cpf.substring(9);
    }
}