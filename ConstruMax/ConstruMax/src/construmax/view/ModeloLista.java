package construmax.view;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import javax.swing.table.AbstractTableModel;

/**
 * Modelo de tabela genérico (padrão MVC do Swing): guarda uma lista de objetos
 * (Produto, Cliente...) e uma função que converte cada objeto em uma linha de células.
 * Assim, cada tela só precisa dizer "quais colunas" e "como montar a linha".
 */
public class ModeloLista<T> extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private final String[] colunas;
    private final transient Function<T, Object[]> conversor;
    private List<T> itens = new ArrayList<>();
    private List<Object[]> linhas = new ArrayList<>();

    public ModeloLista(String[] colunas, Function<T, Object[]> conversor) {
        this.colunas = colunas;
        this.conversor = conversor;
    }

    /** Substitui o conteúdo e avisa a tabela para se redesenhar. */
    public void setItens(List<T> novos) {
        itens = new ArrayList<>(novos);
        linhas = new ArrayList<>();
        for (T t : itens) {
            linhas.add(conversor.apply(t));
        }
        fireTableDataChanged();
    }

    public T getItem(int linhaDoModelo) {
        return itens.get(linhaDoModelo);
    }

    public List<T> getItens() {
        return new ArrayList<>(itens);
    }

    @Override
    public int getRowCount() {
        return itens.size();
    }

    @Override
    public int getColumnCount() {
        return colunas.length;
    }

    @Override
    public String getColumnName(int c) {
        return colunas[c];
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        return linhas.get(linha)[coluna];
    }

    /** A classe da coluna define como a ordenação compara (Valor é Comparable). */
    @Override
    public Class<?> getColumnClass(int c) {
        for (Object[] l : linhas) {
            if (l[c] != null) {
                return l[c].getClass();
            }
        }
        return Object.class;
    }

    @Override
    public boolean isCellEditable(int l, int c) {
        return false;
    }
}
