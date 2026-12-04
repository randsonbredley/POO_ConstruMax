package construmax.view;

import construmax.exception.NegocioException;
import construmax.model.Fornecedor;
import construmax.service.Sistema;
import construmax.util.Copia;

import java.awt.Window;

import javax.swing.JTextField;

/** Cadastro/edição de fornecedor (sempre pessoa jurídica). */
public class FornecedorDialog extends DialogoBase {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Fornecedor editando;

    private final JTextField tfNome = Ui.campo();
    private final JTextField tfCnpj = Ui.campo();
    private final JTextField tfContato = Ui.campo();
    private final JTextField tfTelefone = Ui.campo();
    private final JTextField tfEmail = Ui.campo();
    private final JTextField tfEndereco = Ui.campo();

    public FornecedorDialog(Window dono, Sistema sistema, Fornecedor existente) {
        super(dono, existente == null ? "Novo fornecedor" : "Editar fornecedor");
        this.sistema = sistema;
        this.editando = existente == null ? null : Copia.profunda(existente);

        Ui.Grade g = new Ui.Grade();
        g.adicionar("Razão social / nome *", tfNome, 0, 0, 2);
        g.adicionar("CNPJ *", tfCnpj, 0, 1, 1);
        g.adicionar("Contato (representante)", tfContato, 1, 1, 1);
        g.adicionar("Telefone (com DDD)", tfTelefone, 0, 2, 1);
        g.adicionar("E-mail", tfEmail, 1, 2, 1);
        g.adicionar("Endereço", tfEndereco, 0, 3, 2);

        if (editando != null) {
            tfNome.setText(editando.getNome());
            tfCnpj.setText(editando.getDocumentoFormatado());
            tfContato.setText(editando.getContato());
            tfTelefone.setText(editando.getTelefone());
            tfEmail.setText(editando.getEmail());
            tfEndereco.setText(editando.getEndereco());
        }
        montar(editando == null ? "Novo fornecedor" : "Editar fornecedor",
                "Empresas das quais a loja compra mercadoria.", g, "Salvar fornecedor");
    }

    @Override
    protected void salvar() throws NegocioException {
        Fornecedor f = editando != null ? editando : new Fornecedor();
        f.setNome(tfNome.getText());
        f.setCnpj(tfCnpj.getText());
        f.setContato(tfContato.getText());
        f.setTelefone(tfTelefone.getText());
        f.setEmail(tfEmail.getText());
        f.setEndereco(tfEndereco.getText());
        sistema.fornecedores.salvar(f);
    }
}
