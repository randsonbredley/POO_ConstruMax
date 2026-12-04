package construmax.view;

import construmax.model.Cliente;
import construmax.model.Fornecedor;
import construmax.model.Produto;
import construmax.util.Formatador;

import java.awt.Component;

import javax.swing.JList;

/**
 * Como mostrar Produto / Cliente / Fornecedor dentro de um ComboBox:
 *  - Produto: "CÓDIGO - nome (marca)   •   estoque: 12 sc   •   R$ 38,90"  (vermelho se vencido)
 *  - Cliente: "Nome  •  CPF/CNPJ"
 */
public class RenderizadorEntidades extends Ui.RenderizadorLista {

    private static final long serialVersionUID = 1L;

    @Override
    public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                  boolean selecionado, boolean foco) {
        super.getListCellRendererComponent(lista, valor, indice, selecionado, foco);
        if (valor instanceof Produto) {
            Produto p = (Produto) valor;
            setText(p.getCodigo() + " - " + p.getDescricaoCompleta() + "   •   estoque: "
                    + Formatador.quantidade(p.getEstoqueAtual()) + " " + p.getUnidade().getSigla()
                    + "   •   " + Formatador.moeda(p.getPrecoVenda())
                    + (p.isVencido() ? "   •   VENCIDO" : ""));
            if (p.isVencido()) {
                setForeground(Tema.PERIGO);
            }
        } else if (valor instanceof Cliente) {
            Cliente c = (Cliente) valor;
            setText(c.getNome() + "   •   " + c.getDocumentoFormatado());
        } else if (valor instanceof Fornecedor) {
            Fornecedor f = (Fornecedor) valor;
            setText(f.getNome() + "   •   " + f.getDocumentoFormatado());
        }
        return this;
    }
}
