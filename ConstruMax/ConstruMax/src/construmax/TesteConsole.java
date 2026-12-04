package construmax;

import construmax.exception.AcessoNegadoException;
import construmax.exception.EstoqueInsuficienteException;
import construmax.exception.NegocioException;
import construmax.model.Cliente;
import construmax.model.Funcionario;
import construmax.model.PerfilUsuario;
import construmax.model.ItemVenda;
import construmax.model.Produto;
import construmax.model.Venda;
import construmax.service.DadosExemplo;
import construmax.service.RelatorioService;
import construmax.service.ResultadoVenda;
import construmax.service.Sistema;
import construmax.util.Copia;
import construmax.util.Formatador;
import construmax.util.Validador;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Collections;

/**
 * Teste automático SEM interface gráfica: exercita as regras de negócio e a
 * persistência. Execute com:  java -cp out construmax.TesteConsole
 * (usa a pasta temporária "dados_teste", então não mexe nos seus dados reais).
 */
public class TesteConsole {

    private static int ok = 0;
    private static int falhas = 0;

    public static void main(String[] args) throws Exception {
        System.setProperty("construmax.dados", "dados_teste");
        System.setProperty("construmax.faturas", "dados_teste/faturas");
        apagar(new java.io.File("dados_teste"));

        Sistema s = new Sistema();
        verificar("carga de exemplo executada", DadosExemplo.carregarSeVazio(s));
        verificar("produtos criados (16)", s.produtos.contar() == 16);
        verificar("clientes criados (6)", s.clientes.contar() == 6);

        // --- Login, senhas e permissões ---
        Funcionario admin = s.funcionarios.autenticar("admin", "admin123");
        verificar("administrador padrão criado (admin / admin123)", admin.isAdministrador() && admin.isTrocarSenha());
        verificar("senha NÃO é guardada em texto (só sal + hash)", admin.temSenha() && !admin.toString().contains("admin123"));
        try {
            s.funcionarios.autenticar("admin", "errada");
            verificar("senha errada deveria ser recusada", false);
        } catch (NegocioException e) {
            verificar("senha errada recusada: " + e.getMessage(), true);
        }
        try {
            s.funcionarios.autenticar("fantasma", "qualquer");
            verificar("login inexistente deveria ser recusado", false);
        } catch (NegocioException e) {
            verificar("login inexistente dá a MESMA mensagem (não revela quais logins existem)", e.getMessage().equals("Login ou senha inválidos."));
        }
        try {
            s.vendas.registrar(new Venda());
            verificar("venda sem login deveria ser recusada", false);
        } catch (AcessoNegadoException e) {
            verificar("venda sem login recusada: " + e.getMessage(), true);
        }
        Funcionario carla = s.funcionarios.autenticar("carla", "vendas123");
        s.sessao.entrar(carla);
        verificar("vendedor logado (Carla Souza)", !carla.isAdministrador());
        try {
            s.funcionarios.salvar(new Funcionario(), "abc123");
            verificar("vendedor cadastrando funcionário deveria ser recusado", false);
        } catch (AcessoNegadoException e) {
            verificar("vendedor NÃO cadastra funcionário: " + e.getMessage(), true);
        }
        boolean todasComVendedor = true;
        for (Venda vd : s.vendas.listar()) {
            todasComVendedor &= !vd.getVendedorNome().equals("-");
        }
        verificar("todas as 12 vendas de exemplo têm vendedor gravado", todasComVendedor);

        // --- Persistência: um 2º Sistema lê os mesmos arquivos ---
        Sistema s2 = new Sistema();
        verificar("persistência: produtos relidos do arquivo", s2.produtos.contar() == 16);
        verificar("persistência: vendas relidas do arquivo", s2.vendas.listar().size() == 12);

        // --- Estoque mínimo / alerta ---
        Produto serra = achar(s, "Serra circular");
        verificar("serra: estoque 4 + 0 - 3 vendidas = 1 (abaixo do mínimo 3)", serra.getEstoqueAtual().compareTo(BigDecimal.ONE) == 0 && serra.isEstoqueBaixo());

        Cliente cli = s.clientes.listar().get(0);
        Produto martelo = achar(s, "Martelo");
        BigDecimal antes = martelo.getEstoqueAtual();
        Venda v = new Venda();
        v.setClienteId(cli.getId());
        v.setItens(Collections.singletonList(new ItemVenda(martelo, antes.subtract(new BigDecimal("5")))));
        ResultadoVenda r = s.vendas.registrar(v);
        verificar("venda deixou martelo abaixo do mínimo -> ALERTA emitido", r.temAlertas());
        System.out.println("   alerta: " + r.getAlertas().get(0));
        verificar("fatura emitida", r.getVenda().getFatura().getNumero().startsWith("FAT-"));
        verificar("vendedor gravado na venda = usuário logado (" + r.getVenda().getVendedorNome() + ")",
                "Carla Souza".equals(r.getVenda().getVendedorNome()) && carla.getId().equals(r.getVenda().getVendedorId()));
        verificar("FATURA mostra o vendedor", s.faturas.gerarTexto(r.getVenda()).contains("VENDEDOR : Carla Souza"));

        // --- Estoque insuficiente: nada pode ser alterado ---
        Produto cimento = achar(s, "Cimento");
        BigDecimal estCimento = cimento.getEstoqueAtual();
        Venda grande = new Venda();
        grande.setClienteId(cli.getId());
        grande.setItens(Collections.singletonList(new ItemVenda(cimento, estCimento.add(BigDecimal.ONE))));
        try {
            s.vendas.registrar(grande);
            verificar("venda sem estoque deveria falhar", false);
        } catch (EstoqueInsuficienteException e) {
            verificar("venda sem estoque recusada: " + e.getMessage(), true);
        }
        verificar("estoque do cimento não mudou após venda recusada", achar(s, "Cimento").getEstoqueAtual().compareTo(estCimento) == 0);

        // --- Produto vencido não vende ---
        Produto vencida = achar(s, "Esmalte");
        Venda vv = new Venda();
        vv.setClienteId(cli.getId());
        vv.setItens(Collections.singletonList(new ItemVenda(vencida, BigDecimal.ONE)));
        try {
            s.vendas.registrar(vv);
            verificar("produto vencido deveria ser recusado", false);
        } catch (NegocioException e) {
            verificar("produto vencido recusado: " + e.getMessage(), true);
        }

        // --- Excluir venda devolve estoque ---
        BigDecimal estMartelo = achar(s, "Martelo").getEstoqueAtual();
        s.vendas.excluir(r.getVenda().getId());
        verificar("excluir venda devolveu estoque ao martelo", achar(s, "Martelo").getEstoqueAtual().compareTo(estMartelo.add(antes.subtract(new BigDecimal("5")))) == 0);

        // --- Integridade: produto vendido não pode ser excluído ---
        try {
            s.produtos.excluir(cimento.getId());
            verificar("produto com histórico não deveria ser excluído", false);
        } catch (NegocioException e) {
            verificar("exclusão de produto com histórico recusada", true);
        }

        // --- Validações ---
        Cliente invalido = new Cliente();
        invalido.setNome("Fulano de Tal");
        invalido.setDocumento("123.456.789-00");
        try {
            s.clientes.salvar(invalido);
            verificar("CPF inválido deveria ser recusado", false);
        } catch (NegocioException e) {
            verificar("CPF inválido recusado: " + e.getMessage(), true);
        }

        // --- Administração de funcionários ---
        s.sessao.entrar(s.funcionarios.autenticar("admin", "admin123"));
        try {
            s.funcionarios.excluir(admin.getId());
            verificar("excluir o próprio usuário deveria ser recusado", false);
        } catch (NegocioException e) {
            verificar("admin não exclui a si mesmo: " + e.getMessage(), true);
        }
        try {
            s.funcionarios.excluir(carla.getId());
            verificar("excluir funcionário com vendas deveria ser recusado", false);
        } catch (NegocioException e) {
            verificar("funcionário com vendas não é excluído (deve-se desativar)", true);
        }
        Funcionario novo = new Funcionario();
        novo.setNome("Funcionario Teste");
        novo.setLogin("Teste.Func");
        novo.setCpf(Validador.gerarCpf("777888999"));
        novo.setPerfil(PerfilUsuario.VENDEDOR);
        novo = s.funcionarios.salvar(novo, "abc123");
        verificar("admin cadastra funcionário (login guardado em minúsculas: " + novo.getLogin() + ")", novo.getLogin().equals("teste.func") && novo.isTrocarSenha());
        Funcionario duplicado = new Funcionario();
        duplicado.setNome("Outro Nome");
        duplicado.setLogin("teste.func");
        duplicado.setCpf(Validador.gerarCpf("888999000"));
        try {
            s.funcionarios.salvar(duplicado, "abc123");
            verificar("login duplicado deveria ser recusado", false);
        } catch (NegocioException e) {
            verificar("login duplicado recusado: " + e.getMessage(), true);
        }
        s.sessao.entrar(s.funcionarios.autenticar("teste.func", "abc123"));
        s.funcionarios.trocarSenha("abc123", "NovaSenha9");
        verificar("troca da própria senha: nova funciona e a antiga não", s.funcionarios.autenticar("teste.func", "NovaSenha9") != null && !s.funcionarios.autenticar("teste.func", "NovaSenha9").isTrocarSenha());
        try {
            s.funcionarios.autenticar("teste.func", "abc123");
            verificar("senha antiga deveria falhar", false);
        } catch (NegocioException e) {
            verificar("senha antiga recusada após a troca", true);
        }
        s.sessao.entrar(s.funcionarios.autenticar("admin", "admin123"));
        Funcionario inativar = Copia.profunda(s.funcionarios.buscarPorId(novo.getId()));
        inativar.setAtivo(false);
        s.funcionarios.salvar(inativar, "");
        try {
            s.funcionarios.autenticar("teste.func", "NovaSenha9");
            verificar("funcionário inativo deveria ser recusado", false);
        } catch (NegocioException e) {
            verificar("funcionário inativo não entra: " + e.getMessage(), true);
        }
        s.funcionarios.excluir(novo.getId());
        verificar("funcionário sem histórico pode ser excluído", s.funcionarios.listar().size() == 3);

        // --- Relatórios ---
        YearMonth mesAtual = YearMonth.now();
        RelatorioService rel = s.relatorios;
        RelatorioService.Resumo res = rel.resumo(null);
        verificar("resumo geral: total de vendas > 0", res.totalVendas.signum() > 0);
        System.out.println("   total geral vendido: " + Formatador.moeda(res.totalVendas) + " | lucro bruto: " + Formatador.moeda(res.lucroBruto));
        verificar("ranking de produtos não vazio", !rel.rankingProdutos(null).isEmpty());
        System.out.println("   produto mais vendido: " + rel.rankingProdutos(null).get(0).getRotulo());
        java.util.List<RelatorioService.LinhaRanking> rp = rel.rankingProdutos(null);
        System.out.println("   produto menos vendido: " + rp.get(rp.size() - 1).getRotulo());
        System.out.println("   melhor cliente: " + rel.rankingClientes(null).get(0).getRotulo());
        System.out.println("   melhor dia: " + rel.melhorDia(null).getRotulo());
        verificar("relatório do mês atual executa", rel.resumo(mesAtual) != null);
        verificar("ranking por vendedor tem pelo menos 2 vendedores", rel.vendasPorVendedor(null).size() >= 2);
        System.out.println("   melhor vendedor: " + rel.vendasPorVendedor(null).get(0).getRotulo());

        // --- Fatura em arquivo ---
        java.io.File f = s.faturas.salvarArquivo(s.vendas.listar().get(0));
        verificar("fatura gravada em arquivo .txt", f.exists() && f.length() > 100);
        System.out.println(s.faturas.gerarTexto(s.vendas.listar().get(0)));

        System.out.println("\nRESULTADO: " + ok + " verificações OK, " + falhas + " falhas.");
        apagar(new java.io.File("dados_teste"));
        System.exit(falhas == 0 ? 0 : 1);
    }

    private static Produto achar(Sistema s, String trecho) {
        for (Produto p : s.produtos.listar()) {
            if (p.getNome().contains(trecho)) {
                return p;
            }
        }
        throw new IllegalStateException("Produto não encontrado: " + trecho);
    }

    private static void verificar(String descricao, boolean condicao) {
        if (condicao) {
            ok++;
            System.out.println("[OK]    " + descricao);
        } else {
            falhas++;
            System.out.println("[FALHA] " + descricao);
        }
    }

    private static void apagar(java.io.File f) {
        if (f.isDirectory()) {
            java.io.File[] filhos = f.listFiles();
            if (filhos != null) {
                for (java.io.File c : filhos) {
                    apagar(c);
                }
            }
        }
        f.delete();
    }
}
