package construmax.model;

import java.io.Serializable;

/**
 * Superclasse ABSTRATA de tudo que é gravado em arquivo (Produto, Cliente,
 * Fornecedor, Venda, Compra).
 *
 * - Implementa Serializable: é isso que permite gravar o objeto em arquivo com
 *   ObjectOutputStream (persistência por serialização do Java).
 * - Guarda o "id" (código único). Quem gera o id é a camada DAO ao inserir.
 */
public abstract class Entidade implements Serializable {

    /*
     * serialVersionUID identifica a "versão" da classe no arquivo. Se você alterar
     * os atributos de uma classe e quiser ler arquivos antigos, mantenha o mesmo
     * número; se mudar muito a estrutura, apague a pasta "dados".
     */
    private static final long serialVersionUID = 1L;

    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    /** Duas entidades são "iguais" se forem da mesma classe e tiverem o mesmo id. */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Entidade outra = (Entidade) o;
        return id != null && id.equals(outra.id);
    }

    @Override
    public int hashCode() {
        return id == null ? System.identityHashCode(this) : id.hashCode();
    }
}
