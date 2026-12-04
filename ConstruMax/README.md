# ConstruMax — Sistema de Gestão para Loja de Materiais de Construção (Tema T13)

Projeto prático de **Programação Orientada a Objetos** em **Java + Swing**, com persistência em
**arquivos (serialização)** e **arquitetura em camadas**.

![Painel](docs/prints/01_painel.png)

---

## 1. Como fazer funcionar (passo a passo)

### Requisito único: JDK 11 ou superior
Verifique no terminal (cmd / PowerShell / bash):

```
java -version
javac -version
```

Os dois comandos precisam responder com versão **11 ou maior**. Se `javac` não for encontrado, instale
o **JDK** (não basta o JRE): <https://adoptium.net>. Depois reabra o terminal.

### Opção A — Windows (mais simples)
1. Extraia o `.zip` em uma pasta (ex.: `C:\ConstruMax`).
2. Dê duplo clique em **`compilar.bat`** (gera as classes e o `ConstruMax.jar`).
3. Dê duplo clique em **`executar.bat`**.

> O `ConstruMax.jar` já vem pronto no zip: se preferir, pule o passo 2 e abra só o `executar.bat`.

### Opção B — Linux / macOS
```bash
cd ConstruMax
./compilar_e_executar.sh            # compila e abre o sistema
./compilar_e_executar.sh testar     # compila e roda o teste automático (sem janela)
```
(se der "permission denied": `chmod +x compilar_e_executar.sh`)

### Opção C — Linha de comando manual (qualquer sistema)
```bash
# dentro da pasta ConstruMax
mkdir out
javac -encoding UTF-8 -d out $(find src -name "*.java")      # Linux/macOS
java -cp out construmax.Main
```
No Windows (cmd): `dir /s /b src\*.java > fontes.txt` e depois `javac -encoding UTF-8 -d out @fontes.txt`.

### Opção D — Dentro de uma IDE (IntelliJ, Eclipse, NetBeans, VS Code)
1. Crie um projeto Java vazio e **copie a pasta `src`** para dentro dele (ou "Open" na pasta `ConstruMax`).
2. Marque `src` como *Source Root* (IntelliJ: botão direito → *Mark Directory as → Sources Root*).
3. Execute a classe **`construmax.Main`** (tem o método `main`).
4. Para o teste automático, execute **`construmax.TesteConsole`**.

### Primeira execução
Ao abrir pela primeira vez (sem dados), o sistema pergunta se deseja **carregar dados de exemplo**
(produtos, clientes, compras e vendas fictícios). Recomendo **Carregar exemplos** para apresentar o projeto:
o painel, os relatórios e os alertas já aparecem preenchidos.

Para **recomeçar do zero**: feche o sistema e apague a pasta **`dados`** (e `faturas`, se quiser).

### Login e funcionários (novo)
O sistema agora **exige login**. No primeiro acesso use **`admin`** / **`admin123`** (o sistema pede para você trocar a senha).
Com os dados de exemplo também existem os vendedores **`carla`** e **`pedro`** (senha `vendas123`).

| Perfil | Pode |
|---|---|
| **Administrador** | tudo, incluindo **Funcionários** (cadastrar, editar, desativar, excluir) e **Relatórios** |
| **Vendedor** | Produtos, Clientes, Fornecedores, Vendas e Compras (não vê Funcionários nem Relatórios) |

- Cada **venda grava o vendedor** logado e cada **compra grava o responsável**; o nome aparece na **fatura** (`VENDEDOR : ...`), nas listas e nos **Relatórios** (vendas por vendedor / compras por responsável).
- Senhas são guardadas só como **hash PBKDF2 + sal** (nunca em texto). Senha provisória dada pelo administrador deve ser trocada no 1º acesso.
- Proteções: não é possível excluir/desativar o próprio usuário nem o **último administrador**; funcionário com vendas/compras não é excluído (apenas desativado); login e CPF são únicos.
- Botões **Senha** (alterar a própria senha) e **Sair** ficam no canto inferior esquerdo.
- **Esqueceu a senha do admin?** Feche o programa e apague `dados/funcionarios.dat`: o `admin/admin123` é recriado (cadastros de funcionários se perdem; vendas antigas mantêm o nome do vendedor).

![Login](docs/prints/00_login.png)
![Funcionários](docs/prints/06_funcionarios.png)

### Onde ficam os arquivos gerados
| Pasta | Conteúdo |
|---|---|
| `dados/` | `produtos.dat`, `clientes.dat`, `fornecedores.dat`, `vendas.dat`, `compras.dat`, `funcionarios.dat` (objetos serializados) |
| `faturas/` | faturas salvas em `.txt` (botão "Salvar em arquivo" da janela de fatura) |

As pastas são criadas **na pasta de onde o programa é executado** (ao lado do `.jar`).

---

## 2. O que o enunciado pede × onde está implementado

| Requisito do enunciado | Implementação |
|---|---|
| Entidades refletem o negócio (construção) | `Produto` é abstrata, com 4 subclasses: **`MaterialBasico`** (peso, validade — cimento/argamassa vencem), **`Tinta`** (cor, acabamento, volume, rendimento m²/L, validade), **`Ferramenta`** (voltagem, garantia), **`MaterialHidraulicoEletrico`** (linha, bitola/amperagem, norma ABNT). Clientes têm **tipo** (Pessoa Física, Profissional, Construtora) com desconto padrão; vendas têm **entrega e frete**; unidades de medida reais (saco, m³, barra, lata…) |
| Registro de produtos e clientes | `PainelProdutos`, `PainelClientes` (+ `PainelFornecedores`) |
| Gestão de **compras** e **vendas** | `CompraService`, `VendaService`, telas `PainelCompras`, `PainelVendas` |
| **Fatura** a cada venda | `Fatura` + `FaturaService` (número `FAT-ano-nnnnnn`, texto formatado, salvar `.txt`, imprimir). Abre automaticamente ao finalizar a venda |
| **Alerta** de estoque mínimo (valor por produto) | Cada produto tem `estoqueMinimo`. `VendaService.gerarAlertas()` devolve os alertas e `PainelVendas.mostrarAlertas()` exibe a caixa de alerta logo após a venda. Também aparece no painel e na coluna Status |
| **CRUD** de cada entidade | Inserir / Modificar / Excluir / **Consultar** (busca + botão Consultar) / **Listar** — em Produtos, Clientes, Fornecedores, Vendas e Compras |
| Informações gerenciais | `RelatorioService` + tela **Relatórios**: total de vendas do mês, produto **mais** e **menos** vendido, **melhor cliente**, **dia com mais vendas**, lucro bruto, ticket médio, vendas por categoria e por forma de pagamento, gráfico por dia |
| Persistência em **arquivos** (java.io, serialização) | `ArquivoDAO<T>`: `ObjectOutputStream` / `ObjectInputStream`, gravação atômica via arquivo temporário. Entidades implementam `Serializable` |
| Interface **gráfica** (Swing) | Pacote `view`: tema próprio, botões/cartões/tabelas/gráfico desenhados com Java2D |
| **Arquitetura em camadas** | `view` → `service` → `dao` → `model` (+ `exception` e `util`) — ver seção 3 |

---

## 3. Arquitetura em camadas

```
┌──────────────────────────────────────────────────────────────┐
│  VIEW (construmax.view)        Swing: janelas, painéis, tabelas│
│   só chama Services; nunca toca em arquivos nem em DAOs        │
├──────────────────────────────────────────────────────────────┤
│  SERVICE (construmax.service)  REGRAS DE NEGÓCIO               │
│   validações, baixa/entrada de estoque, alertas, fatura,       │
│   relatórios, integridade (não apagar cliente com vendas...)   │
├──────────────────────────────────────────────────────────────┤
│  DAO (construmax.dao)          PERSISTÊNCIA em arquivos        │
│   ArquivoDAO<T> genérico + um DAO por entidade                 │
├──────────────────────────────────────────────────────────────┤
│  MODEL (construmax.model)      ENTIDADES (POO pura)            │
│   herança, polimorfismo, abstração, encapsulamento             │
└──────────────────────────────────────────────────────────────┘
   Transversais: exception (erros próprios) · util (formatação, validação CPF/CNPJ)
```

Fluxo de uma venda: `PainelVendas` → `VendaDialog` → `VendaService.registrar()` → `ProdutoDAO`/`VendaDAO` → arquivos `.dat`.
A montagem de tudo (injeção de dependência manual) está em `service/Sistema.java`.

### Hierarquia de classes do modelo
```
Entidade (abstract, Serializable, id)
 ├─ Pessoa (abstract: nome, telefone, e-mail, endereço)
 │    ├─ Cliente     (tipo, CPF/CNPJ)
 │    └─ Fornecedor  (CNPJ, contato)
 ├─ Produto (abstract: preços, estoque, estoque mínimo)
 │    ├─ MaterialBasico
 │    ├─ Tinta
 │    ├─ Ferramenta
 │    └─ MaterialHidraulicoEletrico
 ├─ Venda   (itens, cliente, pagamento, desconto, frete, fatura)
 └─ Compra  (itens, fornecedor, nota fiscal)
Apoio: ItemVenda, ItemCompra, Fatura, TipoCliente, TipoProduto, UnidadeMedida, FormaPagamento (enums/valores)
```

### Conceitos de POO aplicados (bom para a arguição)
- **Abstração**: `Entidade`, `Pessoa` e `Produto` são abstratas, com métodos abstratos (`getDetalhes()`, `validarEspecifico()`, `getDocumentoFormatado()`).
- **Herança**: 4 tipos de produto herdam de `Produto`; `Cliente`/`Fornecedor` herdam de `Pessoa`.
- **Polimorfismo**: a tabela chama `produto.getDetalhes()` e `produto.validar()` sem saber o tipo concreto; cada subclasse responde do seu jeito. `Pessoa.getDocumentoFormatado()` idem.
- **Encapsulamento**: atributos privados; setters normalizam dados (trim, 2 casas decimais, só dígitos no CPF).
- **Interfaces**: `Serializable`, `Atualizavel`, `Icon`.
- **Genéricos**: `ArquivoDAO<T extends Entidade>`, `ModeloLista<T>`, `PainelCrud<T>`.
- **Exceções próprias** (checked): `NegocioException` → `ValidacaoException`, `EstoqueInsuficienteException`, `RegistroNaoEncontradoException`, `PersistenciaException`.
- **Padrões**: DAO, Service, Template Method (`DialogoBase`, `PainelCrud`), Factory (`ProdutoDialog.criar`), Injeção de dependências manual (`Sistema`), MVC no Swing (`ModeloLista` + `JTable`).
- **Coleções**: `List`, `Map`/`LinkedHashMap`, `TreeMap`, `Comparator`, expressões lambda e referências de método.
- **`BigDecimal`** para dinheiro e quantidades (nunca `double`).
- **Java 8 `java.time`** (`LocalDate`, `LocalDateTime`, `YearMonth`).

---

## 4. Regras de negócio implementadas

**Vendas**
- Venda exige cliente, ao menos 1 item, desconto entre 0 e 100%, frete ≥ 0.
- O **desconto é sugerido pelo tipo do cliente** (Pessoa Física 0%, Profissional 3%, Construtora 5%) e pode ser alterado.
- **Estoque é conferido antes de qualquer alteração** ("tudo ou nada"): se faltar um item, nada é baixado.
- Unidades **não fracionáveis** (saco, caixa, lata…) só aceitam quantidade inteira; metro, kg, m³, litro aceitam fração.
- **Produto vencido não pode ser vendido** (cimento, argamassa, tinta têm validade).
- Itens guardam **foto do preço/custo** no momento da venda: mudar o preço depois não altera faturas antigas.
- Editar venda reajusta o estoque; **excluir venda devolve os itens** ao estoque.
- Ao final: **alerta** para cada produto cujo estoque ficou **abaixo do mínimo** + **fatura**.

**Compras**
- Entrada de estoque; o **custo do produto passa a ser o valor da última compra**.
- Excluir/editar compra é recusado se a mercadoria já foi vendida e o estoque ficaria negativo.

**Acesso**
- Venda/compra só é registrada com usuário logado; o vendedor/responsável **não pode ser alterado** depois (editar mantém o original).

**Integridade**
- Cliente/fornecedor/produto **com histórico** não podem ser excluídos.
- CPF e CNPJ validados pelos **dígitos verificadores**; documento duplicado é recusado.
- Não pode haver 2 produtos com mesmo nome e marca.

---

## 5. Guia rápido de uso

| Quero… | Faça |
|---|---|
| Ver o resumo da loja | Menu **Painel** |
| Cadastrar produto | **Produtos → Novo produto** (os campos mudam conforme a categoria) |
| Editar | Selecione a linha e **Editar** (ou duplo clique) |
| Excluir | Selecione e **Excluir** (pede confirmação) |
| Consultar | Digite na busca (filtra na hora) e/ou **Consultar** para ver os detalhes |
| Ordenar | Clique no cabeçalho da coluna (ordena por valor real, não por texto) |
| Fazer uma venda | **Vendas → Nova venda**: escolha o cliente, adicione produtos (qtd + **Adicionar**), pagamento, entrega/frete → **Finalizar venda** |
| Ver/imprimir/salvar fatura | Abre sozinha após a venda; depois em **Vendas → Ver fatura** |
| Repor estoque | **Compras → Nova compra** |
| Cadastrar funcionário (admin) | **Funcionários → Novo funcionário** (perfil, login e senha provisória) |
| Trocar minha senha / sair | Botões **Senha** e **Sair** no canto inferior esquerdo |
| Responder "melhor cliente, mais vendido…" | Menu **Relatórios** (filtro de período no canto superior) |

**Dica de digitação:** use **vírgula** nos decimais (`38,90`, `3,6`) e datas no formato `dd/mm/aaaa`.

### Roteiro sugerido para demonstrar (5 minutos)
0. **Login** como `admin`; em **Funcionários** cadastre um vendedor, saia e entre com ele; faça uma venda e veja o **vendedor na fatura**.
1. **Painel**: mostre indicadores, gráfico, estoque baixo e validade.
2. **Produtos**: crie uma **Tinta** (note os campos específicos) e uma **Ferramenta**.
3. **Clientes**: tente salvar CPF inválido (`111.111.111-11`) → recusado.
4. **Vendas → Nova venda**: tente vender mais do que há em estoque → recusado; depois venda uma quantidade que deixe o estoque **abaixo do mínimo** → **alerta** + **fatura**.
5. **Vendas → Excluir** a venda → estoque volta (confira em Produtos).
6. **Relatórios**: responda às 4 perguntas do enunciado.
7. **Persistência**: feche o programa, abra de novo → tudo continua lá (arquivos em `dados/`).

---

## 6. Estrutura de pastas

```
ConstruMax/
├── src/construmax/
│   ├── Main.java                  ponto de entrada (login -> janela principal)
│   ├── TesteConsole.java          teste automático das regras (sem interface)
│   ├── model/        entidades (Produto, Tinta, Cliente, Venda, Compra, ...)
│   ├── dao/          ArquivoDAO<T> + DAOs (persistência em arquivo)
│   ├── service/      regras de negócio, relatórios, fatura, dados de exemplo
│   ├── view/         telas Swing (painéis, diálogos, tema, componentes)
│   ├── exception/    exceções do sistema
│   └── util/         formatação (R$, datas), validação CPF/CNPJ, cópia profunda
├── docs/prints/      capturas de tela
├── compilar.bat · executar.bat · testar.bat        (Windows)
├── compilar_e_executar.sh                          (Linux/macOS)
├── ConstruMax.jar                                  (executável pronto)
└── README.md
```

---

## 7. Perguntas prováveis na arguição (e respostas curtas)

**Por que serialização e não texto/CSV?** Porque grava o grafo de objetos inteiro (inclusive herança e listas de itens) com poucas linhas; as entidades só precisam implementar `Serializable`. A desvantagem é que o arquivo é binário e depende da versão da classe (`serialVersionUID`).

**Como evita corromper o arquivo se o programa cair?** `ArquivoDAO.gravar()` escreve em um arquivo temporário e só depois o move sobre o definitivo (troca atômica).

**Por que `BigDecimal` e não `double`?** `double` não representa 0,1 exatamente (0,1+0,2 = 0,30000000000000004). Para dinheiro e estoque usamos `BigDecimal` com 2/3 casas.

**Onde fica a regra do estoque mínimo?** Atributo `estoqueMinimo` em `Produto`; método `isEstoqueBaixo()` (estoque < mínimo); `VendaService` gera o alerta após baixar o estoque; a `view` só exibe.

**Por que a View não acessa os arquivos?** Para separar responsabilidades: trocar o arquivo por banco de dados mexeria só no `dao`; trocar o Swing por web mexeria só na `view`.

**Por que o item de venda guarda o preço?** Para o histórico não mudar quando o preço do produto mudar (a fatura antiga continua com o valor realmente cobrado).

**Por que as janelas editam uma *cópia* do objeto?** Os DAOs mantêm os objetos em memória; se a janela alterasse o original e a validação falhasse, o dado em memória ficaria diferente do arquivo. Por isso `Copia.profunda()` (serialização) e só se o Service aceitar a cópia ela substitui o original.

**O que é polimorfismo aqui?** A lista de produtos tem objetos de 4 classes; a tabela chama `getDetalhes()` e `validar()` e cada classe responde de forma diferente.

**Como o "produto mais vendido" é calculado?** `RelatorioService.rankingProdutos()` soma as quantidades dos itens vendidos no período e ordena do maior para o menor (desempate por faturamento). Primeiro = mais vendido, último = menos vendido. *(Observação: soma quantidades de unidades diferentes — tijolos contam como unidades, sacos como sacos — por isso a tela mostra também o faturamento.)*

---

## 8. Problemas comuns

| Sintoma | Solução |
|---|---|
| `'javac' não é reconhecido` | Instale o **JDK** (não só o JRE) e reabra o terminal |
| `UnsupportedClassVersionError` | Seu `java` é mais antigo que o `javac` usado; use JDK 11+ nos dois |
| Acentos estranhos no terminal | Normal em consoles antigos; os `.bat` já usam UTF-8. A janela gráfica não é afetada |
| `Falha ao ler o arquivo ... .dat` | Você alterou as classes depois de gravar dados. Apague a pasta `dados` |
| Janela muito grande em tela pequena | A janela se ajusta ao tamanho da tela (mínimo 1000×640) |
| Quero zerar tudo | Feche o programa e apague a pasta `dados` |

---

*Dados de exemplo são fictícios. CPFs/CNPJs de exemplo são gerados com dígitos verificadores válidos, mas não pertencem a ninguém.*
