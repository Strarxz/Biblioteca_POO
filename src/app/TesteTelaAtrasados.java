package app;

import dao.ConexaoBanco;
import gui.PainelAtrasados;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import excecoes.ErroBancoException;

public class TesteTelaAtrasados {

    public static void main(String[] args) throws ErroBancoException {
        ConexaoBanco.criarTabelas();

        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("Teste - Em aberto e atrasados");
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            janela.add(new PainelAtrasados());
            janela.setSize(950, 600);
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
        });
    }
}
