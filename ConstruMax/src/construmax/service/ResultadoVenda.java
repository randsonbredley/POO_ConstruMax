package construmax.service;

import construmax.model.Venda;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * O que o VendaService devolve depois de registrar/atualizar uma venda:
 * a venda gravada + a lista de ALERTAS de estoque mínimo gerados por ela.
 * A tela (view) decide como mostrar os alertas ao usuário.
 */
public class ResultadoVenda {

    private final Venda venda;
    private final List<String> alertas;

    public ResultadoVenda(Venda venda, List<String> alertas) {
        this.venda = venda;
        this.alertas = new ArrayList<>(alertas);
    }

    public Venda getVenda() {
        return venda;
    }

    public List<String> getAlertas() {
        return Collections.unmodifiableList(alertas);
    }

    public boolean temAlertas() {
        return !alertas.isEmpty();
    }
}
