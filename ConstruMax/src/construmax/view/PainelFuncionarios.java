package construmax.view;

import construmax.exception.NegocioException;
import construmax.model.Funcionario;
import construmax.model.Venda;
import construmax.service.Sistema;
import construmax.util.Formatador;

import java.util.List;

import javax.swing.JTable;

/** Tela de FUNCIONÁRIOS (apenas administrador): cadastro, perfis de acesso e situação. */
public class PainelFuncionarios extends PainelCrud<Funcionario> {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;

    public PainelFuncionarios(Sistema sistema) {
        super("Funcionários", "Quem pode entrar no sistema. O vendedor de cada venda sai na fatura.",
                "Novo funcionário", "Buscar nome, login ou CPF...");
        this.sistema = sistema;
        montar();
    }

    @Override
    protected String[] colunas() {
        return new String[]{"Nome", "Login", "Perfil", "CPF", "Telefone", "Situação", "Vendas"};
    }

    @Override
    protected void configurarTabela(JTable t) {
        Ui.larguras(t, 200, 100, 110, 130, 140, 80, 60);
    }

    @Override
    protected int[] colunasStatus() {
        return new int[]{5};
    }

    @Override
    protected Object[] linha(Funcionario f) {
        return new Object[]{f.getNome(), f.getLogin(), f.getPerfil().getDescricao(), f.getDocumentoFormatado(),
                Formatador.telefone(f.getTelefone()), f.isAtivo() ? "Ativo" : "Inativo", Valor.inteiro((long) vendasDe(f))};
    }

    private int vendasDe(Funcionario f) {
        int n = 0;
        for (Venda v : sistema.vendas.listar()) {
            if (f.getId().equals(v.getVendedorId())) {
                n++;
            }
        }
        return n;
    }

    @Override
    protected List<Funcionario> carregar(String termo) {
        return sistema.funcionarios.pesquisar(termo);
    }

    @Override
    protected void novo() {
        FuncionarioDialog d = new FuncionarioDialog(janela(), sistema, null);
        d.setVisible(true);
        if (d.foiConfirmado()) {
            atualizar();
        }
    }

    @Override
    protected void editar(Funcionario f) {
        FuncionarioDialog d = new FuncionarioDialog(janela(), sistema, f);
        d.setVisible(true);
        if (d.foiConfirmado()) {
            atualizar();
        }
    }

    @Override
    protected void excluir(Funcionario f) {
        if (!Mensagem.confirmar(this, "Excluir funcionário",
                "Deseja excluir \"" + f.getNome() + "\"?\nSe ele já fez vendas ou compras, use \"Editar\" e desative-o.", "Excluir")) {
            return;
        }
        try {
            sistema.funcionarios.excluir(f.getId());
            atualizar();
        } catch (NegocioException e) {
            Mensagem.erro(this, e.getMessage());
        }
    }

    @Override
    protected void consultar(Funcionario f) {
        StringBuilder sb = new StringBuilder();
        sb.append("Login: ").append(f.getLogin()).append('\n');
        sb.append("Perfil: ").append(f.getPerfil().getDescricao()).append('\n');
        sb.append("CPF: ").append(f.getDocumentoFormatado()).append('\n');
        sb.append("Telefone: ").append(f.getTelefone().isEmpty() ? "-" : Formatador.telefone(f.getTelefone())).append('\n');
        sb.append("E-mail: ").append(f.getEmail().isEmpty() ? "-" : f.getEmail()).append('\n');
        sb.append("Situação: ").append(f.isAtivo() ? "Ativo" : "Inativo").append("\n\n");
        sb.append("Vendas realizadas: ").append(vendasDe(f));
        Mensagem.info(this, f.getNome(), sb.toString());
    }
}
