package app;
import dao.ConexaoBanco;
import gui.PainelLivros;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import excecoes.ErroBancoException;
public class TesteTelaLivros {
	public static void main(String[] args) throws ErroBancoException {
		ConexaoBanco.criarTabelas();
		SwingUtilities.invokeLater(() -> {
		JFrame janela = new JFrame("Teste - Livros");
		janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		janela.add(new PainelLivros());
		janela.setSize(950, 600);
		janela.setLocationRelativeTo(null);
		janela.setVisible(true);
		});
	}
}
