package gui;

import dao.EmprestimoDAO;
import dao.LivroDAO;
import dao.UsuarioDAO;
import modelo.Emprestimo;
import modelo.Livro;
import modelo.Usuario;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import excecoes.ErroBancoException;
import excecoes.LimiteEmprestimosException;
import excecoes.LivroIndisponivelException;
import excecoes.OperacaoInvalidaException;

public class PainelEmprestimos extends JPanel implements Atualizavel {

    private final EmprestimoDAO emprestimoDAO = new EmprestimoDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final LivroDAO livroDAO = new LivroDAO();

    private final JComboBox<Usuario> comboUsuario = new JComboBox<>();
    private final JComboBox<Livro> comboLivro = new JComboBox<>();

    private final ModeloTabelaEmprestimos modelo = new ModeloTabelaEmprestimos();
    private final JTable tabela = new JTable(modelo);
    private final JTextField campoDataDevolucao = new JTextField(10);

    public PainelEmprestimos() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton botaoEmprestar = new JButton("Emprestar");
        botaoEmprestar.addActionListener(e -> emprestar());

        JPanel novo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        novo.setBorder(BorderFactory.createTitledBorder("Novo empréstimo"));
        novo.add(new JLabel("Usuário:"));
        novo.add(comboUsuario);
        novo.add(new JLabel("Livro:"));
        novo.add(comboLivro);
        novo.add(botaoEmprestar);

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createTitledBorder("Empréstimos em aberto"));

        campoDataDevolucao.setText(Formatos.data(LocalDate.now()));
        JButton botaoDevolver = new JButton("Devolver selecionado");
        botaoDevolver.addActionListener(e -> devolver());

        JPanel devolucao = new JPanel(new FlowLayout(FlowLayout.LEFT));
        devolucao.setBorder(BorderFactory.createTitledBorder("Devolução"));
        devolucao.add(new JLabel("Data da devolução (dd/mm/aaaa):"));
        devolucao.add(campoDataDevolucao);
        devolucao.add(botaoDevolver);

        add(novo, BorderLayout.NORTH);
        add(rolagem, BorderLayout.CENTER);
        add(devolucao, BorderLayout.SOUTH);

        atualizar();
    }

    @Override
    public void atualizar() {
        try {
            comboUsuario.removeAllItems();
            for (Usuario u : usuarioDAO.listar()) {
                comboUsuario.addItem(u);
            }
            comboLivro.removeAllItems();
            for (Livro l : livroDAO.listar()) {
                comboLivro.addItem(l);
            }
            tabela.clearSelection();
            modelo.setEmprestimos(emprestimoDAO.listarAbertos());
        } catch (ErroBancoException e) {
            Mensagens.erro(this, e.getMessage());
        }
    }

    private void emprestar() {
        Usuario usuario = (Usuario) comboUsuario.getSelectedItem();
        Livro livro = (Livro) comboLivro.getSelectedItem();
        if (usuario == null || livro == null) {
            Mensagens.aviso(this, "Cadastre pelo menos um usuário e um livro antes de emprestar.");
            return;
        }
        try {
            Emprestimo emprestimo = emprestimoDAO.registrarEmprestimo(usuario, livro);
            Mensagens.info(this, "Empréstimo nº " + emprestimo.getId() + " registrado.\n"
                    + usuario.getNome() + " deve devolver \"" + livro.getTitulo() + "\" até "
                    + Formatos.data(emprestimo.getDataDevolucaoPrevista())
                    + " (" + usuario.getPrazoDias() + " dias).");
            atualizar();
        } catch (LivroIndisponivelException | LimiteEmprestimosException | OperacaoInvalidaException e) {
            Mensagens.aviso(this, e.getMessage());
        } catch (ErroBancoException e) {
            Mensagens.erro(this, e.getMessage());
        }
    }

    private void devolver() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            Mensagens.aviso(this, "Clique em um empréstimo da tabela para devolver.");
            return;
        }
        Emprestimo emprestimo = modelo.getEmprestimo(tabela.convertRowIndexToModel(linha));
        try {
            LocalDate data = Formatos.lerData(campoDataDevolucao.getText());
            if (data.isBefore(emprestimo.getDataEmprestimo())) {
                Mensagens.aviso(this, "A data da devolução não pode ser anterior à data do empréstimo ("
                        + Formatos.data(emprestimo.getDataEmprestimo()) + ").");
                return;
            }
            double multa = emprestimoDAO.registrarDevolucao(emprestimo, data);
            long diasAtraso = ChronoUnit.DAYS.between(emprestimo.getDataDevolucaoPrevista(), data);
            if (multa > 0) {
                Mensagens.aviso(this, "Devolução registrada com " + diasAtraso + " dia(s) de atraso.\n"
                        + "Multa: " + Formatos.dinheiro(multa) + " ("
                        + Formatos.dinheiro(emprestimo.getUsuario().getTaxaMultaDiaria()) + " por dia).");
            } else {
                Mensagens.info(this, "Devolução registrada no prazo. Sem multa.");
            }
            atualizar();
        } catch (IllegalArgumentException | OperacaoInvalidaException e) {
            Mensagens.aviso(this, e.getMessage());
        } catch (ErroBancoException e) {
            Mensagens.erro(this, e.getMessage());
        }
    }
}
