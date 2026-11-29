package gui;

import modelo.Emprestimo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

public class ModeloTabelaEmprestimos extends AbstractTableModel {

    private static final String[] COLUNAS = {"Nº", "Usuário", "Tipo", "Livro", "Empréstimo",
            "Devolução prevista", "Dias de atraso", "Multa até hoje"};

    private List<Emprestimo> emprestimos = new ArrayList<>();

    public void setEmprestimos(List<Emprestimo> emprestimos) {
        this.emprestimos = new ArrayList<>(emprestimos);
        fireTableDataChanged();
    }

    public Emprestimo getEmprestimo(int linha) {
        return emprestimos.get(linha);
    }

    public boolean isAtrasado(int linha) {
        return diasDeAtraso(emprestimos.get(linha)) > 0;
    }

    public int contarAtrasados() {
        int total = 0;
        for (int i = 0; i < emprestimos.size(); i++) {
            if (isAtrasado(i)) {
                total++;
            }
        }
        return total;
    }

    @Override
    public int getRowCount() {
        return emprestimos.size();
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
        Emprestimo e = emprestimos.get(linha);
        switch (coluna) {
            case 0: return e.getId();
            case 1: return e.getUsuario().getNome();
            case 2: return e.getUsuario().getClass().getSimpleName();
            case 3: return e.getLivro().getTitulo();
            case 4: return Formatos.data(e.getDataEmprestimo());
            case 5: return Formatos.data(e.getDataDevolucaoPrevista());
            case 6: return diasDeAtraso(e);
            case 7: return Formatos.dinheiro(e.calcularMulta());
            default: return "";
        }
    }

    private long diasDeAtraso(Emprestimo e) {
        if (!e.getStatus().equals(Emprestimo.ABERTO)) {
            return 0;
        }
        long dias = ChronoUnit.DAYS.between(e.getDataDevolucaoPrevista(), LocalDate.now());
        return Math.max(dias, 0);
    }
}
