package gui;
import modelo.Usuario;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
public class ModeloTabelaUsuarios extends AbstractTableModel {
	private static final String[] COLUNAS = {"ID", "Nome", "Matrícula", "Tipo", "Prazo", "Limite", "Multa/dia"};
	private List<Usuario> usuarios = new ArrayList<>();
	public void setUsuarios(List<Usuario> usuarios) {
		this.usuarios = new ArrayList<>(usuarios);
		fireTableDataChanged();
	}
	public Usuario getUsuario(int linha) {
		return usuarios.get(linha);
	}
	@Override
	public int getRowCount() {
		return usuarios.size();
	}
	@Override
	public int getColumnCount() {
		return COLUNAS.length;
	}
	@Override
	public String getColumnName(int coluna) {
		return COLUNAS[coluna];
	}
	@Override
	public Object getValueAt(int linha, int coluna) {
		Usuario usuario = usuarios.get(linha);
		switch (coluna) {
			case 0: return usuario.getId();
			case 1: return usuario.getNome();
			case 2: return usuario.getMatricula();
			case 3: return usuario.getClass().getSimpleName();
			case 4: return usuario.getPrazoDias() + " dias";
			case 5: return usuario.getLimiteEmprestimos() + " livros";
			case 6: return Formatos.dinheiro(usuario.getTaxaMultaDiaria());
			default: return "";
			}
		}
}
