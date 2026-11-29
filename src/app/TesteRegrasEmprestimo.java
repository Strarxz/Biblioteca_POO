package app;

import dao.ConexaoBanco;
import dao.EmprestimoDAO;
import dao.LivroDAO;
import dao.UsuarioDAO;
import modelo.Aluno;
import modelo.Emprestimo;
import modelo.Livro;
import modelo.Professor;
import modelo.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import excecoes.LimiteEmprestimosException;
import excecoes.LivroIndisponivelException;
import excecoes.OperacaoInvalidaException;

public class TesteRegrasEmprestimo {

    private static final LivroDAO livroDAO = new LivroDAO();
    private static final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private static final EmprestimoDAO emprestimoDAO = new EmprestimoDAO();

    private static final List<Integer> livrosCriados = new ArrayList<>();
    private static final List<Integer> usuariosCriados = new ArrayList<>();

    public static void main(String[] args) {
        try {
            ConexaoBanco.criarTabelas();

            Usuario aluna = criarUsuario(new Aluno(0, "Aluna Teste", "T-001"));
            Usuario professor = criarUsuario(new Professor(0, "Professor Teste", "T-002"));
            Livro livro = criarLivro("Livro Teste", 10);

            System.out.println("=== TESTE 1: PRAZO (RN1.1) ===");
            Emprestimo empAluna = emprestimoDAO.registrarEmprestimo(aluna, livro);
            Emprestimo empProf = emprestimoDAO.registrarEmprestimo(professor, livro);
            conferir("aluno devolve 7 dias depois",
                    empAluna.getDataDevolucaoPrevista().equals(LocalDate.now().plusDays(7)));
            conferir("professor devolve 15 dias depois",
                    empProf.getDataDevolucaoPrevista().equals(LocalDate.now().plusDays(15)));

            System.out.println("\n=== TESTE 2: MULTA COM 3 DIAS DE ATRASO (RN1.2) ===");
            double multaAluna = emprestimoDAO.registrarDevolucao(empAluna, empAluna.getDataDevolucaoPrevista().plusDays(3));
            double multaProf = emprestimoDAO.registrarDevolucao(empProf, empProf.getDataDevolucaoPrevista().plusDays(3));
            conferir("aluno paga R$ 3,00 (pagou " + multaAluna + ")", multaAluna == 3.00);
            conferir("professor paga R$ 1,50 (pagou " + multaProf + ")", multaProf == 1.50);

            System.out.println("\n=== TESTE 3: LIVRO SEM EXEMPLAR (RN1.4) ===");
            Livro esgotado = criarLivro("Livro Esgotado", 0);
            int abertosAntes = emprestimoDAO.listarAbertos().size();
            try {
                emprestimoDAO.registrarEmprestimo(aluna, esgotado);
                conferir("deveria ter dado LivroIndisponivelException", false);
            } catch (LivroIndisponivelException e) {
                System.out.println("Mensagem mostrada: " + e.getMessage());
                conferir("nada mudou no banco",
                        emprestimoDAO.listarAbertos().size() == abertosAntes
                        && livroDAO.buscarPorId(esgotado.getId()).getQuantidadeExemplares() == 0);
            }

            System.out.println("\n=== TESTE 4: QUARTO LIVRO DO ALUNO (RN1.3) ===");
            for (int i = 1; i <= 3; i++) {
                emprestimoDAO.registrarEmprestimo(aluna, livro);
            }
            System.out.println("A aluna está com 3 livros.");
            try {
                emprestimoDAO.registrarEmprestimo(aluna, livro);
                conferir("deveria ter dado LimiteEmprestimosException", false);
            } catch (LimiteEmprestimosException e) {
                System.out.println("Mensagem mostrada: " + e.getMessage());
                conferir("o quarto livro foi recusado", true);
            }

            System.out.println("\n=== TESTE 5 (EXTRA): MULTA PENDENTE (RN1.6) ===");
            Emprestimo empAtrasado = emprestimoDAO.registrarEmprestimo(professor, livro);
            colocarNoPassado(empAtrasado.getId());
            try {
                emprestimoDAO.registrarEmprestimo(professor, livro);
                conferir("deveria ter dado OperacaoInvalidaException", false);
            } catch (OperacaoInvalidaException e) {
                System.out.println("Mensagem mostrada: " + e.getMessage());
                conferir("quem está com livro atrasado não pega outro", true);
            }

            System.out.println("\nPara o teste de persistência (fechar e abrir o programa), use o TesteFinal.");

        } catch (Exception e) {
            System.out.println("Erro inesperado: " + e.getMessage());
            e.printStackTrace();
        } finally {
            limpar();
        }
    }

    private static Usuario criarUsuario(Usuario usuario) throws Exception {
        Usuario salvo = usuarioDAO.salvar(usuario);
        usuariosCriados.add(salvo.getId());
        return salvo;
    }

    private static Livro criarLivro(String titulo, int exemplares) throws Exception {
        Livro salvo = livroDAO.salvar(new Livro(0, titulo, "Autor Teste", "000", exemplares));
        livrosCriados.add(salvo.getId());
        return salvo;
    }

    private static void conferir(String descricao, boolean passou) {
        System.out.println((passou ? "OK: " : "PROBLEMA: ") + descricao);
    }

    // Só para o teste: muda as datas no banco para o empréstimo ficar atrasado.
    private static void colocarNoPassado(int emprestimoId) throws Exception {
        try (Connection c = ConexaoBanco.getConexao();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE emprestimo SET data_emprestimo = ?, data_prevista = ? WHERE id = ?")) {
            ps.setString(1, LocalDate.now().minusDays(20).toString());
            ps.setString(2, LocalDate.now().minusDays(5).toString());
            ps.setInt(3, emprestimoId);
            ps.executeUpdate();
        }
    }

    // Apaga tudo o que o teste criou, para não sujar o banco.
    private static void limpar() {
        try (Connection c = ConexaoBanco.getConexao()) {
            for (int id : usuariosCriados) {
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM emprestimo WHERE usuario_id = ?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM usuario WHERE id = ?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
            }
            for (int id : livrosCriados) {
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM livro WHERE id = ?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
            }
            System.out.println("\nDados de teste apagados.");
        } catch (Exception e) {
            System.out.println("Não foi possível apagar os dados de teste: " + e.getMessage());
        }
    }
}
