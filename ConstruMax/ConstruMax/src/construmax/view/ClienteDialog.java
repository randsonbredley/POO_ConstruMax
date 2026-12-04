package construmax.view;

import construmax.exception.NegocioException;
import construmax.model.Cliente;
import construmax.model.TipoCliente;
import construmax.service.Sistema;
import construmax.util.Copia;

import java.awt.Window;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Cadastro/edição de cliente. O rótulo do documento muda entre CPF e CNPJ conforme o tipo. */
public class ClienteDialog extends DialogoBase {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Cliente editando;

    private final JComboBox<TipoCliente> cbTipo = Ui.combo(TipoCliente.values());
    private final JTextField tfNome = Ui.campo();
    private final JTextField tfDocumento = Ui.campo();
    private final JTextField tfTelefone = Ui.campo();
    private final JTextField tfEmail = Ui.campo();
    private final JTextField tfEndereco = Ui.campo();
    private final JLabel lblDesconto = Ui.subtitulo(" ");
    private final JLabel lblDocumento = new JLabel("CPF *");

    public ClienteDialog(Window dono, Sistema sistema, Cliente existente) {
        super(dono, existente == null ? "Novo cliente" : "Editar cliente");
        this.sistema = sistema;
        this.editando = existente == null ? null : Copia.profunda(existente);

        lblDocumento.setFont(Tema.FONTE_PEQUENA_NEGRITO);
        lblDocumento.setForeground(Tema.TEXTO_SUAVE);
        JPanel docComRotulo = new JPanel(new java.awt.BorderLayout(0, 5));
        docComRotulo.setOpaque(false);
        docComRotulo.add(lblDocumento, java.awt.BorderLayout.NORTH);
        docComRotulo.add(tfDocumento, java.awt.BorderLayout.CENTER);

        Ui.Grade g = new Ui.Grade();
        g.adicionar("Tipo de cliente", cbTipo, 0, 0, 1);
        g.adicionar(null, docComRotulo, 1, 0, 1);
        g.adicionar("Nome / razão social *", tfNome, 0, 1, 2);
        g.adicionar("Telefone (com DDD)", tfTelefone, 0, 2, 1);
        g.adicionar("E-mail", tfEmail, 1, 2, 1);
        g.adicionar("Endereço", tfEndereco, 0, 3, 2);
        g.adicionar(null, lblDesconto, 0, 4, 2);

        cbTipo.addActionListener(e -> atualizarTipo());

        if (editando != null) {
            cbTipo.setSelectedItem(editando.getTipo());
            tfNome.setText(editando.getNome());
            tfDocumento.setText(editando.getDocumentoFormatado());
            tfTelefone.setText(editando.getTelefone());
            tfEmail.setText(editando.getEmail());
            tfEndereco.setText(editando.getEndereco());
        }
        atualizarTipo();

        montar(editando == null ? "Novo cliente" : "Editar cliente",
                "O CPF/CNPJ é validado pelos dígitos verificadores.", g, "Salvar cliente");
    }

    private void atualizarTipo() {
        TipoCliente t = (TipoCliente) cbTipo.getSelectedItem();
        lblDocumento.setText(t.isPessoaJuridica() ? "CNPJ *" : "CPF *");
        lblDesconto.setText("Desconto padrão sugerido nas vendas para este tipo: "
                + construmax.util.Formatador.percentual(t.getDescontoPadrao()));
    }

    @Override
    protected void salvar() throws NegocioException {
        Cliente c = editando != null ? editando : new Cliente();
        c.setTipo((TipoCliente) cbTipo.getSelectedItem());
        c.setNome(tfNome.getText());
        c.setDocumento(tfDocumento.getText());
        c.setTelefone(tfTelefone.getText());
        c.setEmail(tfEmail.getText());
        c.setEndereco(tfEndereco.getText());
        sistema.clientes.salvar(c);
    }
}
