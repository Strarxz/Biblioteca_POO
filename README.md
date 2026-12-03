<div align="center">
  <img src="assets/banner.png" width="100%">
</div>
  
  <div align="center">

# 📚 Library System
### Sistema de Gerenciamento de Biblioteca

*Projeto desenvolvido para a disciplina de Programação Orientada a Objetos (POO).*

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-74B9E7?style=flat-square&logo=sqlite&logoColor=white)
![Status](https://img.shields.io/badge/Status-Concluído-F4B8D3?style=flat-square)

</div>

---

### 🌷 Sobre o projeto

O **Library System** é um sistema de gerenciamento de biblioteca desenvolvido em Java, com o objetivo de administrar livros, usuários e empréstimos.

O sistema cadastra alunos e professores, registra empréstimos e devoluções, controla a disponibilidade de livros e calcula multas por atraso. Os dados ficam guardados em um banco SQLite e continuam lá depois que o programa fecha.

### 🛠️ Tecnologias

- **Java 17 ou mais novo** — linguagem principal.
- **Java Swing** — interface gráfica.
- **SQLite** — banco de dados.
- **JDBC** — conexão com o banco de dados (driver em `lib/sqlite-jdbc-3.41.2.2.jar`).

### 📖 Funcionalidades

| Código | Funcionalidade | Onde |
|---|---|---|
| RF1.1 | Cadastrar, listar, editar e remover livros | Aba **Livros** |
| RF1.2 | Cadastrar, listar, editar e remover usuários (aluno ou professor) | Aba **Usuários** |
| RF1.3 | Registrar empréstimo e calcular a data prevista | Aba **Empréstimos e devoluções** |
| RF1.4 | Registrar devolução e mostrar a multa | Aba **Empréstimos e devoluções** |
| RF1.5 | Buscar livros por título ou autor | Aba **Livros** |
| RF1.6 | Listar empréstimos em aberto e destacar os atrasados | Aba **Em aberto / Atrasados** |
| RF1.7 (extra) | Relatório CSV dos empréstimos de um período | Aba **Relatório CSV** |

**Regras:** prazo de 7 dias para aluno e 15 para professor (RN1.1); multa de R$ 1,00 e R$ 0,50 por dia de atraso (RN1.2); limite de 3 e 5 empréstimos ao mesmo tempo (RN1.3); livro sem exemplar não é emprestado (RN1.4); livro emprestado não é removido (RN1.5); quem tem empréstimo atrasado não pega outro livro (RN1.6, extra).

### ▶️ Como executar

**Pela IDE (VS Code ou IntelliJ):** abra a pasta do projeto, abra `src/gui/TelaPrincipal.java` e clique em **Run**. O `.jar` da pasta `lib` precisa estar nas bibliotecas do projeto.

**Pelo terminal (PowerShell), dentro da pasta do projeto:**

```powershell
$arquivos = (Get-ChildItem -Recurse src -Filter *.java).FullName
javac -encoding UTF-8 -d out -cp lib\sqlite-jdbc-3.41.2.2.jar $arquivos
java -cp "out;lib\sqlite-jdbc-3.41.2.2.jar" gui.TelaPrincipal
```

Na primeira execução, o arquivo `biblioteca.db` e as tabelas são criados sozinhos.

### 🖥️ Telas

| Livros | Empréstimos |
|---|---|
| ![Livros](docs/tela_livros.png) | ![Empréstimos](docs/tela_emprestimos.png) |
| **Usuários** | **Em aberto / Atrasados** |
| ![Usuários](docs/tela_usuarios.png) | ![Atrasados](docs/tela_atrasados.png) |

O passo a passo de cada tela está em [`docs/manual_de_uso.md`](docs/manual_de_uso.md).

### 🗂️ Organização

```
src/
├── modelo/     classes do problema (Usuario, Aluno, Professor, Livro, Emprestimo, Biblioteca)
├── excecoes/   exceções do sistema
├── dao/        acesso ao banco SQLite (ConexaoBanco, LivroDAO, UsuarioDAO, EmprestimoDAO)
├── arquivo/    relatório CSV
├── gui/        telas em Swing (TelaPrincipal e uma aba para cada parte)
└── app/        Main de console e classes de teste
docs/           diagramas UML, relacionamentos, manual de uso, testes e imagens das telas
```

### 🧩 Conceitos de POO

- **Abstração e herança:** `Usuario` é abstrata; `Aluno` e `Professor` herdam dela.
- **Polimorfismo:** a multa e o limite vêm de `getTaxaMultaDiaria()` e `getLimiteEmprestimos()`, sem `if` para descobrir o tipo. A `TelaPrincipal` atualiza qualquer aba pela interface `Atualizavel`.
- **Encapsulamento:** a quantidade de exemplares só muda por `emprestarExemplar()` e `devolverExemplar()`.
- **Sobrecarga:** `buscar(titulo)` e `buscar(titulo, autor)`.
- **Exceções:** erros de regra viram exceções do sistema e aparecem na tela em caixas de mensagem.

### 📌 Entregas

As versões de cada entrega estão marcadas com as tags `entrega1`, `entrega2`, `entrega3` e `entrega4`. Os diagramas estão na pasta `docs`.

---

<div align="center">

*Feito com ☕ Java e 📚 conhecimento.*

</div>