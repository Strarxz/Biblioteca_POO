package gui;
import arquivo.RelatorioCSV;
import dao.EmprestimoDAO;
import modelo.Emprestimo;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import excecoes.ErroBancoException;
public class PainelRelatorio extends JPanel implements Atualizavel {
	private final EmprestimoDAO emprestimoDAO = new EmprestimoDAO();
	private final RelatorioCSV relatorio = new RelatorioCSV();
	private final ModeloTabelaEmprestimos modelo = new ModeloTabelaEmprestimos();
	private final JTextField campoInicio = new JTextField(10);
	private final JTextField campoFim = new JTextField(10);
	public PainelRelatorio() {
		setLayout(new BorderLayout(10, 10));
		setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        LocalDate hoje = LocalDate.now();
        campoInicio.setText(Formatos.data(hoje.withDayOfMonth(1)));
        campoFim.setText(Formatos.data(hoje));
        JButton botaoVer = new JButton("Ver empréstimos do período");
        JButton botaoGerar = new JButton("Gerar CSV");
        botaoVer.addActionListener(e -> verPeriodo());
    	botaoGerar.addActionListener(e -> gerarCSV());
    	JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT));
    	filtros.setBorder(BorderFactory.createTitledBorder("Período (dd/mm/aaaa)"));
        filtros.add(new JLabel("De:"));
        filtros.add(campoInicio);
        filtros.add(new JLabel("Até:"));
        filtros.add(campoFim);
        filtros.add(botaoVer);
        filtros.add(botaoGerar);
        add(filtros, BorderLayout.NORTH);
        add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);
        add(new JLabel("O arquivo usa ponto e vírgula (;) e abre direto no Excel."), BorderLayout.SOUTH);
    	}
    	@Override
    	public void atualizar() {
        	modelo.setEmprestimos(List.of());
    	}
    	private void verPeriodo() {
        	    try {
            		modelo.setEmprestimos(buscarPeriodo());
        	    } catch (IllegalArgumentException e) {
            		Mensagens.aviso(this, e.getMessage());
        	    } catch (ErroBancoException e) {
            		Mensagens.erro(this, e.getMessage());
        	    }
    	    }
    	    private void gerarCSV() {
        	    try {
            		List<Emprestimo> emprestimos = buscarPeriodo();
            		modelo.setEmprestimos(emprestimos);
            		if (emprestimos.isEmpty()) {
                		Mensagens.aviso(this, "Não há empréstimos nesse período.");
                		return;
            		}
            		JFileChooser escolha = new JFileChooser();
            		escolha.setSelectedFile(new File("relatorio_emprestimos.csv"));
            		if (escolha.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
                		return;
            		}
            		File arquivo = escolha.getSelectedFile();
            		if (!arquivo.getName().toLowerCase().endsWith(".csv")) {
                		arquivo = new File(arquivo.getParentFile(), arquivo.getName() + ".csv");
            		}
            		relatorio.gerar(emprestimos, arquivo.toPath());
            		Mensagens.info(this, "Relatório gerado com " + emprestimos.size() + " empréstimo(s):\n" + arquivo.getAbsolutePath());
        		    } catch (IllegalArgumentException e) {
            			Mensagens.aviso(this, e.getMessage());
        		    } catch (ErroBancoException e) {
			            Mensagens.erro(this, e.getMessage());
        		    } catch (IOException e) {
            			Mensagens.erro(this, "Não foi possível gravar o arquivo: " + e.getMessage());
        		    }
    		}
    		    private List<Emprestimo> buscarPeriodo() throws ErroBancoException {
        		    LocalDate inicio = Formatos.lerData(campoInicio.getText());
        		    LocalDate fim = Formatos.lerData(campoFim.getText());
        		    if (fim.isBefore(inicio)) {
            			throw new IllegalArgumentException("A data final não pode ser antes da data inicial.");
        		    }
        	    return emprestimoDAO.listarPorPeriodo(inicio, fim);
    		    }
}

