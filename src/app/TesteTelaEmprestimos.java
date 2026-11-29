package app;

import dao.ConexaoBanco;
import gui.PainelEmprestimos;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import excecoes.ErroBancoException;

public class TesteTelaEmprestimos {

    public static void main(String[] args) throws ErroBancoException {
        ConexaoBanco.criarTabelas();

        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("Teste - Empréstimos");
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            janela.add(new PainelEmprestimos());
            janela.setSize(950, 600);
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
        });
    }
}
