package construmax.model;

/**
 * Unidades em que os produtos de construção são vendidos.
 * "fracionavel" indica se aceita quantidade quebrada:
 *  - Metro, kg, litro, m², m³ -> SIM (ex.: 2,5 m de fio; 0,5 m³ de areia)
 *  - Saco, caixa, lata, barra, unidade -> NÃO (só números inteiros)
 */
public enum UnidadeMedida {

    UNIDADE("un", "Unidade", false),
    SACO("sc", "Saco", false),
    CAIXA("cx", "Caixa", false),
    LATA("lata", "Lata", false),
    BARRA("barra", "Barra", false),
    KG("kg", "Quilograma", true),
    METRO("m", "Metro", true),
    METRO_QUADRADO("m²", "Metro quadrado", true),
    METRO_CUBICO("m³", "Metro cúbico", true),
    LITRO("L", "Litro", true);

    private final String sigla;
    private final String nome;
    private final boolean fracionavel;

    UnidadeMedida(String sigla, String nome, boolean fracionavel) {
        this.sigla = sigla;
        this.nome = nome;
        this.fracionavel = fracionavel;
    }

    public String getSigla() {
        return sigla;
    }

    public String getNome() {
        return nome;
    }

    public boolean isFracionavel() {
        return fracionavel;
    }

    @Override
    public String toString() {
        return nome + " (" + sigla + ")";
    }
}
