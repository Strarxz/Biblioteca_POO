package gui;
import dao.UsuarioDAO;
import modelo.Aluno;
import modelo.Professor;
import modelo.Usuario;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import excecoes.ErroBancoException;
import excecoes.OperacaoInvalidaException;
import excecoes.RegistroDuplicadoException;
import excecoes.RegistroNaoEncontradoException;
import modelo.Validador;

public class PainelUsuarios extends JPanel implements Atualizavel {
	private static final String ALUNO = "Aluno";
	private static final String PROFESSOR = "Professor";
	private final UsuarioDAO usuarioDAO = new UsuarioDAO();
	private final ModeloTabelaUsuarios modelo = new ModeloTabelaUsuarios();
	private final JTable tabela = new JTable(modelo);
	private final JTextField campoNome = new JTextField(25);
	private final JTextField campoMatricula = new JTextField(15);
   	private final JComboBox<String> comboTipo = new JComboBox<>(new String[] {ALUNO, PROFESSOR});
    	private Usuario selecionado;
    	public PainelUsuarios() {
        	setLayout(new BorderLayout(10, 10));
        	setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        	JPanel formulario = new JPanel(new GridLayout(3, 2, 5, 5));
        	formulario.setBorder(BorderFactory.createTitledBorder("Dados do usuário"));
        	formulario.add(new JLabel("Nome:"));
        	formulario.add(campoNome);
        	formulario.add(new JLabel("Matrícula:"));
        	formulario.add(campoMatricula);
        	formulario.add(new JLabel("Tipo:"));
        	formulario.add(comboTipo);
        	JButton botaoCadastrar = new JButton("Cadastrar");
        	JButton botaoEditar = new JButton("Salvar alterações");
        	JButton botaoRemover = new JButton("Remover");
        	JButton botaoLimpar = new JButton("Limpar");
        	botaoCadastrar.addActionListener(e -> cadastrar());
        	botaoEditar.addActionListener(e -> editar());
        	botaoRemover.addActionListener(e -> remover());
        	botaoLimpar.addActionListener(e -> limparFormulario());
        	JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        	botoes.add(botaoCadastrar);
        	botoes.add(botaoEditar);
        	botoes.add(botaoRemover);
        	botoes.add(botaoLimpar);
        	JPanel topo = new JPanel(new BorderLayout());
        	topo.add(formulario, BorderLayout.CENTER);
        	topo.add(botoes, BorderLayout.SOUTH);
        	tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        	tabela.getSelectionModel().addListSelectionListener(e -> {
            		if (!e.getValueIsAdjusting()) {
                		preencherFormulario();
            		}
        	});
        	add(topo, BorderLayout.NORTH);
        	add(new JScrollPane(tabela), BorderLayout.CENTER);
        	atualizar();
    	}
    	@Override
    	public void atualizar() {
        	try {
            	tabela.clearSelection();
            	modelo.setUsuarios(usuarioDAO.listar());
        	} catch (ErroBancoException e) {
            		Mensagens.erro(this, e.getMessage());
        	}
    	}
    	private void cadastrar() {
        	try {
            		Usuario novo = usuarioDAO.salvar(lerFormulario(0));
            		Mensagens.info(this, novo.getClass().getSimpleName() + " cadastrado(a) com o id " + 
			novo.getId() + ".");
            		limparFormulario();
	            	atualizar();
        	} catch (IllegalArgumentException e) {
            	Mensagens.aviso(this, e.getMessage());
        	} catch (RegistroDuplicadoException e) {
            	Mensagens.aviso(this, e.getMessage());
        	} catch (ErroBancoException e) {
            	Mensagens.erro(this, e.getMessage());
        	}
    	}
    	private void editar() {
            if (selecionado == null) {
                Mensagens.aviso(this, "Clique em um usuário da tabela para editar.");
                return;
            }
            try {
                
                Usuario alterado = (selecionado instanceof Professor)
                        ? new Professor(selecionado.getId(), lerNome(), lerMatricula())
                        : new Aluno(selecionado.getId(), lerNome(), lerMatricula());
                usuarioDAO.editar(alterado);
                Mensagens.info(this, "Usuário atualizado.");
                limparFormulario();
                atualizar();
            } catch (IllegalArgumentException e) {
                Mensagens.aviso(this, e.getMessage());
            } catch (RegistroDuplicadoException e) {
                Mensagens.aviso(this, e.getMessage());
            } catch (ErroBancoException | RegistroNaoEncontradoException e) {
                Mensagens.erro(this, e.getMessage());
            }
        }
    	private void remover() {
            if (selecionado == null) {
                Mensagens.aviso(this, "Clique em um usuário da tabela para remover.");
                return;
            }
            if (!Mensagens.confirmar(this, "Remover " + selecionado.getNome() + "?")) {
                return;
            }
            try {
                usuarioDAO.remover(selecionado.getId());
                Mensagens.info(this, "Usuário removido.");
                limparFormulario();
                atualizar();
            } catch (OperacaoInvalidaException e) {
                Mensagens.aviso(this, e.getMessage());
            } catch (ErroBancoException | RegistroNaoEncontradoException e) {
                Mensagens.erro(this, e.getMessage());
            }
        }
   	    private Usuario lerFormulario(int id) {
        	String nome = lerNome();
        	String matricula = lerMatricula();
        	if (PROFESSOR.equals(comboTipo.getSelectedItem())) {
            		return new Professor(id, nome, matricula);
        	}
        	return new Aluno(id, nome, matricula);
    	}
    	private String lerNome() {
        	return Validador.nome(campoNome.getText(), "nome");
    	}
    	private String lerMatricula() {
        	return Validador.matricula(campoMatricula.getText());
    	}
    	private void preencherFormulario() {
        	int linha = tabela.getSelectedRow();
        	if (linha < 0) {
            		selecionado = null;
            		comboTipo.setEnabled(true);
            		return;
        	}
        	selecionado = modelo.getUsuario(tabela.convertRowIndexToModel(linha));
        	campoNome.setText(selecionado.getNome());
        	campoMatricula.setText(selecionado.getMatricula());
        	comboTipo.setSelectedItem(selecionado.getClass().getSimpleName());
        	comboTipo.setEnabled(false);
    	}
    	private void limparFormulario() {
        	tabela.clearSelection();
        	selecionado = null;
        	campoNome.setText("");
        	campoMatricula.setText("");
        	comboTipo.setSelectedIndex(0);
        	comboTipo.setEnabled(true);
    	}
}
