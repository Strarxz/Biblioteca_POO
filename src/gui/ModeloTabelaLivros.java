package gui;
import modelo.Livro;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
public class ModeloTabelaLivros extends AbstractTableModel {
    private static final String[] COLUNAS = {"ID", "Título", "Autor", "ISBN", "Disponíveis"};
    private List<Livro> livros = new ArrayList<>();
    public void setLivros(List<Livro> livros) {
		this.livros = new ArrayList<>(livros);
		fireTableDataChanged();
   	}
    public Livro getLivro(int linha) {
        return livros.get(linha);
    }
    @Override
    public int getRowCount() {
        return livros.size();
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
        Livro livro = livros.get(linha);
        switch (coluna) {
            case 0: return livro.getId();
            case 1: return livro.getTitulo();
            case 2: return livro.getAutor();
            case 3: return livro.getIsbn();
            case 4: return livro.getQuantidadeExemplares();
            default: return "";
        }
    }
}