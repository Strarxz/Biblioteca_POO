package gui;
import dao.LivroDAO;
import modelo.Livro;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import excecoes.ErroBancoException;
import excecoes.OperacaoInvalidaException;
import excecoes.RegistroNaoEncontradoException;
public class PainelLivros extends JPanel implements Atualizavel {
    private final LivroDAO livroDAO = new LivroDAO();
    private final ModeloTabelaLivros modelo = new ModeloTabelaLivros();
    private final JTable tabela = new JTable(modelo);
    private final JTextField campoTitulo = new JTextField(25);
    private final JTextField campoAutor = new JTextField(25);
    private final JTextField campoIsbn = new JTextField(25);
    private final JTextField campoQuantidade = new JTextField(5);
    private final JTextField buscaTitulo = new JTextField(15);
    private final JTextField buscaAutor = new JTextField(15);
    private Livro selecionado;
    public PainelLivros() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel formulario = new JPanel(new GridLayout(4, 2, 5, 5));
        formulario.setBorder(BorderFactory.createTitledBorder("Dados do livro"));
        formulario.add(new JLabel("Título:"));
        formulario.add(campoTitulo);
        formulario.add(new JLabel("Autor:"));
        formulario.add(campoAutor);
        formulario.add(new JLabel("ISBN:"));
        formulario.add(campoIsbn);
        formulario.add(new JLabel("Quantidade de exemplares:"));
        formulario.add(campoQuantidade);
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
        JButton botaoBuscar = new JButton("Buscar");
        JButton botaoTodos = new JButton("Mostrar todos");
        botaoBuscar.addActionListener(e -> buscar());
                botaoTodos.addActionListener(e -> atualizar());
        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        busca.setBorder(BorderFactory.createTitledBorder("Buscar livros"));
        busca.add(new JLabel("Título:"));
        busca.add(buscaTitulo);
        busca.add(new JLabel("Autor:"));
        busca.add(buscaAutor);
        busca.add(botaoBuscar);
        busca.add(botaoTodos);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                preencherFormulario();
            }
        });
        JPanel centro = new JPanel(new BorderLayout(5, 5));
        centro.add(busca, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(topo, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        atualizar();
    }
    @Override
    public void atualizar() {
        try {
            mostrar(livroDAO.listar());
        } catch (ErroBancoException e) {
            Mensagens.erro(this, e.getMessage());
        }
    }
    private void cadastrar() {
        try {
            Livro novo = livroDAO.salvar(lerFormulario(0));
            Mensagens.info(this, "Livro cadastrado com o id " + novo.getId() + ".");
            limparFormulario();
            atualizar();
        } catch (IllegalArgumentException e) {
            Mensagens.aviso(this, e.getMessage());
        } catch (ErroBancoException e) {
            Mensagens.erro(this, e.getMessage());
        }
    }
        private void editar() {
        if (selecionado == null) {
            Mensagens.aviso(this, "Clique em um livro da tabela para editar.");
            return;
        }
        try {
            livroDAO.editar(lerFormulario(selecionado.getId()));
            Mensagens.info(this, "Livro atualizado.");
            limparFormulario();
            atualizar();
        } catch (IllegalArgumentException e) {
            Mensagens.aviso(this, e.getMessage());
        } catch (ErroBancoException | RegistroNaoEncontradoException e) {
            Mensagens.erro(this, e.getMessage());
        }
    }
       private void remover() {
        if (selecionado == null) {
            Mensagens.aviso(this, "Clique em um livro da tabela para remover.");
          return;
        }
        if (!Mensagens.confirmar(this, "Remover o livro \"" + selecionado.getTitulo() + "\"?")) {
            return;
        }
        try {
            livroDAO.remover(selecionado.getId());
            Mensagens.info(this, "Livro removido.");
            limparFormulario();
            atualizar();
        } catch (OperacaoInvalidaException e) {
            Mensagens.aviso(this, e.getMessage());
        } catch (ErroBancoException | RegistroNaoEncontradoException e) {
            Mensagens.erro(this, e.getMessage());
        }
    }
       private void buscar() {
        String titulo = buscaTitulo.getText().trim();
        String autor = buscaAutor.getText().trim();
        try {
            List<Livro> resultado;
            if (autor.isEmpty()) {
                resultado = livroDAO.buscar(titulo);
            } else {
                resultado = livroDAO.buscar(titulo, autor);
            }
            mostrar(resultado);
            if (resultado.isEmpty()) {
                Mensagens.aviso(this, "Nenhum livro encontrado.");
            }
        } catch (ErroBancoException e) {
            Mensagens.erro(this, e.getMessage());
        }
    }
    private void mostrar(List<Livro> livros) {
        tabela.clearSelection();
        modelo.setLivros(livros);
           }
    private Livro lerFormulario(int id) {
        String titulo = campoTitulo.getText().trim();
        String autor = campoAutor.getText().trim();
        String isbn = campoIsbn.getText().trim();
        if (titulo.isEmpty() || autor.isEmpty()) {
            throw new IllegalArgumentException("Preencha o título e o autor.");
        }
        int quantidade = Formatos.lerInteiro(campoQuantidade.getText(), "Quantidade de exemplares");
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade de exemplares não pode ser negativa.");
        }
        return new Livro(id, titulo, autor, isbn, quantidade);
    }
    private void preencherFormulario() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            selecionado = null;
            return;
        }
        selecionado = modelo.getLivro(tabela.convertRowIndexToModel(linha));
        campoTitulo.setText(selecionado.getTitulo());
        campoAutor.setText(selecionado.getAutor());
        campoIsbn.setText(selecionado.getIsbn());
        campoQuantidade.setText(String.valueOf(selecionado.getQuantidadeExemplares()));
    }
    private void limparFormulario() {
        tabela.clearSelection();
        selecionado = null;
        campoTitulo.setText("");
        campoAutor.setText("");
        campoIsbn.setText("");
        campoQuantidade.setText("");
    }
}