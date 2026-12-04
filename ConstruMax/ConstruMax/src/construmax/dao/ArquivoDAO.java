package construmax.dao;

import construmax.exception.PersistenciaException;
import construmax.model.Entidade;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * DAO GENÉRICO (Data Access Object) que guarda uma lista de entidades em UM
 * arquivo, usando SERIALIZAÇÃO do Java (ObjectOutputStream / ObjectInputStream
 * do pacote java.io).
 *
 * Como funciona:
 *  1. Ao criar o DAO, o arquivo (se existir) é lido e a lista vai para a memória.
 *  2. Todas as consultas (listar, buscar) trabalham na lista em memória (rápido).
 *  3. Toda alteração (salvar, excluir) regrava o arquivo inteiro.
 *
 * Genéricos: "T extends Entidade" significa que serve para qualquer entidade
 * (Produto, Cliente, Venda...) sem repetir código. As subclasses
 * (ProdutoDAO, ClienteDAO...) só acrescentam consultas específicas.
 *
 * Os arquivos ficam na pasta "dados" (ou outra, definida pela propriedade de
 * sistema -Dconstrumax.dados=caminho).
 */
public abstract class ArquivoDAO<T extends Entidade> {

    /**
     * O que realmente é gravado no arquivo: a lista de objetos + o próximo id.
     * Guardar o contador junto evita reaproveitar ids de registros excluídos.
     */
    private static class Armazenamento<E> implements Serializable {
        private static final long serialVersionUID = 1L;
        private long proximoId = 1L;
        private ArrayList<E> registros = new ArrayList<>();
    }

    private final File arquivo;
    private final List<T> registros = new ArrayList<>();
    private long proximoId = 1L;

    protected ArquivoDAO(String nomeArquivo) throws PersistenciaException {
        File pasta = new File(System.getProperty("construmax.dados", "dados"));
        if (!pasta.exists() && !pasta.mkdirs()) {
            throw new PersistenciaException("Não foi possível criar a pasta de dados: " + pasta.getAbsolutePath());
        }
        this.arquivo = new File(pasta, nomeArquivo);
        carregar();
    }

    // ------------------------------------------------------------------
    // CRUD
    // ------------------------------------------------------------------

    /**
     * INSERE (se id == null) ou ATUALIZA (se id já existe) a entidade e grava o arquivo.
     * Retorna a própria entidade, já com o id preenchido.
     */
    public synchronized T salvar(T entidade) throws PersistenciaException {
        inserirOuAtualizar(entidade);
        gravar();
        return entidade;
    }

    /** Salva várias entidades com UMA única gravação em disco (mais eficiente). */
    public synchronized void salvarTodos(Collection<? extends T> entidades) throws PersistenciaException {
        for (T e : entidades) {
            inserirOuAtualizar(e);
        }
        gravar();
    }

    /** Remove pelo id. Retorna true se existia. */
    public synchronized boolean excluir(Long id) throws PersistenciaException {
        boolean removeu = registros.removeIf(e -> e.getId().equals(id));
        if (removeu) {
            gravar();
        }
        return removeu;
    }

    /** CONSULTA por id. Retorna null se não existir. */
    public synchronized T buscarPorId(Long id) {
        if (id == null) {
            return null;
        }
        for (T e : registros) {
            if (e.getId().equals(id)) {
                return e;
            }
        }
        return null;
    }

    /** LISTA todos (cópia da lista, para a tela não alterar a lista interna). */
    public synchronized List<T> listar() {
        return new ArrayList<>(registros);
    }

    public synchronized int contar() {
        return registros.size();
    }

    /** Id que será atribuído ao PRÓXIMO registro inserido (usado no número da fatura). */
    public synchronized long getProximoId() {
        return proximoId;
    }

    // ------------------------------------------------------------------
    // Internos
    // ------------------------------------------------------------------

    private void inserirOuAtualizar(T entidade) throws PersistenciaException {
        if (entidade.getId() == null) {
            entidade.setId(proximoId++);
            registros.add(entidade);
            return;
        }
        for (int i = 0; i < registros.size(); i++) {
            if (registros.get(i).getId().equals(entidade.getId())) {
                registros.set(i, entidade);
                return;
            }
        }
        throw new PersistenciaException("Registro com código " + entidade.getId() + " não encontrado para atualização.");
    }

    /** LÊ o arquivo (desserialização). Se não existir, começa vazio. */
    @SuppressWarnings("unchecked")
    private void carregar() throws PersistenciaException {
        if (!arquivo.exists()) {
            return;
        }
        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(new FileInputStream(arquivo)))) {
            Armazenamento<T> a = (Armazenamento<T>) in.readObject();
            registros.clear();
            registros.addAll(a.registros);
            proximoId = a.proximoId;
        } catch (IOException | ClassNotFoundException e) {
            throw new PersistenciaException("Falha ao ler o arquivo \"" + arquivo.getName() + "\": " + e.getMessage()
                    + "\nSe você alterou as classes do projeto, apague a pasta \"dados\" e execute novamente.", e);
        }
    }

    /**
     * GRAVA o arquivo (serialização). Técnica segura: escreve num arquivo
     * temporário e só depois troca pelo definitivo. Se o programa cair no meio
     * da gravação, o arquivo antigo continua intacto.
     */
    private void gravar() throws PersistenciaException {
        Armazenamento<T> a = new Armazenamento<>();
        a.proximoId = proximoId;
        a.registros = new ArrayList<>(registros);

        File temporario = new File(arquivo.getParentFile(), arquivo.getName() + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(temporario)))) {
            out.writeObject(a);
        } catch (IOException e) {
            throw new PersistenciaException("Falha ao gravar o arquivo \"" + arquivo.getName() + "\": " + e.getMessage(), e);
        }
        try {
            Files.move(temporario.toPath(), arquivo.toPath(),
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            try { // alguns sistemas de arquivos não suportam troca atômica
                Files.move(temporario.toPath(), arquivo.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e2) {
                throw new PersistenciaException("Falha ao finalizar a gravação de \"" + arquivo.getName() + "\": " + e2.getMessage(), e2);
            }
        }
    }
}
