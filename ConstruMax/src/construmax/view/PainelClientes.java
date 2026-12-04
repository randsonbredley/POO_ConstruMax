package construmax.view;

import construmax.exception.NegocioException;
import construmax.model.Cliente;
import construmax.model.Venda;
import construmax.service.Sistema;
import construmax.util.Formatador;

import java.math.BigDecimal;
import java.util.List;

import javax.swing.JTable;

/** Tela de CLIENTES: CRUD + consulta com histórico de compras. */
public class PainelClientes extends PainelCrud<Cliente> {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;

    public PainelClientes(Sistema sistema) {
        super("Clientes", "Pessoas físicas, profissionais autônomos e construtoras que compram na loja.",
                "Novo cliente", "Buscar nome, CPF/CNPJ ou e-mail...");
        this.sistema = sistema;
        montar();
    }

    @Override
    protected String[] colunas() {
        return new String[]{"Cód.", "Nome / razão social", "Tipo", "CPF / CNPJ", "Telefone", "E-mail", "Desconto padrão"};
    }

    @Override
    protected void configurarTabela(JTable t) {
        Ui.larguras(t, 50, 230, 160, 140, 120, 210, 110);
    }

    @Override
    protected Object[] linha(Cliente c) {
        return new Object[]{Valor.inteiro(c.getId()), c.getNome(), c.getTipo().getDescricao(), c.getDocumentoFormatado(),
                Formatador.telefone(c.getTelefone()), c.getEmail(), Valor.percentual(c.getDescontoPadrao())};
    }

    @Override
    protected List<Cliente> carregar(String termo) {
        return sistema.clientes.pesquisar(termo);
    }

    @Override
    protected void novo() {
        ClienteDialog d = new ClienteDialog(janela(), sistema, null);
        d.setVisible(true);
        if (d.foiConfirmado()) {
            atualizar();
        }
    }

    @Override
    protected void editar(Cliente c) {
        ClienteDialog d = new ClienteDialog(janela(), sistema, c);
        d.setVisible(true);
        if (d.foiConfirmado()) {
            atualizar();
        }
    }

    @Override
    protected void excluir(Cliente c) {
        if (!Mensagem.confirmar(this, "Excluir cliente",
                "Deseja excluir o cliente \"" + c.getNome() + "\"?\nEsta ação não pode ser desfeita.", "Excluir")) {
            return;
        }
        try {
            sistema.clientes.excluir(c.getId());
            atualizar();
        } catch (NegocioException e) {
            Mensagem.erro(this, e.getMessage());
        }
    }

    @Override
    protected void consultar(Cliente c) {
        int qtd = 0;
        BigDecimal total = BigDecimal.ZERO;
        for (Venda v : sistema.vendas.listar()) {
            if (c.getId().equals(v.getClienteId())) {
                qtd++;
                total = total.add(v.getTotal());
            }
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Tipo: ").append(c.getTipo().getDescricao()).append('\n');
        sb.append("Documento: ").append(c.getDocumentoFormatado()).append('\n');
        sb.append("Telefone: ").append(c.getTelefone().isEmpty() ? "-" : Formatador.telefone(c.getTelefone())).append('\n');
        sb.append("E-mail: ").append(c.getEmail().isEmpty() ? "-" : c.getEmail()).append('\n');
        sb.append("Endereço: ").append(c.getEndereco().isEmpty() ? "-" : c.getEndereco()).append('\n');
        sb.append("Desconto padrão: ").append(Formatador.percentual(c.getDescontoPadrao())).append("\n\n");
        sb.append("Compras realizadas: ").append(qtd).append('\n');
        sb.append("Total gasto na loja: ").append(Formatador.moeda(total));
        Mensagem.info(this, c.getNome(), sb.toString());
    }
}
