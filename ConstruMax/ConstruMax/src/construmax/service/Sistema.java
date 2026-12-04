package construmax.service;

import construmax.dao.ClienteDAO;
import construmax.dao.FuncionarioDAO;
import construmax.dao.CompraDAO;
import construmax.dao.FornecedorDAO;
import construmax.dao.ProdutoDAO;
import construmax.dao.VendaDAO;
import construmax.exception.PersistenciaException;

/**
 * "Ponto de montagem" da aplicação (injeção de dependências feita à mão).
 *
 * Cria UMA vez cada DAO e cada Service e liga um no outro. A interface gráfica
 * recebe apenas este objeto e usa os serviços; ela não conhece DAOs nem arquivos.
 *
 *   View (Swing)  ->  Service (regras)  ->  DAO (arquivos)  ->  Model (entidades)
 */
public class Sistema {

    public final Sessao sessao = new Sessao();
    public final FuncionarioService funcionarios;
    public final ProdutoService produtos;
    public final ClienteService clientes;
    public final FornecedorService fornecedores;
    public final VendaService vendas;
    public final CompraService compras;
    public final FaturaService faturas;
    public final RelatorioService relatorios;

    public Sistema() throws PersistenciaException {
        ProdutoDAO produtoDAO = new ProdutoDAO();
        ClienteDAO clienteDAO = new ClienteDAO();
        FornecedorDAO fornecedorDAO = new FornecedorDAO();
        VendaDAO vendaDAO = new VendaDAO();
        CompraDAO compraDAO = new CompraDAO();
        FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

        this.funcionarios = new FuncionarioService(funcionarioDAO, vendaDAO, compraDAO, sessao);
        this.funcionarios.garantirAdministradorPadrao(); // cria admin/admin123 no primeiro uso
        this.produtos = new ProdutoService(produtoDAO, vendaDAO, compraDAO);
        this.clientes = new ClienteService(clienteDAO, vendaDAO);
        this.fornecedores = new FornecedorService(fornecedorDAO, compraDAO);
        this.vendas = new VendaService(vendaDAO, produtoDAO, clienteDAO, sessao);
        this.compras = new CompraService(compraDAO, produtoDAO, fornecedorDAO, sessao);
        this.faturas = new FaturaService();
        this.relatorios = new RelatorioService(vendaDAO, compraDAO);
    }
}
