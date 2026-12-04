package construmax.view;

import construmax.exception.NegocioException;
import construmax.model.Compra;
import construmax.model.Fornecedor;
import construmax.service.Sistema;
import construmax.util.Formatador;

import java.math.BigDecimal;
import java.util.List;

import javax.swing.JTable;

/** Tela de FORNECEDORES: CRUD + consulta com total já comprado. */
public class PainelFornecedores extends PainelCrud<Fornecedor> {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;

    public PainelFornecedores(Sistema sistema) {
        super("Fornecedores", "Empresas que abastecem o estoque da loja.",
                "Novo fornecedor", "Buscar nome, CNPJ ou contato...");
        this.sistema = sistema;
        montar();
    }

    @Override
    protected String[] colunas() {
        return new String[]{"Razão social", "CNPJ", "Contato", "Telefone", "E-mail"};
    }

    @Override
    protected void configurarTabela(JTable t) {
        Ui.larguras(t, 250, 150, 150, 130, 230);
    }

    @Override
    protected Object[] linha(Fornecedor f) {
        return new Object[]{f.getNome(), f.getDocumentoFormatado(), f.getContato(),
                Formatador.telefone(f.getTelefone()), f.getEmail()};
    }

    @Override
    protected List<Fornecedor> carregar(String termo) {
        return sistema.fornecedores.pesquisar(termo);
    }

    @Override
    protected void novo() {
        FornecedorDialog d = new FornecedorDialog(janela(), sistema, null);
        d.setVisible(true);
        if (d.foiConfirmado()) {
            atualizar();
        }
    }

    @Override
    protected void editar(Fornecedor f) {
        FornecedorDialog d = new FornecedorDialog(janela(), sistema, f);
        d.setVisible(true);
        if (d.foiConfirmado()) {
            atualizar();
        }
    }

    @Override
    protected void excluir(Fornecedor f) {
        if (!Mensagem.confirmar(this, "Excluir fornecedor",
                "Deseja excluir o fornecedor \"" + f.getNome() + "\"?\nEsta ação não pode ser desfeita.", "Excluir")) {
            return;
        }
        try {
            sistema.fornecedores.excluir(f.getId());
            atualizar();
        } catch (NegocioException e) {
            Mensagem.erro(this, e.getMessage());
        }
    }

    @Override
    protected void consultar(Fornecedor f) {
        int qtd = 0;
        BigDecimal total = BigDecimal.ZERO;
        for (Compra c : sistema.compras.listar()) {
            if (f.getId().equals(c.getFornecedorId())) {
                qtd++;
                total = total.add(c.getTotal());
            }
        }
        StringBuilder sb = new StringBuilder();
        sb.append("CNPJ: ").append(f.getDocumentoFormatado()).append('\n');
        sb.append("Contato: ").append(f.getContato().isEmpty() ? "-" : f.getContato()).append('\n');
        sb.append("Telefone: ").append(f.getTelefone().isEmpty() ? "-" : Formatador.telefone(f.getTelefone())).append('\n');
        sb.append("E-mail: ").append(f.getEmail().isEmpty() ? "-" : f.getEmail()).append('\n');
        sb.append("Endereço: ").append(f.getEndereco().isEmpty() ? "-" : f.getEndereco()).append("\n\n");
        sb.append("Compras realizadas: ").append(qtd).append('\n');
        sb.append("Total comprado: ").append(Formatador.moeda(total));
        Mensagem.info(this, f.getNome(), sb.toString());
    }
}
