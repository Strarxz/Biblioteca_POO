# Manual de uso – Library System

Para abrir o sistema, rode a classe `gui.TelaPrincipal`. Na primeira vez, o banco `biblioteca.db` é criado sozinho.
A janela tem cinco abas. Quando algo dá errado, aparece uma caixa de mensagem e o programa continua aberto.

## Aba Livros (RF1.1 e RF1.5)

![Tela de livros](tela_livros.png)

- **Cadastrar:** preencha Título, Autor, ISBN e Quantidade de exemplares e clique em **Cadastrar**. O autor não pode ter números nem caracteres especiais (só letras, espaços e travessão); o título aceita números e símbolos (até 150 caracteres); a quantidade vai de 0 a 9999.
- **Editar:** clique no livro na tabela (os dados sobem para o formulário), mude o que quiser e clique em **Salvar alterações**.
- **Remover:** clique no livro e em **Remover**. Livro emprestado ou com histórico de empréstimos não pode ser removido (RN1.5).
- **Buscar:** digite parte do título e, se quiser, parte do autor, e clique em **Buscar**. **Mostrar todos** volta a lista completa.

## Aba Usuários (RF1.2)

![Tela de usuários](tela_usuarios.png)

- **Cadastrar:** preencha Nome e Matrícula, escolha **Aluno** ou **Professor** e clique em **Cadastrar**.
- A tabela mostra o prazo, o limite e a multa de cada tipo: aluno 7 dias, 3 livros e R$ 1,00 por dia; professor 15 dias, 5 livros e R$ 0,50 por dia.
- **Editar** e **Remover** funcionam como na aba Livros. O tipo não pode ser trocado depois do cadastro.
- **Matrícula única:** não é possível cadastrar dois usuários (aluno ou professor) com a mesma matrícula, nem trocar a matrícula de alguém para a de outra pessoa. A matrícula aceita letras sem acento, números e hífen, sem espaços (até 20 caracteres).
- **Nomes:** o nome do aluno, do professor e do autor aceita apenas letras (com acento), espaços e travessão (-). Números e outros caracteres especiais são recusados com uma mensagem (até 100 caracteres).

## Aba Empréstimos e devoluções (RF1.3 e RF1.4)

![Tela de empréstimos](tela_emprestimos.png)

- **Emprestar:** escolha o usuário e o livro nas listas e clique em **Emprestar**. A mensagem mostra a data prevista de devolução.
- **Devolver:** clique no empréstimo na tabela, confira a data da devolução (vem com a data de hoje) e clique em **Devolver selecionado**. A mensagem mostra a multa, se houver.
- O sistema recusa, com uma mensagem: livro sem exemplar (RN1.4), usuário no limite empréstimos (RN1.3) e usuário com empréstimo atrasado (RN1.6).

## Aba Em aberto / Atrasados (RF1.6)

![Tela de atrasados](tela_atrasados.png)

- Mostra todos os empréstimos em aberto. Os atrasados ficam **em vermelho**, com os dias de atraso e a multa até hoje.
- Marque **Mostrar só os atrasados** para ver só eles.

## Aba Relatório CSV (RF1.7, extra)

![Tela do relatório](tela_relatorio.png)

- Digite a data inicial e a final (dd/mm/aaaa) e clique em **Ver empréstimos do período** para conferir.
- Clique em **Gerar CSV**, escolha a pasta e o nome do arquivo e salve. O arquivo abre no Excel.