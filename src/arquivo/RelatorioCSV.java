package arquivo;
import modelo.Emprestimo;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
public class RelatorioCSV {
    private static final String SEPARADOR = ";";
    private static final String CABECALHO = "id;usuario;tipo;matricula;livro;autor;data_emprestimo;" + "data_prevista;data_devolucao;status;multa";
            public void gerar(List<Emprestimo> emprestimos, Path destino) throws IOException {
                try (PrintWriter saida = new PrintWriter(Files.newBufferedWriter(destino, StandardCharsets.UTF_8))) {
                    saida.print((char) 0xFEFF);
                    saida.println(CABECALHO);
                    for (Emprestimo e : emprestimos) {
                        saida.println(linha(e));
                    }
                }
            }
            private String linha(Emprestimo e) {
                double multa = e.getStatus().equals(Emprestimo.ABERTO) ? e.calcularMulta() : e.getValorMulta();
                return String.join(SEPARADOR,
                String.valueOf(e.getId()),
                campo(e.getUsuario().getNome()),
                e.getUsuario().getClass().getSimpleName(),
                campo(e.getUsuario().getMatricula()),
                campo(e.getLivro().getTitulo()),
                campo(e.getLivro().getAutor()),
                e.getDataEmprestimo().toString(),
                e.getDataDevolucaoPrevista().toString(),
                (e.getDataDevolucaoReal() == null) ? "" : e.getDataDevolucaoReal().toString(),
                e.getStatus(),
                String.format(Locale.forLanguageTag("pt-BR"), "%.2f", multa));
            }
            private String campo(String texto) {
                if (texto == null) {
                return "";
                }
                if (texto.contains(SEPARADOR) || texto.contains("\"") || texto.contains("\n")) {
                return "\"" + texto.replace("\"", "\"\"") + "\"";
            }
            return texto;
        }
    }
