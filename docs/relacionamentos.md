# Relacionamentos entre as Classes — Sistema de Biblioteca

## 1. Herança entre Usuario, Aluno e Professor

A classe `Usuario` é uma classe abstrata que representa os usuários do sistema de biblioteca. Ela possui os atributos comuns a todos os usuários: identificador, nome e matrícula.

As classes `Aluno` e `Professor` herdam de `Usuario`, compartilhando seus atributos e especializando os comportamentos relacionados aos empréstimos.

Essa herança permite que cada tipo de usuário tenha regras específicas, como prazo de devolução, limite de empréstimos e cálculo de multas.

## 2. Agregação entre Usuario e Emprestimo

A classe `Emprestimo` estabelece uma relação de **agregação** com a classe `Usuario`, pois todo empréstimo precisa estar vinculado a um usuário responsável pela retirada do livro.

Trata-se de uma agregação porque os objetos possuem ciclos de vida independentes: um usuário pode possuir vários registros de empréstimos ao longo do tempo, mas caso o registro de empréstimo seja encerrado ou apagado, o cadastro do aluno ou professor permanece intacto no sistema.

## 3. Agregação entre Livro e Emprestimo

A classe `Emprestimo` também estabelece uma relação de **agregação** com a classe `Livro`, pois é necessário identificar qual exemplar foi retirado do acervo.

Um livro pode estar relacionado a vários registros de empréstimos ao longo da sua vida útil, enquanto cada registro de empréstimo corresponde a um único livro. O livro possui existência autônoma e continua cadastrado e disponível na biblioteca mesmo após a devolução.

## 4. Considerações gerais

Os relacionamentos estabelecidos permitem organizar as informações do sistema, identificar os usuários responsáveis pelos empréstimos e acompanhar os livros emprestados, suas datas de devolução e possíveis multas, garantindo a integridade e a independência dos dados.

## Entrega 4: as telas e o relatório

- **`TelaPrincipal` compõe os painéis** (losango cheio): é ela que cria as cinco abas (`PainelLivros`, `PainelUsuarios`, `PainelEmprestimos`, `PainelAtrasados` e `PainelRelatorio`), e elas não existem fora da janela.
- **Os painéis implementam a interface `Atualizavel`**. A `TelaPrincipal` guarda os painéis numa lista de `Atualizavel` e, quando o usuário troca de aba, chama `atualizar()` sem saber qual painel é. Isso é polimorfismo por interface.
- **Cada painel usa um DAO** (associação): `PainelLivros` usa o `LivroDAO`, `PainelUsuarios` usa o `UsuarioDAO`, e os painéis de empréstimos, atrasados e relatório usam o `EmprestimoDAO`. O `PainelEmprestimos` também usa o `UsuarioDAO` e o `LivroDAO`, para preencher as listas de usuários e livros. As telas não têm SQL: quem fala com o banco é sempre o DAO.
- **Cada painel tem o seu modelo de tabela** (associação, seta cheia): o painel guarda o modelo num atributo (`PainelLivros` → `ModeloTabelaLivros`, `PainelUsuarios` → `ModeloTabelaUsuarios`, e os painéis de empréstimos, atrasados e relatório → `ModeloTabelaEmprestimos`). Já o `RenderizadorAtrasados` é dependência (seta tracejada): o `PainelAtrasados` só cria e entrega à tabela, e o renderizador só usa o modelo dentro de um método.
- **`PainelRelatorio` usa o `RelatorioCSV`** (pacote `arquivo`), que recebe a lista de empréstimos e grava o arquivo. O relatório não conhece a tela nem o banco.
- **As exceções sobem até a tela.** O modelo e os DAOs lançam as exceções do pacote `excecoes`; a tela captura cada uma e mostra a mensagem numa caixa de diálogo (`Mensagens`), sem fechar o programa.
