package construmax.service;

import construmax.exception.NegocioException;
import construmax.model.Cliente;
import construmax.model.Compra;
import construmax.model.Ferramenta;
import construmax.model.Fornecedor;
import construmax.model.Funcionario;
import construmax.model.FormaPagamento;
import construmax.model.ItemCompra;
import construmax.model.ItemVenda;
import construmax.model.MaterialBasico;
import construmax.model.MaterialHidraulicoEletrico;
import construmax.model.PerfilUsuario;
import construmax.model.Produto;
import construmax.model.Tinta;
import construmax.model.TipoCliente;
import construmax.model.UnidadeMedida;
import construmax.model.Venda;
import construmax.util.Validador;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Cria dados FICTÍCIOS para demonstração (só roda quando o sistema está vazio).
 * Usa os próprios serviços, então todas as regras (estoque, fatura, validações)
 * são aplicadas como se fossem operações reais.
 * CPFs/CNPJs são gerados com dígitos verificadores válidos, mas não pertencem a ninguém.
 */
public final class DadosExemplo {

    // Equipe usada nas vendas/compras de exemplo (alternam entre si, para a fatura mostrar vendedores diferentes)
    private static Funcionario[] vendedores;
    private static Funcionario[] compradores;
    private static int proximoVendedor;
    private static int proximoComprador;

    private DadosExemplo() {
    }

    public static boolean carregarSeVazio(Sistema s) throws NegocioException {
        if (s.produtos.contar() > 0 || s.clientes.contar() > 0) {
            return false;
        }
        LocalDate hoje = LocalDate.now();

        // ------------------------- Equipe -------------------------
        // A carga roda "como administrador" (só ele cadastra funcionários). A sessão é encerrada no fim.
        Funcionario admin = null;
        for (Funcionario f : s.funcionarios.listar()) {
            if (f.isAdministrador() && f.isAtivo()) {
                admin = f;
                break;
            }
        }
        if (admin == null) {
            throw new NegocioException("Não há administrador ativo para carregar os dados de exemplo.");
        }
        s.sessao.entrar(admin);
        Funcionario carla = funcionario(s, "Carla Souza", "carla", "555666777", "(81) 99555-0001", "carla@construmax.example.com");
        Funcionario pedro = funcionario(s, "Pedro Lima", "pedro", "666777888", "(81) 99666-0002", "pedro@construmax.example.com");
        vendedores = new Funcionario[]{carla, pedro};
        compradores = new Funcionario[]{admin, pedro};
        proximoVendedor = 0;
        proximoComprador = 0;

        // ------------------------- Fornecedores -------------------------
        Fornecedor f1 = fornecedor(s, "Cimentos Nordeste S.A.", "100200300001", "Carlos Menezes", "(81) 3200-1010", "vendas@cimentosne.example.com");
        Fornecedor f2 = fornecedor(s, "Tintas Colorama Distribuidora", "200300400001", "Ana Paula Lins", "(81) 3200-2020", "comercial@colorama.example.com");
        Fornecedor f3 = fornecedor(s, "Ferramentas Forte Ltda", "300400500001", "Roberto Dias", "(81) 3200-3030", "pedidos@forte.example.com");
        Fornecedor f4 = fornecedor(s, "Hidroelétrica Atacado", "400500600001", "Juliana Prado", "(81) 3200-4040", "atacado@hidroeletrica.example.com");

        // ------------------------- Clientes -------------------------
        Cliente c1 = cliente(s, "Marcos Antônio Silva", TipoCliente.PESSOA_FISICA, Validador.gerarCpf("111222333"), "(81) 99111-1111", "marcos@email.example.com", "Rua das Flores, 45");
        Cliente c2 = cliente(s, "José Pedreiro Reformas", TipoCliente.PROFISSIONAL, Validador.gerarCpf("222333444"), "(81) 99222-2222", "jose.reformas@email.example.com", "Rua do Sol, 210");
        Cliente c3 = cliente(s, "Construtora Alicerce Ltda", TipoCliente.CONSTRUTORA, Validador.gerarCnpj("500600700001"), "(81) 3400-5000", "compras@alicerce.example.com", "Av. das Obras, 1500");
        Cliente c4 = cliente(s, "Patrícia Gomes", TipoCliente.PESSOA_FISICA, Validador.gerarCpf("333444555"), "(81) 99333-3333", "patricia@email.example.com", "Travessa Azul, 12");
        Cliente c5 = cliente(s, "Eletricista Roberto Luz", TipoCliente.PROFISSIONAL, Validador.gerarCpf("444555666"), "(81) 99444-4444", "roberto.luz@email.example.com", "Rua Nova, 98");
        Cliente c6 = cliente(s, "Engenharia Pilar & Filhos", TipoCliente.CONSTRUTORA, Validador.gerarCnpj("600700800001"), "(81) 3400-6000", "obras@pilar.example.com", "Rod. BR-101, km 12");

        // ------------------------- Produtos -------------------------
        Produto cimento = mat(s, "Cimento CP II 50kg", "Votorantim", UnidadeMedida.SACO, "29.90", "38.90", "200", "40", "50", hoje.plusDays(150));
        Produto areia = mat(s, "Areia média lavada", "Areial Central", UnidadeMedida.METRO_CUBICO, "95.00", "140.00", "30", "8", "1500", null);
        Produto brita = mat(s, "Brita nº 1", "Pedreira Boa Vista", UnidadeMedida.METRO_CUBICO, "100.00", "150.00", "25", "8", "1400", null);
        Produto tijolo = mat(s, "Tijolo cerâmico 8 furos (milheiro)", "Cerâmica Santa Rita", UnidadeMedida.UNIDADE, "0.55", "0.95", "5000", "1000", "2.2", null);
        Produto argamassa = mat(s, "Argamassa AC-II 20kg", "Quartzolit", UnidadeMedida.SACO, "14.50", "21.90", "9", "20", "20", hoje.plusDays(20)); // estoque baixo + vence em breve
        Produto tintaBranca = tinta(s, "Tinta acrílica Branco Neve 18L", "Suvinil", "Branco Neve", "Fosco", "18", "11", "259.00", "369.00", "25", "5", hoje.plusDays(400));
        Produto tintaAzul = tinta(s, "Tinta acrílica Azul Mar 3,6L", "Coral", "Azul Mar", "Acetinado", "3.6", "12", "79.00", "119.90", "30", "8", hoje.plusDays(300));
        Produto tintaVelha = tinta(s, "Esmalte sintético Preto 900ml", "Sherwin", "Preto", "Brilhante", "0.9", "14", "29.00", "46.00", "6", "4", hoje.minusDays(15)); // vencida (não pode ser vendida)
        Produto furadeira = fer(s, "Furadeira de impacto 650W", "Bosch", "220V", 12, "219.00", "329.00", "15", "4");
        Produto martelo = fer(s, "Martelo de unha 27mm", "Tramontina", "Manual", 3, "24.00", "39.90", "40", "10");
        Produto trena = fer(s, "Trena 5m", "Stanley", "Manual", 6, "12.00", "22.90", "30", "8");
        Produto serra = fer(s, "Serra circular 7.1/4\" 1400W", "Makita", "220V", 12, "389.00", "579.00", "4", "3"); // vai gerar alerta nas vendas
        Produto tubo = hid(s, "Tubo PVC soldável 25mm (barra 6m)", "Tigre", "Hidráulica", "25 mm", "NBR 5648", UnidadeMedida.BARRA, "18.00", "29.90", "80", "20");
        Produto fio = hid(s, "Fio flexível 2,5mm² (rolo 100m)", "Sil", "Elétrica", "2,5 mm²", "NBR NM 247-3", UnidadeMedida.UNIDADE, "159.00", "239.00", "20", "5");
        Produto disjuntor = hid(s, "Disjuntor monopolar 32A", "Schneider", "Elétrica", "32 A", "NBR 5361", UnidadeMedida.UNIDADE, "9.50", "17.90", "60", "15");
        Produto caixa = hid(s, "Caixa d'água polietileno 1000L", "Fortlev", "Hidráulica", "1000 L", "", UnidadeMedida.UNIDADE, "349.00", "519.00", "10", "3");

        // ------------------------- Compras (histórico) -------------------------
        compra(s, f1, "NF-10231", hoje.minusDays(40), item(cimento, "100", "29.50"), item(areia, "10", "93.00"));
        compra(s, f2, "NF-44120", hoje.minusDays(33), item(tintaBranca, "10", "255.00"), item(tintaAzul, "20", "78.00"));
        compra(s, f3, "NF-77001", hoje.minusDays(12), item(furadeira, "6", "215.00"), item(martelo, "20", "23.50"));
        compra(s, f4, "NF-20987", hoje.minusDays(5), item(tubo, "40", "17.60"), item(disjuntor, "30", "9.30"));

        // ------------------------- Vendas (histórico, mês anterior e atual) -------------------------
        venda(s, c3, FormaPagamento.BOLETO, hoje.minusDays(34), true, "120.00", item(cimento, "60"), item(areia, "6"), item(brita, "4"));
        venda(s, c2, FormaPagamento.PIX, hoje.minusDays(30), false, "0", item(cimento, "12"), item(tijolo, "800"), item(trena, "2"));
        venda(s, c1, FormaPagamento.CARTAO_CREDITO, hoje.minusDays(26), false, "0", item(tintaBranca, "2"), item(tintaAzul, "3"));
        venda(s, c6, FormaPagamento.BOLETO, hoje.minusDays(21), true, "180.00", item(cimento, "45"), item(brita, "5"), item(caixa, "2"));
        venda(s, c5, FormaPagamento.PIX, hoje.minusDays(18), false, "0", item(fio, "6"), item(disjuntor, "20"), item(trena, "1"));
        venda(s, c4, FormaPagamento.CARTAO_DEBITO, hoje.minusDays(14), false, "0", item(martelo, "2"), item(tubo, "5"));
        venda(s, c3, FormaPagamento.BOLETO, hoje.minusDays(10), true, "150.00", item(cimento, "50"), item(tijolo, "2500"), item(argamassa, "5"));
        venda(s, c2, FormaPagamento.DINHEIRO, hoje.minusDays(7), false, "0", item(cimento, "10"), item(argamassa, "4"), item(martelo, "3"));
        venda(s, c1, FormaPagamento.PIX, hoje.minusDays(4), false, "0", item(furadeira, "1"), item(tintaAzul, "2"));
        venda(s, c5, FormaPagamento.CARTAO_CREDITO, hoje.minusDays(2), false, "0", item(fio, "4"), item(disjuntor, "15"), item(furadeira, "1"));
        venda(s, c6, FormaPagamento.PIX, hoje.minusDays(1), true, "90.00", item(serra, "2"), item(furadeira, "3"), item(tubo, "30"));
        venda(s, c2, FormaPagamento.PIX, hoje, false, "0", item(serra, "1"), item(cimento, "8"), item(trena, "3"));

        s.sessao.sair();
        return true;
    }

    // ----------------------------------------------------------------------
    // Auxiliares curtos para deixar a carga de dados legível
    // ----------------------------------------------------------------------

    /** Cria um vendedor de exemplo (senha "vendas123", sem obrigar a troca no primeiro acesso). */
    private static Funcionario funcionario(Sistema s, String nome, String login, String cpfBase, String tel, String email) throws NegocioException {
        Funcionario f = new Funcionario();
        f.setNome(nome);
        f.setLogin(login);
        f.setCpf(Validador.gerarCpf(cpfBase));
        f.setTelefone(tel);
        f.setEmail(email);
        f.setPerfil(PerfilUsuario.VENDEDOR);
        f = s.funcionarios.salvar(f, "vendas123");
        f.setTrocarSenha(false);
        return s.funcionarios.salvar(f, "");
    }

    private static Fornecedor fornecedor(Sistema s, String nome, String base12, String contato, String tel, String email) throws NegocioException {
        Fornecedor f = new Fornecedor();
        f.setNome(nome);
        f.setCnpj(Validador.gerarCnpj(base12));
        f.setContato(contato);
        f.setTelefone(tel);
        f.setEmail(email);
        f.setEndereco("Distrito Industrial, Lote " + base12.substring(0, 2));
        return s.fornecedores.salvar(f);
    }

    private static Cliente cliente(Sistema s, String nome, TipoCliente tipo, String doc, String tel, String email, String end) throws NegocioException {
        Cliente c = new Cliente();
        c.setNome(nome);
        c.setTipo(tipo);
        c.setDocumento(doc);
        c.setTelefone(tel);
        c.setEmail(email);
        c.setEndereco(end);
        return s.clientes.salvar(c);
    }

    private static void base(Produto p, String nome, String marca, UnidadeMedida un, String custo, String venda, String estoque, String minimo) {
        p.setNome(nome);
        p.setMarca(marca);
        p.setUnidade(un);
        p.setPrecoCusto(new BigDecimal(custo));
        p.setPrecoVenda(new BigDecimal(venda));
        p.setEstoqueAtual(new BigDecimal(estoque));
        p.setEstoqueMinimo(new BigDecimal(minimo));
    }

    private static Produto mat(Sistema s, String nome, String marca, UnidadeMedida un, String custo, String venda,
                               String estoque, String minimo, String pesoKg, LocalDate validade) throws NegocioException {
        MaterialBasico p = new MaterialBasico();
        base(p, nome, marca, un, custo, venda, estoque, minimo);
        p.setPesoUnidadeKg(new BigDecimal(pesoKg));
        p.setValidade(validade);
        return s.produtos.salvar(p);
    }

    private static Produto tinta(Sistema s, String nome, String marca, String cor, String acab, String litros, String rend,
                                 String custo, String venda, String estoque, String minimo, LocalDate validade) throws NegocioException {
        Tinta p = new Tinta();
        base(p, nome, marca, UnidadeMedida.LATA, custo, venda, estoque, minimo);
        p.setCor(cor);
        p.setAcabamento(acab);
        p.setVolumeLitros(new BigDecimal(litros));
        p.setRendimentoM2PorLitro(new BigDecimal(rend));
        p.setValidade(validade);
        return s.produtos.salvar(p);
    }

    private static Produto fer(Sistema s, String nome, String marca, String volt, int garantia,
                               String custo, String venda, String estoque, String minimo) throws NegocioException {
        Ferramenta p = new Ferramenta();
        base(p, nome, marca, UnidadeMedida.UNIDADE, custo, venda, estoque, minimo);
        p.setVoltagem(volt);
        p.setGarantiaMeses(garantia);
        return s.produtos.salvar(p);
    }

    private static Produto hid(Sistema s, String nome, String marca, String linha, String espec, String norma, UnidadeMedida un,
                               String custo, String venda, String estoque, String minimo) throws NegocioException {
        MaterialHidraulicoEletrico p = new MaterialHidraulicoEletrico();
        base(p, nome, marca, un, custo, venda, estoque, minimo);
        p.setLinha(linha);
        p.setEspecificacao(espec);
        p.setNormaTecnica(norma);
        return s.produtos.salvar(p);
    }

    /** Item de venda: o produto é recarregado do serviço para ter id e estoque atualizados. */
    private static ItemVenda item(Produto p, String qtd) throws NegocioException {
        return new ItemVenda(p, new BigDecimal(qtd));
    }

    private static ItemCompra item(Produto p, String qtd, String custo) {
        return new ItemCompra(p, new BigDecimal(qtd), new BigDecimal(custo));
    }

    private static void compra(Sistema s, Fornecedor f, String nf, LocalDate data, ItemCompra... itens) throws NegocioException {
        Compra c = new Compra();
        c.setFornecedorId(f.getId());
        c.setNumeroNotaFiscal(nf);
        c.setData(data.atTime(LocalTime.of(9, 30)));
        c.setItens(java.util.Arrays.asList(itens));
        s.sessao.entrar(compradores[proximoComprador++ % compradores.length]);
        s.compras.registrar(c);
    }

    private static void venda(Sistema s, Cliente cli, FormaPagamento fp, LocalDate data, boolean entrega, String frete,
                              ItemVenda... itens) throws NegocioException {
        Venda v = new Venda();
        v.setClienteId(cli.getId());
        v.setFormaPagamento(fp);
        v.setData(data.atTime(LocalTime.of(14, 15)));
        v.setDescontoPercentual(cli.getDescontoPadrao());
        v.setEntrega(entrega);
        v.setFrete(new BigDecimal(frete));
        v.setItens(java.util.Arrays.asList(itens));
        s.sessao.entrar(vendedores[proximoVendedor++ % vendedores.length]);
        s.vendas.registrar(v);
    }
}
