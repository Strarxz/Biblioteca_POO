package app;

import dao.ConexaoBanco;
import dao.LivroDAO;
import dao.UsuarioDAO;
import excecoes.RegistroDuplicadoException;
import modelo.Aluno;
import modelo.Livro;
import modelo.Professor;
import modelo.Usuario;
import modelo.Validador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;


public class TesteValidacoes {

    private static final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private static final LivroDAO livroDAO = new LivroDAO();
    private static final List<Integer> usuariosCriados = new ArrayList<>();

    public static void main(String[] args) {
        System.out.println("=== TESTE 1: NOMES (aluno, professor e autor) ===");
        nomeValido("Machado de Assis");
        nomeValido("Aluísio Azevedo");
        nomeValido("Jean-Paul Sartre");
        nomeValido("Jean\u2013Paul Sartre");
        nomeValido("Jean\u2014Paul Sartre");
        nomeValido("  Ana   Maria  ");
        nomeInvalido("Autor 2", "números");
        nomeInvalido("R2D2", "números");
        nomeInvalido("1984", "números");
        nomeInvalido("Ana@Silva", "especiais");
        nomeInvalido("Ana_Silva", "especiais");
        nomeInvalido("João!", "especiais");
        nomeInvalido("Ana (Maria)", "especiais");
        nomeInvalido("-Ana", "travessão");
        nomeInvalido("Ana-", "travessão");
        nomeInvalido("Ana--Maria", "travessão");
        nomeInvalido("", "Preencha");
        nomeInvalido("   ", "Preencha");
        nomeInvalido(null, "Preencha");
        nomeInvalido("A", "2 letras");
        nomeInvalido("A".repeat(Validador.MAX_NOME + 1), "máximo");

        System.out.println("\n=== TESTE 2: MATRÍCULA (formato) ===");
        matriculaValida("2024001");
        matriculaValida("P001");
        matriculaValida("T-001");
        matriculaInvalida("", "Preencha");
        matriculaInvalida("2024 001", "espaços");
        matriculaInvalida("ab#1", "letras");
        matriculaInvalida("A".repeat(Validador.MAX_MATRICULA + 1), "máximo");

        System.out.println("\n=== TESTE 3: LIVRO (título, autor e quantidade) ===");
        erroEsperado("título vazio", () -> Validador.titulo("  "));
        conferir("título com número é aceito (ex.: 1984)", "1984".equals(Validador.titulo("1984")));
        erroEsperado("quantidade negativa", () -> Validador.exemplares(-1));
        erroEsperado("quantidade acima do máximo", () -> Validador.exemplares(Validador.MAX_EXEMPLARES + 1));
        conferir("quantidade 0 é aceita", Validador.exemplares(0) == 0);

        try {
            ConexaoBanco.criarTabelas();

            System.out.println("\n=== TESTE 4: MATRÍCULA REPETIDA NO BANCO ===");
            Usuario aluno = criar(new Aluno(0, "Aluno Validacao", "TV-001"));
            Usuario outro = criar(new Aluno(0, "Outro Aluno", "TV-002"));
            conferir("primeiro cadastro foi gravado", aluno.getId() > 0);

            duplicado("aluno com a mesma matrícula", () -> usuarioDAO.salvar(new Aluno(0, "Clone Aluno", "TV-001")));
            duplicado("professor com a matrícula de um aluno", () -> usuarioDAO.salvar(new Professor(0, "Clone Professor", "TV-001")));
            duplicado("mesma matrícula trocando maiúscula/minúscula", () -> usuarioDAO.salvar(new Aluno(0, "Clone Minusculo", "tv-001")));
            duplicado("editar para a matrícula de outra pessoa",
                    () -> usuarioDAO.editar(new Aluno(outro.getId(), outro.getNome(), "TV-001")));

            usuarioDAO.editar(new Aluno(aluno.getId(), "Aluno Renomeado", "TV-001"));
            conferir("editar mantendo a própria matrícula é permitido",
                    usuarioDAO.buscarPorId(aluno.getId()).getNome().equals("Aluno Renomeado"));

           
            try (Connection c = ConexaoBanco.getConexao();
                 PreparedStatement ps = c.prepareStatement("INSERT INTO usuario (nome, matricula, tipo) VALUES (?, ?, ?)")) {
                ps.setString(1, "Burlando o DAO");
                ps.setString(2, "tv-001");
                ps.setString(3, "ALUNO");
                ps.executeUpdate();
                conferir("o banco deveria barrar matrícula repetida mesmo sem o DAO", false);
            } catch (java.sql.SQLException e) {
                conferir("índice único do banco barra matrícula repetida (" + e.getMessage().contains("UNIQUE") + ")",
                        e.getMessage().contains("UNIQUE"));
            }

            erroEsperado("DAO recusa nome com número", () -> usuarioDAO.salvar(new Aluno(0, "Fulano 3", "TV-003")));

            System.out.println("\n=== TESTE 5: DAO DE LIVRO RECUSA DADOS INVÁLIDOS ===");
            erroEsperado("autor com número", () -> livroDAO.salvar(new Livro(0, "Livro X", "Autor 2", "", 1)));
            erroEsperado("autor com caractere especial", () -> livroDAO.salvar(new Livro(0, "Livro X", "Autor@Teste", "", 1)));
            Livro livro = livroDAO.salvar(new Livro(0, "Livro Validacao", "Jean-Paul Sartre", "", 1));
            conferir("autor com travessão é gravado", "Jean-Paul Sartre".equals(livroDAO.buscarPorId(livro.getId()).getAutor()));
            livroDAO.remover(livro.getId());

        } catch (Exception e) {
            System.out.println("PROBLEMA: erro inesperado: " + e);
            e.printStackTrace();
        } finally {
            limpar();
        }
    }

    private static void nomeValido(String texto) {
        try {
            String limpo = Validador.nome(texto, "nome");
            conferir("aceita \"" + texto + "\" -> \"" + limpo + "\"", true);
        } catch (IllegalArgumentException e) {
            conferir("aceita \"" + texto + "\" (recusou: " + e.getMessage() + ")", false);
        }
    }

    private static void nomeInvalido(String texto, String trechoDaMensagem) {
        try {
            Validador.nomeAutor(texto);
            conferir("recusa \"" + texto + "\" (mas aceitou)", false);
        } catch (IllegalArgumentException e) {
            conferir("recusa \"" + resumo(texto) + "\": " + e.getMessage(), e.getMessage().contains(trechoDaMensagem));
        }
    }

    private static void matriculaValida(String texto) {
        try {
            Validador.matricula(texto);
            conferir("aceita matrícula \"" + texto + "\"", true);
        } catch (IllegalArgumentException e) {
            conferir("aceita matrícula \"" + texto + "\" (recusou: " + e.getMessage() + ")", false);
        }
    }

    private static void matriculaInvalida(String texto, String trechoDaMensagem) {
        try {
            Validador.matricula(texto);
            conferir("recusa matrícula \"" + resumo(texto) + "\" (mas aceitou)", false);
        } catch (IllegalArgumentException e) {
            conferir("recusa matrícula \"" + resumo(texto) + "\": " + e.getMessage(), e.getMessage().contains(trechoDaMensagem));
        }
    }

    private static void erroEsperado(String descricao, Acao acao) {
        try {
            acao.executar();
            conferir(descricao + " deveria ser recusado", false);
        } catch (IllegalArgumentException e) {
            conferir(descricao + " -> " + e.getMessage(), true);
        } catch (Exception e) {
            conferir(descricao + " (erro de outro tipo: " + e + ")", false);
        }
    }

    private static void duplicado(String descricao, Acao acao) {
        try {
            acao.executar();
            conferir(descricao + " deveria ser recusado", false);
        } catch (RegistroDuplicadoException e) {
            conferir(descricao + " -> " + e.getMessage(), true);
        } catch (Exception e) {
            conferir(descricao + " (erro de outro tipo: " + e + ")", false);
        }
    }

    private static Usuario criar(Usuario usuario) throws Exception {
        Usuario salvo = usuarioDAO.salvar(usuario);
        usuariosCriados.add(salvo.getId());
        return salvo;
    }

    private static String resumo(String texto) {
        return (texto != null && texto.length() > 20) ? texto.substring(0, 20) + "..." : String.valueOf(texto);
    }

    private static void conferir(String descricao, boolean passou) {
        System.out.println((passou ? "OK: " : "PROBLEMA: ") + descricao);
    }

    private static void limpar() {
        try (Connection c = ConexaoBanco.getConexao()) {
            for (int id : usuariosCriados) {
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM usuario WHERE id = ?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
            }
            System.out.println("\nDados de teste apagados.");
        } catch (Exception e) {
            System.out.println("Não foi possível apagar os dados de teste: " + e.getMessage());
        }
    }

    
    private interface Acao {
        void executar() throws Exception;
    }
}
