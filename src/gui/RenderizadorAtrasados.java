package gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

public class RenderizadorAtrasados extends DefaultTableCellRenderer {

    private static final Color FUNDO_ATRASADO = new Color(255, 205, 205);
    private static final Color TEXTO_ATRASADO = new Color(150, 0, 0);

    @Override
    public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionada,
                                                   boolean temFoco, int linha, int coluna) {
        Component celula = super.getTableCellRendererComponent(tabela, valor, selecionada, temFoco, linha, coluna);

        ModeloTabelaEmprestimos modelo = (ModeloTabelaEmprestimos) tabela.getModel();
        boolean atrasado = modelo.isAtrasado(tabela.convertRowIndexToModel(linha));

        if (selecionada) {
            return celula;
        }
        if (atrasado) {
            celula.setBackground(FUNDO_ATRASADO);
            celula.setForeground(TEXTO_ATRASADO);
            celula.setFont(celula.getFont().deriveFont(Font.BOLD));
        } else {
            celula.setBackground(tabela.getBackground());
            celula.setForeground(tabela.getForeground());
        }
        return celula;
    }
}
