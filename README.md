# 🏗️ ConstruMax

**Sistema de gestão para loja de materiais de construção** — Projeto Prático de Programação Orientada a Objetos (Tema **T13**).

Aplicação desktop em **Java + Swing**, com persistência em **arquivos** (sem banco de dados) e **arquitetura em camadas**.

---

## ✨ Funcionalidades

- **Login** com perfis **Administrador** e **Vendedor** (senhas protegidas com hash PBKDF2 + sal)
- **CRUD completo** (inserir, alterar, excluir, consultar e listar) de **Produtos, Clientes, Fornecedores, Funcionários, Vendas e Compras**
- **4 tipos de produto**: Material Básico, Tinta, Ferramenta e Hidráulico/Elétrico, cada um com seus atributos (validade, cor, voltagem, norma técnica...)
- **Vendas** com desconto por tipo de cliente, entrega/frete e **fatura** automática (com o **vendedor** que realizou a venda), que pode ser impressa ou salva em `.txt`
- **Compras** que dão entrada no estoque e atualizam o custo do produto
- **Alerta de estoque mínimo** (valor definido por produto) após cada venda
- **Controle de validade**: produto vencido não pode ser vendido
- **Relatórios**: total de vendas do mês, produto mais/menos vendido, melhor cliente, dia com mais vendas, lucro bruto, ticket médio, vendas por categoria, forma de pagamento e vendedor
- Validação de **CPF e CNPJ** pelos dígitos verificadores
- Interface moderna desenhada com Java2D (tema próprio, gráfico, ícones)

## 🚀 Como executar

**Requisito:** JDK 11 ou superior (`java -version` para conferir).

### Opção 1 — Eclipse (mais simples)
1. `File → Import → Existing Projects into Workspace` e selecione a pasta do projeto (já vem com `.project` e `.classpath`)
2. Abra `src/construmax/Main.java`
3. Clique com o botão direito → `Run As → Java Application`

### Opção 2 — Outra IDE (IntelliJ, NetBeans, VS Code)
Importe a pasta como projeto Java, marque `src` como pasta de código-fonte e execute a classe **`construmax.Main`**.

### Opção 3 — Linha de comando

**Windows (Prompt de Comando)**, dentro da pasta do projeto:
```bat
mkdir bin
dir /s /b src\*.java > fontes.txt
javac --release 11 -encoding UTF-8 -d bin @fontes.txt
java -cp bin construmax.Main
```

**Linux / macOS**, dentro da pasta do projeto:
```bash
mkdir -p bin
javac --release 11 -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin construmax.Main
```

> Os arquivos `.class` ficam na pasta `bin/` (gerada ao compilar). A pasta `dados/` é criada automaticamente ao rodar o programa.

### 🔑 Primeiro acesso

| Usuário | Login | Senha | Perfil |
|---|---|---|---|
| Administrador | `admin` | `admin123` | Administrador (o sistema pede para trocar a senha) |
| Vendedora de exemplo | `carla` | `vendas123` | Vendedor |
| Vendedor de exemplo | `pedro` | `vendas123` | Vendedor |

Na primeira execução o sistema oferece **carregar dados de exemplo** (16 produtos, 6 clientes, funcionários, compras e vendas fictícias). Recomendado para conhecer o sistema.

> O **Administrador** acessa tudo, inclusive *Funcionários* e *Relatórios*. O **Vendedor** acessa cadastros, vendas e compras.

---

## 🧱 Arquitetura

Arquitetura **em camadas**, onde cada camada só conversa com a de baixo:

```
 VIEW (Swing)  ──►  SERVICE (regras de negócio)  ──►  DAO (arquivos)  ──►  MODEL (entidades)
                     + exception (erros próprios)  ·  util (formatação, validação, senha)
```

| Camada | Pacote | Responsabilidade |
|---|---|---|
| View | `construmax.view` | Telas Swing. Não acessa arquivos nem DAOs |
| Service | `construmax.service` | Regras: estoque, alertas, fatura, relatórios, permissões |
| DAO | `construmax.dao` | Leitura e gravação em arquivo |
| Model | `construmax.model` | Entidades (POO pura) |
| Exception | `construmax.exception` | Exceções de negócio |
| Util | `construmax.util` | Formatação, validação de CPF/CNPJ, hash de senha |

### Hierarquia de classes

```
Entidade (abstract, Serializable)
 ├── Pessoa (abstract)
 │    ├── Cliente
 │    ├── Fornecedor
 │    └── Funcionario
 ├── Produto (abstract)
 │    ├── MaterialBasico
 │    ├── Tinta
 │    ├── Ferramenta
 │    └── MaterialHidraulicoEletrico
 ├── Venda
 └── Compra
```

### Conceitos de POO aplicados

- **Abstração**: `Entidade`, `Pessoa` e `Produto` são abstratas, com métodos abstratos
- **Herança**: tipos de produto herdam de `Produto`; clientes, fornecedores e funcionários herdam de `Pessoa`
- **Polimorfismo**: `getDetalhes()`, `getDocumentoFormatado()` e `getValidade()` se comportam diferente em cada subclasse
- **Encapsulamento**: atributos privados; setters normalizam os dados
- Interfaces, **genéricos** (`ArquivoDAO<T>`, `PainelCrud<T>`), exceções próprias, coleções e lambdas
- Padrões: DAO, Service, Template Method, Factory Method, injeção de dependências manual

---

## 💾 Persistência

Os dados são gravados por **serialização de objetos** (`java.io`) na pasta `dados/`, criada ao lado de onde o programa é executado:

| Arquivo | Conteúdo |
|---|---|
| `dados/produtos.dat` | Produtos |
| `dados/clientes.dat` | Clientes |
| `dados/fornecedores.dat` | Fornecedores |
| `dados/funcionarios.dat` | Funcionários e logins (senha só como sal + hash) |
| `dados/vendas.dat` | Vendas, com vendedor e **fatura** |
| `dados/compras.dat` | Compras, com responsável e nota fiscal do fornecedor |
| `faturas/*.txt` | Faturas salvas em texto (botão "Salvar em arquivo") |

A gravação é **atômica** (arquivo temporário + troca), evitando corromper os dados.
Para **recomeçar do zero**, feche o programa e apague a pasta `dados/`.

---

## 🧪 Testes

Teste automático das regras de negócio (sem interface gráfica), com 37 verificações — estoque, alertas, fatura, login, permissões, integridade e persistência:

```bash
java -cp bin construmax.TesteConsole
```
Usa uma pasta temporária e **não altera** os seus dados.

---

## 📁 Estrutura do repositório

```
ConstruMax/
├── src/construmax/
│   ├── Main.java              ponto de entrada
│   ├── TesteConsole.java      testes das regras
│   ├── model/                 entidades
│   ├── dao/                   persistência em arquivo
│   ├── service/               regras de negócio
│   ├── view/                  interface Swing
│   ├── exception/             erros próprios
│   └── util/                  utilitários
├── .classpath · .project      configuração do projeto Eclipse
├── .gitignore
└── README.md
```

Criadas ao compilar/executar (não vão para o repositório): `bin/` (classes compiladas), `dados/` (arquivos de dados) e `faturas/` (faturas em `.txt`).

---

## 👨‍💻 Autor

**Randson Bredley** — Disciplina de Programação Orientada a Objetos
Professor(a): *Guilherme Cavalcanti* · Instituição: *IFPE - Campus Belo Jardim* · 2026
