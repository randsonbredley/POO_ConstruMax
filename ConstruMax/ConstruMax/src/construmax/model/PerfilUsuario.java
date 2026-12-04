package construmax.model;

/**
 * Perfil de acesso do funcionário.
 *  - ADMINISTRADOR: acesso total (cadastra funcionários, vê relatórios financeiros).
 *  - VENDEDOR: opera o dia a dia (vendas, compras, clientes, produtos, fornecedores).
 */
public enum PerfilUsuario {

    ADMINISTRADOR("Administrador"),
    VENDEDOR("Vendedor");

    private final String descricao;

    PerfilUsuario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
