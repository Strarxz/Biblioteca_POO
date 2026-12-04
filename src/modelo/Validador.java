package modelo;

import java.text.Normalizer;
import java.util.regex.Pattern;


public final class Validador {

    public static final int MAX_NOME = 100;
    public static final int MAX_MATRICULA = 20;
    public static final int MAX_TITULO = 150;
    public static final int MAX_EXEMPLARES = 9999;

    
    private static final String TRAVESSOES = "\\-\\u2013\\u2014";

  
    private static final Pattern TEM_NUMERO = Pattern.compile("\\p{N}");

  
    private static final Pattern SO_LETRAS_E_TRAVESSAO = Pattern.compile("[\\p{L} " + TRAVESSOES + "]+");

   
    private static final Pattern FORMATO_NOME = Pattern.compile(
            "\\p{L}+(?:(?: | ?[" + TRAVESSOES + "] ?)\\p{L}+)*");

    
    private static final Pattern MATRICULA = Pattern.compile("[A-Za-z0-9\\-]+");

    private Validador() {
    }

    
    public static String nome(String texto, String rotulo) {
        String nome = limpar(texto);

        if (nome.isEmpty()) {
            throw new IllegalArgumentException("Preencha o " + rotulo + ".");
        }
        if (nome.length() < 2) {
            throw new IllegalArgumentException("O " + rotulo + " precisa ter pelo menos 2 letras.");
        }
        if (nome.length() > MAX_NOME) {
            throw new IllegalArgumentException("O " + rotulo + " pode ter no máximo " + MAX_NOME + " caracteres.");
        }
        if (TEM_NUMERO.matcher(nome).find()) {
            throw new IllegalArgumentException("O " + rotulo + " não pode conter números.");
        }
        if (!SO_LETRAS_E_TRAVESSAO.matcher(nome).matches()) {
            throw new IllegalArgumentException("O " + rotulo + " não pode conter caracteres especiais. "
                    + "Use apenas letras, espaços e travessão (-).");
        }
        if (!FORMATO_NOME.matcher(nome).matches()) {
            throw new IllegalArgumentException("O " + rotulo + " não pode começar ou terminar com travessão "
                    + "nem ter travessões ou espaços repetidos.");
        }
        return nome;
    }

    public static String nomeAutor(String texto) {
        return nome(texto, "nome do autor");
    }

    public static String matricula(String texto) {
        String matricula = (texto == null) ? "" : texto.trim();

        if (matricula.isEmpty()) {
            throw new IllegalArgumentException("Preencha a matrícula.");
        }
        if (matricula.length() > MAX_MATRICULA) {
            throw new IllegalArgumentException("A matrícula pode ter no máximo " + MAX_MATRICULA + " caracteres.");
        }
        if (!MATRICULA.matcher(matricula).matches()) {
            throw new IllegalArgumentException("A matrícula só pode ter letras (sem acento), números e hífen, "
                    + "sem espaços.");
        }
        return matricula;
    }

    
    public static String titulo(String texto) {
        String titulo = limpar(texto);

        if (titulo.isEmpty()) {
            throw new IllegalArgumentException("Preencha o título.");
        }
        if (titulo.length() > MAX_TITULO) {
            throw new IllegalArgumentException("O título pode ter no máximo " + MAX_TITULO + " caracteres.");
        }
        return titulo;
    }

    public static int exemplares(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade de exemplares não pode ser negativa.");
        }
        if (quantidade > MAX_EXEMPLARES) {
            throw new IllegalArgumentException("A quantidade de exemplares pode ser no máximo " + MAX_EXEMPLARES + ".");
        }
        return quantidade;
    }

   
    private static String limpar(String texto) {
        if (texto == null) {
            return "";
        }
        String normalizado = Normalizer.normalize(texto, Normalizer.Form.NFC);
        return normalizado.replaceAll("[\\s\\u00A0]+", " ").trim();
    }
}