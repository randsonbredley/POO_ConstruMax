package construmax.view;

import construmax.exception.NegocioException;
import construmax.model.Venda;
import construmax.service.ResultadoVenda;
import construmax.service.Sistema;
import construmax.util.Formatador;

import java.util.List;

import javax.swing.JTable;

/**
 * Tela de VENDAS: nova venda (baixa estoque + emite fatura + alerta de estoque mínimo),
 * editar, excluir (devolve ao estoque) e consultar a fatura.
 */
public class PainelVendas extends PainelCrud<Venda> {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;

    public PainelVendas(Sistema sistema) {
        super("Vendas", "Registre vendas, emita faturas e acompanhe o histórico.",
                "Nova venda", "Buscar fatura, cliente ou produto...");
        this.sistema = sistema;
        btnConsultar.setText("Ver fatura");
        montar();
    }

    @Override
    protected String[] colunas() {
        return new String[]{"Fatura", "Data", "Cliente", "Vendedor", "Itens", "Pagamento", "Desc.", "Total"};
    }

    @Override
    protected void configurarTabela(JTable t) {
        Ui.larguras(t, 140, 130, 170, 105, 45, 115, 55, 110);
    }

    @Override
    protected Object[] linha(Venda v) {
        return new Object[]{v.getFatura().getNumero(), Valor.dataHora(v.getData()), v.getClienteNome(),
                v.getVendedorNome(), Valor.inteiro(v.getItens().size()), v.getFormaPagamento().getDescricao(),
                Valor.percentual(v.getDescontoPercentual()), Valor.moeda(v.getTotal())};
    }

    @Override
    protected List<Venda> carregar(String termo) {
        return sistema.vendas.pesquisar(termo);
    }

    @Override
    protected void novo() {
        VendaDialog d = new VendaDialog(janela(), sistema, null);
        d.setVisible(true);
        if (d.foiConfirmado()) {
            atualizar();
            ResultadoVenda r = d.getResultado();
            mostrarAlertas(r);                                           // REGRA: alerta de estoque mínimo
            new FaturaDialog(janela(), sistema, r.getVenda()).setVisible(true); // REGRA: fatura da venda
        }
    }

    @Override
    protected void editar(Venda v) {
        VendaDialog d = new VendaDialog(janela(), sistema, v);
        d.setVisible(true);
        if (d.foiConfirmado()) {
            atualizar();
            mostrarAlertas(d.getResultado());
        }
    }

    @Override
    protected void excluir(Venda v) {
        if (!Mensagem.confirmar(this, "Excluir venda",
                "Deseja excluir a venda " + v.getFatura().getNumero() + " (" + Formatador.moeda(v.getTotal()) + ")?\n"
                        + "Os produtos vendidos voltarão ao estoque.", "Excluir venda")) {
            return;
        }
        try {
            sistema.vendas.excluir(v.getId());
            atualizar();
        } catch (NegocioException e) {
            Mensagem.erro(this, e.getMessage());
        }
    }

    /** "Consultar" uma venda = abrir a sua fatura. */
    @Override
    protected void consultar(Venda v) {
        new FaturaDialog(janela(), sistema, v).setVisible(true);
    }

    private void mostrarAlertas(ResultadoVenda r) {
        if (!r.temAlertas()) {
            return;
        }
        StringBuilder sb = new StringBuilder("Os produtos abaixo ficaram com estoque ABAIXO do mínimo:\n\n");
        for (String a : r.getAlertas()) {
            sb.append("• ").append(a).append("\n\n");
        }
        Mensagem.aviso(this, "Alerta de estoque mínimo", sb.toString().trim());
    }
}
