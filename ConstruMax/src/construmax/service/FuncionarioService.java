package construmax.service;

import construmax.dao.CompraDAO;
import construmax.dao.FuncionarioDAO;
import construmax.dao.VendaDAO;
import construmax.exception.NegocioException;
import construmax.exception.PersistenciaException;
import construmax.exception.RegistroNaoEncontradoException;
import construmax.exception.ValidacaoException;
import construmax.model.Funcionario;
import construmax.model.PerfilUsuario;
import construmax.util.Copia;
import construmax.util.Senha;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Regras de FUNCIONÁRIOS, LOGIN e SENHAS.
 *
 *  - Só administradores cadastram, editam e excluem funcionários.
 *  - Qualquer usuário logado pode trocar a PRÓPRIA senha.
 *  - Sempre existe pelo menos um administrador ativo.
 *  - Funcionário com vendas/compras não é excluído (desative-o: o histórico é preservado).
 *  - Senha definida por um administrador para OUTRA pessoa é temporária: a pessoa é
 *    obrigada a trocá-la no primeiro acesso.
 */
public class FuncionarioService {

    /** Acesso inicial, criado automaticamente na primeira execução (senha temporária). */
    public static final String LOGIN_PADRAO = "admin";
    public static final String SENHA_PADRAO = "admin123";

    private final FuncionarioDAO dao;
    private final VendaDAO vendaDAO;
    private final CompraDAO compraDAO;
    private final Sessao sessao;

    public FuncionarioService(FuncionarioDAO dao, VendaDAO vendaDAO, CompraDAO compraDAO, Sessao sessao) {
        this.dao = dao;
        this.vendaDAO = vendaDAO;
        this.compraDAO = compraDAO;
        this.sessao = sessao;
    }

    // ------------------------------------------------------------------
    // Primeiro acesso
    // ------------------------------------------------------------------

    /** Se não houver nenhum funcionário, cria o administrador inicial (admin / admin123). */
    public void garantirAdministradorPadrao() throws PersistenciaException {
        if (dao.contar() > 0) {
            return;
        }
        Funcionario a = new Funcionario();
        a.setNome("Administrador");
        a.setLogin(LOGIN_PADRAO);
        a.setPerfil(PerfilUsuario.ADMINISTRADOR);
        a.definirSenha(SENHA_PADRAO);
        a.setTrocarSenha(true); // obriga a trocar a senha no primeiro login
        dao.salvar(a);
    }

    /** true se algum administrador ainda usa a senha inicial (usado para mostrar a dica na tela de login). */
    public boolean administradorComSenhaInicial() {
        for (Funcionario f : dao.listar()) {
            if (f.isAdministrador() && f.isAtivo() && f.isTrocarSenha() && f.senhaConfere(SENHA_PADRAO)) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Login
    // ------------------------------------------------------------------

    /**
     * Confere login e senha. A mensagem de erro é a mesma para "login inexistente" e
     * "senha errada", para não revelar a um intruso quais logins existem.
     */
    public Funcionario autenticar(String login, String senha) throws NegocioException {
        if (login == null || login.trim().isEmpty() || senha == null || senha.isEmpty()) {
            throw new ValidacaoException("Informe o login e a senha.");
        }
        Funcionario f = dao.buscarPorLogin(login.trim().toLowerCase(Locale.ROOT));
        if (f == null || !f.senhaConfere(senha)) {
            throw new ValidacaoException("Login ou senha inválidos.");
        }
        if (!f.isAtivo()) {
            throw new ValidacaoException("Este funcionário está inativo. Procure o administrador.");
        }
        return f;
    }

    /** Troca a senha do usuário LOGADO (exige a senha atual). */
    public void trocarSenha(String senhaAtual, String novaSenha) throws NegocioException {
        Funcionario logado = sessao.exigirUsuario();
        Funcionario f = Copia.profunda(buscarPorId(logado.getId()));
        if (!f.senhaConfere(senhaAtual == null ? "" : senhaAtual)) {
            throw new ValidacaoException("A senha atual está incorreta.");
        }
        validarSenha(novaSenha);
        if (f.senhaConfere(novaSenha)) {
            throw new ValidacaoException("A nova senha deve ser diferente da atual.");
        }
        f.definirSenha(novaSenha);
        f.setTrocarSenha(false);
        dao.salvar(f);
        sessao.entrar(f); // mantém a sessão apontando para o registro atualizado
    }

    // ------------------------------------------------------------------
    // CRUD (somente administrador)
    // ------------------------------------------------------------------

    /**
     * Insere (id == null) ou modifica um funcionário.
     *
     * @param senhaNova obrigatória ao cadastrar; ao editar, vazia = manter a senha atual
     */
    public Funcionario salvar(Funcionario f, String senhaNova) throws NegocioException {
        Funcionario admin = sessao.exigirAdministrador();
        boolean novo = f.getId() == null;
        boolean temSenhaNova = senhaNova != null && !senhaNova.isEmpty();

        f.validar();

        Funcionario mesmoLogin = dao.buscarPorLogin(f.getLogin());
        if (mesmoLogin != null && !Objects.equals(mesmoLogin.getId(), f.getId())) {
            throw new ValidacaoException("Este login já está em uso por " + mesmoLogin.getNome() + ".");
        }
        Funcionario mesmoCpf = dao.buscarPorCpf(f.getCpf());
        if (mesmoCpf != null && !Objects.equals(mesmoCpf.getId(), f.getId())) {
            throw new ValidacaoException("Já existe um funcionário com este CPF: " + mesmoCpf.getNome() + ".");
        }
        if (novo && !temSenhaNova) {
            throw new ValidacaoException("Informe a senha inicial do funcionário.");
        }

        boolean editandoASiMesmo = !novo && Objects.equals(f.getId(), admin.getId());
        if (editandoASiMesmo && (!f.isAtivo() || !f.isAdministrador())) {
            throw new ValidacaoException("Você não pode desativar nem rebaixar o seu próprio usuário.");
        }
        if (!novo) {
            Funcionario antigo = buscarPorId(f.getId());
            boolean eraAdminAtivo = antigo.isAdministrador() && antigo.isAtivo();
            boolean continuaAdminAtivo = f.isAdministrador() && f.isAtivo();
            if (eraAdminAtivo && !continuaAdminAtivo && contarAdministradoresAtivos() <= 1) {
                throw new ValidacaoException("Deve existir pelo menos um administrador ativo.");
            }
        }

        if (temSenhaNova) {
            validarSenha(senhaNova);
            f.definirSenha(senhaNova);
            // senha escolhida pelo admin para OUTRA pessoa é temporária
            f.setTrocarSenha(!editandoASiMesmo);
        }

        Funcionario salvo = dao.salvar(f);
        if (editandoASiMesmo) {
            sessao.entrar(salvo);
        }
        return salvo;
    }

    /** Exclui um funcionário que nunca vendeu nem comprou (senão, desative-o). */
    public void excluir(Long id) throws NegocioException {
        Funcionario admin = sessao.exigirAdministrador();
        Funcionario f = buscarPorId(id);
        if (Objects.equals(f.getId(), admin.getId())) {
            throw new ValidacaoException("Você não pode excluir o seu próprio usuário.");
        }
        if (vendaDAO.existePorVendedor(id) || compraDAO.existePorResponsavel(id)) {
            throw new ValidacaoException("\"" + f.getNome() + "\" possui vendas ou compras registradas e não pode ser excluído.\n"
                    + "Edite o cadastro e desmarque \"ativo\": ele deixa de acessar o sistema e o histórico é preservado.");
        }
        if (f.isAdministrador() && f.isAtivo() && contarAdministradoresAtivos() <= 1) {
            throw new ValidacaoException("Deve existir pelo menos um administrador ativo.");
        }
        dao.excluir(id);
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    public Funcionario buscarPorId(Long id) throws RegistroNaoEncontradoException {
        Funcionario f = dao.buscarPorId(id);
        if (f == null) {
            throw new RegistroNaoEncontradoException("Funcionário não encontrado (código " + id + ").");
        }
        return f;
    }

    public List<Funcionario> listar() {
        List<Funcionario> lista = dao.listar();
        lista.sort(Comparator.comparing(f -> f.getNome().toLowerCase(Locale.ROOT)));
        return lista;
    }

    public List<Funcionario> pesquisar(String termo) {
        if (termo == null || termo.trim().isEmpty()) {
            return listar();
        }
        String t = termo.trim().toLowerCase(Locale.ROOT);
        List<Funcionario> resultado = new ArrayList<>();
        for (Funcionario f : listar()) {
            String texto = (f.getNome() + " " + f.getLogin() + " " + f.getCpf() + " " + f.getDocumentoFormatado()
                    + " " + f.getPerfil().getDescricao() + " " + (f.isAtivo() ? "ativo" : "inativo") + " " + f.getEmail())
                    .toLowerCase(Locale.ROOT);
            if (texto.contains(t)) {
                resultado.add(f);
            }
        }
        return resultado;
    }

    public int contar() {
        return dao.contar();
    }

    // ------------------------------------------------------------------

    private int contarAdministradoresAtivos() {
        int n = 0;
        for (Funcionario f : dao.listar()) {
            if (f.isAdministrador() && f.isAtivo()) {
                n++;
            }
        }
        return n;
    }

    private void validarSenha(String senha) throws ValidacaoException {
        if (senha == null || senha.length() < Senha.TAMANHO_MINIMO) {
            throw new ValidacaoException("A senha deve ter pelo menos " + Senha.TAMANHO_MINIMO + " caracteres.");
        }
    }
}
