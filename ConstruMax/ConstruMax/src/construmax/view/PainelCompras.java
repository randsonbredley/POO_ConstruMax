package construmax.view;

import construmax.exception.NegocioException;
import construmax.model.Compra;
import construmax.model.ItemCompra;
import construmax.service.Sistema;
import construmax.util.Formatador;

import java.util.List;

import javax.swing.JTable;

/** Tela de COMPRAS (reposição de estoque junto aos fornecedores): CRUD completo. */
public class PainelCompras extends PainelCrud<Compra> {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;

    public PainelCompras(Sistema sistema) {
        super("Compras", "Entrada de mercadorias: cada compra aumenta o estoque dos produtos.",
                "Nova compra", "Buscar fornecedor, nota ou produto...");
        this.sistema = sistema;
        montar();
    }

    @Override
    protected String[] colunas() {
        return new String[]{"Nº", "Data", "Fornecedor", "Responsável", "Nota fiscal", "Itens", "Total"};
    }

    @Override
    protected void configurarTabela(JTable t) {
        Ui.larguras(t, 50, 125, 230, 150, 110, 55, 110);
    }

    @Override
    protected Object[] linha(Compra c) {
        return new Object[]{Valor.inteiro(c.getId()), Valor.dataHora(c.getData()), c.getFornecedorNome(),
                c.getResponsavelNome(), c.getNumeroNotaFiscal(), Valor.inteiro(c.getItens().size()), Valor.moeda(c.getTotal())};
    }

    @Override
    protected List<Compra> carregar(String termo) {
        return sistema.compras.pesquisar(termo);
    }

    @Override
    protected void novo() {
        CompraDialog d = new CompraDialog(janela(), sistema, null);
        d.setVisible(true);
        if (d.foiConfirmado()) {
            atualizar();
        }
    }

    @Override
    protected void editar(Compra c) {
        CompraDialog d = new CompraDialog(janela(), sistema, c);
        d.setVisible(true);
        if (d.foiConfirmado()) {
            atualizar();
        }
    }

    @Override
    protected void excluir(Compra c) {
        if (!Mensagem.confirmar(this, "Excluir compra",
                "Deseja excluir a compra nº " + c.getId() + " (" + Formatador.moeda(c.getTotal()) + ")?\n"
                        + "As quantidades serão retiradas do estoque.", "Excluir compra")) {
            return;
        }
        try {
            sistema.compras.excluir(c.getId());
            atualizar();
        } catch (NegocioException e) {
            Mensagem.erro(this, e.getMessage());
        }
    }

    @Override
    protected void consultar(Compra c) {
        StringBuilder sb = new StringBuilder();
        sb.append("Fornecedor: ").append(c.getFornecedorNome()).append('\n');
        sb.append("Data: ").append(Formatador.dataHora(c.getData())).append('\n');
        sb.append("Responsável: ").append(c.getResponsavelNome()).append('\n');
        sb.append("Nota fiscal: ").append(c.getNumeroNotaFiscal().isEmpty() ? "-" : c.getNumeroNotaFiscal()).append("\n\n");
        for (ItemCompra i : c.getItens()) {
            sb.append("• ").append(Formatador.quantidade(i.getQuantidade())).append(' ').append(i.getUnidade().getSigla())
                    .append(" x ").append(i.getDescricao()).append(" a ").append(Formatador.moeda(i.getCustoUnitario()))
                    .append(" = ").append(Formatador.moeda(i.getTotal())).append('\n');
        }
        sb.append("\nTotal: ").append(Formatador.moeda(c.getTotal()));
        Mensagem.info(this, "Compra nº " + c.getId(), sb.toString());
    }
}
