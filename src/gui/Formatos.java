package gui;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
    public final class Formatos {
        private static final DateTimeFormatter DATA =
        DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
        private static final Locale BRASIL = Locale.forLanguageTag("pt-BR");
        private Formatos() {
        }
        public static String data(LocalDate data) {
            return (data == null) ? "" : data.format(DATA);
        }
        public static LocalDate lerData(String texto) {
        try {
            return LocalDate.parse(texto.trim(), DATA);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Data inválida: \"" + texto.trim() + "\". Use o formato dd/mm/aaaa.");
        }
}
    public static String dinheiro(double valor) {
        return String.format(BRASIL, "R$ %.2f", valor);
        }
        public static int lerInteiro(String texto, String nomeDoCampo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("O campo \"" + nomeDoCampo + "\" precisa ser um número inteiro.");
        }
    }
}
