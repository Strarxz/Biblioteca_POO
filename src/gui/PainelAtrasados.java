package gui;

import dao.EmprestimoDAO;
import modelo.Emprestimo;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

import excecoes.ErroBancoException;

public class PainelAtrasados extends JPanel implements Atualizavel {

    private final EmprestimoDAO emprestimoDAO = new EmprestimoDAO();
    private final ModeloTabelaEmprestimos modelo = new ModeloTabelaEmprestimos();
    private final JTable tabela = new JTable(modelo);
    private final JLabel resumo = new JLabel();
    private final JCheckBox soAtrasados = new JCheckBox("Mostrar só os atrasados");

    public PainelAtrasados() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        tabela.setDefaultRenderer(Object.class, new RenderizadorAtrasados());
        tabela.setDefaultRenderer(Number.class, new RenderizadorAtrasados());
        tabela.setRowHeight(22);

        JButton botaoAtualizar = new JButton("Atualizar");
        botaoAtualizar.addActionListener(e -> atualizar());
        soAtrasados.addActionListener(e -> atualizar());

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(resumo);
        topo.add(soAtrasados);
        topo.add(botaoAtualizar);

        JLabel legenda = new JLabel("Linhas em vermelho: empréstimos atrasados. A multa vai aumentando a cada dia.");

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(legenda, BorderLayout.SOUTH);

        atualizar();
    }

    @Override
    public void atualizar() {
        try {
            List<Emprestimo> abertos = emprestimoDAO.listarAbertos();
            modelo.setEmprestimos(abertos);
            int atrasados = modelo.contarAtrasados();

            if (soAtrasados.isSelected()) {
                List<Emprestimo> filtrados = new ArrayList<>();
                for (int i = 0; i < abertos.size(); i++) {
                    if (modelo.isAtrasado(i)) {
                        filtrados.add(abertos.get(i));
                    }
                }
                modelo.setEmprestimos(filtrados);
            }

            resumo.setText("Em aberto: " + abertos.size() + "   |   Atrasados: " + atrasados + "   ");
        } catch (ErroBancoException e) {
            Mensagens.erro(this, e.getMessage());
        }
    }
}
