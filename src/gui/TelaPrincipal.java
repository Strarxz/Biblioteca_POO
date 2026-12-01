package gui;

import dao.ConexaoBanco;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import excecoes.ErroBancoException;

public class TelaPrincipal extends JFrame {

    private final JTabbedPane abas = new JTabbedPane();
    private final List<Atualizavel> paineis = new ArrayList<>();

    public TelaPrincipal() {
        super("Library System — Sistema de Biblioteca");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        adicionarAba("Livros", new PainelLivros());
        adicionarAba("Usuários", new PainelUsuarios());
        adicionarAba("Empréstimos e devoluções", new PainelEmprestimos());
        adicionarAba("Em aberto / Atrasados", new PainelAtrasados());
        adicionarAba("Relatório CSV", new PainelRelatorio());

        abas.addChangeListener(e -> paineis.get(abas.getSelectedIndex()).atualizar());

        add(abas);
        setSize(1000, 650);
        setLocationRelativeTo(null);
    }

    private <T extends JPanel & Atualizavel> void adicionarAba(String titulo, T painel) {
        abas.addTab(titulo, painel);
        paineis.add(painel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
            }

            try {
                ConexaoBanco.criarTabelas();
            } catch (ErroBancoException e) {
                Mensagens.erro(null, e.getMessage() + "\nO programa será fechado.");
                return;
            }

            new TelaPrincipal().setVisible(true);
        });
    }
}
