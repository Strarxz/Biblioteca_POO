package app;
import dao.ConexaoBanco;
import gui.PainelRelatorio;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import excecoes.ErroBancoException;
public class TesteTelaRelatorio {
    public static void main(String[] args) throws ErroBancoException {
        ConexaoBanco.criarTabelas();
        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("Teste - Relatório CSV");
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            janela.add(new PainelRelatorio());
            janela.setSize(950, 600);
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
        });
    }
}
