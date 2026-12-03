# Testes do guia — Projeto 1: Biblioteca

Os testes do item "Como saber se está certo" do guia, e onde cada um é conferido.

| Nº | Teste do guia | Como conferir na tela | Resultado |
|---|---|---|---|
| 1 | Emprestar a um aluno marca a devolução para 7 dias depois; para um professor, 15 dias (RN1.1) | Aba Empréstimos: emprestar para um aluno e para um professor e ler a data na mensagem | OK |
| 2 | Devolver 3 dias atrasado cobra R$ 3,00 do aluno e R$ 1,50 do professor (RN1.2) | Aba Empréstimos: na devolução, digitar a data prevista + 3 dias | OK |
| 3 | Emprestar um livro sem exemplar mostra uma mensagem e não muda nada no banco (RN1.4) | Cadastrar um livro com 0 exemplares e tentar emprestar | OK |
| 4 | O aluno não consegue pegar o quarto livro ao mesmo tempo (RN1.3) | Emprestar 3 livros para o mesmo aluno e tentar o quarto | OK |
| 5 | Fechar e abrir o programa mantém livros, usuários e empréstimos | Fechar a janela, abrir de novo e conferir as abas | OK |
| Extra | Quem tem multa pendente não pega outro livro (RN1.6) | Usuário com empréstimo em vermelho na aba Atrasados tenta emprestar | OK |

## Teste automático

A classe `app.TesteRegrasEmprestimo` faz os testes 1 a 4 e o extra direto no banco e apaga os dados de teste no final.
O teste 5 é feito pelo `app.TesteFinal` (rodar duas vezes) ou pela própria tela.

Saída esperada:

```
=== TESTE 1: PRAZO (RN1.1) ===
OK: aluno devolve 7 dias depois
OK: professor devolve 15 dias depois

=== TESTE 2: MULTA COM 3 DIAS DE ATRASO (RN1.2) ===
OK: aluno paga R$ 3,00 (pagou 3.0)
OK: professor paga R$ 1,50 (pagou 1.5)

=== TESTE 3: LIVRO SEM EXEMPLAR (RN1.4) ===
Mensagem mostrada: Não há exemplares disponíveis de "Livro Esgotado".
OK: nada mudou no banco

=== TESTE 4: QUARTO LIVRO DO ALUNO (RN1.3) ===
A aluna está com 3 livros.
Mensagem mostrada: Aluna Teste já atingiu o limite de 3 empréstimos ao mesmo tempo.
OK: o quarto livro foi recusado

=== TESTE 5 (EXTRA): MULTA PENDENTE (RN1.6) ===
Mensagem mostrada: Professor Teste tem empréstimo atrasado (multa pendente) e não pode pegar outro livro.
OK: quem está com livro atrasado não pega outro
```
