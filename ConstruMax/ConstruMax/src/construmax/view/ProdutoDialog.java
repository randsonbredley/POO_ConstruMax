package construmax.view;

import construmax.exception.NegocioException;
import construmax.model.Ferramenta;
import construmax.model.MaterialBasico;
import construmax.model.MaterialHidraulicoEletrico;
import construmax.model.Produto;
import construmax.model.Tinta;
import construmax.model.TipoProduto;
import construmax.model.UnidadeMedida;
import construmax.service.Sistema;
import construmax.util.Copia;
import construmax.util.Formatador;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Window;
import java.math.BigDecimal;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * Janela de cadastro/edição de produto.
 * Os campos da parte de baixo MUDAM conforme o tipo escolhido (CardLayout), porque cada
 * tipo é uma subclasse de Produto com atributos próprios (polimorfismo na interface).
 */
public class ProdutoDialog extends DialogoBase {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Produto editando; // cópia do produto em edição (null = novo)

    // ---- campos comuns ----
    private final JComboBox<TipoProduto> cbTipo = Ui.combo(TipoProduto.values());
    private final JTextField tfNome = Ui.campo();
    private final JTextField tfMarca = Ui.campo();
    private final JComboBox<UnidadeMedida> cbUnidade = Ui.combo(UnidadeMedida.values());
    private final JTextField tfCusto = Ui.campo();
    private final JTextField tfVenda = Ui.campo();
    private final JTextField tfEstoque = Ui.campo();
    private final JTextField tfMinimo = Ui.campo();

    // ---- Material básico ----
    private final JTextField tfPeso = Ui.campo();
    private final JTextField tfValidadeMat = Ui.campo();
    // ---- Tinta ----
    private final JTextField tfCor = Ui.campo();
    private final JComboBox<String> cbAcabamento = Ui.combo(new String[]{"Fosco", "Acetinado", "Semibrilho", "Brilhante"});
    private final JTextField tfVolume = Ui.campo();
    private final JTextField tfRendimento = Ui.campo();
    private final JTextField tfValidadeTinta = Ui.campo();
    // ---- Ferramenta ----
    private final JComboBox<String> cbVoltagem = Ui.combo(new String[]{"Manual", "110V", "220V", "Bivolt", "Bateria"});
    private final JTextField tfGarantia = Ui.campo();
    // ---- Hidráulica / Elétrica ----
    private final JComboBox<String> cbLinha = Ui.combo(new String[]{"Hidráulica", "Elétrica"});
    private final JTextField tfEspecificacao = Ui.campo();
    private final JTextField tfNorma = Ui.campo();

    private final CardLayout cartas = new CardLayout();
    private final JPanel painelEspecifico = new JPanel(cartas);

    public ProdutoDialog(Window dono, Sistema sistema, Produto existente) {
        super(dono, existente == null ? "Novo produto" : "Editar produto");
        this.sistema = sistema;
        this.editando = existente == null ? null : Copia.profunda(existente);

        cbVoltagem.setEditable(true);
        cbVoltagem.setBorder(BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(Tema.BORDA_CAMPO, 1, true), BorderFactory.createEmptyBorder(2, 2, 2, 0)));

        // ---- parte comum ----
        Ui.Grade comum = new Ui.Grade();
        comum.adicionar("Categoria do produto", cbTipo, 0, 0, 2);
        comum.adicionar("Nome do produto *", tfNome, 0, 1, 2);
        comum.adicionar("Marca / fabricante", tfMarca, 0, 2, 1);
        comum.adicionar("Unidade de venda *", cbUnidade, 1, 2, 1);
        comum.adicionar("Preço de custo (R$) *  ex.: 29,90", tfCusto, 0, 3, 1);
        comum.adicionar("Preço de venda (R$) *  ex.: 38,90", tfVenda, 1, 3, 1);
        comum.adicionar("Estoque atual", tfEstoque, 0, 4, 1);
        comum.adicionar("Estoque mínimo (gera alerta)", tfMinimo, 1, 4, 1);

        // ---- partes específicas de cada tipo ----
        Ui.Grade mat = new Ui.Grade();
        mat.adicionar("Peso por unidade (kg)  ex.: 50", tfPeso, 0, 0, 1);
        mat.adicionar("Validade (dd/mm/aaaa) - opcional", tfValidadeMat, 1, 0, 1);

        Ui.Grade tin = new Ui.Grade();
        tin.adicionar("Cor *", tfCor, 0, 0, 1);
        tin.adicionar("Acabamento", cbAcabamento, 1, 0, 1);
        tin.adicionar("Volume da embalagem (L) *  ex.: 3,6", tfVolume, 0, 1, 1);
        tin.adicionar("Rendimento (m² por litro) *", tfRendimento, 1, 1, 1);
        tin.adicionar("Validade (dd/mm/aaaa)", tfValidadeTinta, 0, 2, 2);

        Ui.Grade fer = new Ui.Grade();
        fer.adicionar("Voltagem / alimentação *", cbVoltagem, 0, 0, 1);
        fer.adicionar("Garantia (meses)", tfGarantia, 1, 0, 1);

        Ui.Grade hid = new Ui.Grade();
        hid.adicionar("Linha *", cbLinha, 0, 0, 1);
        hid.adicionar("Especificação *  ex.: 25 mm, 2,5 mm², 32 A", tfEspecificacao, 1, 0, 1);
        hid.adicionar("Norma técnica (ABNT) - opcional", tfNorma, 0, 1, 2);

        painelEspecifico.setOpaque(false);
        // cada grade é colocada no TOPO do seu cartão (senão o GridBagLayout a centraliza na vertical)
        painelEspecifico.add(noTopo(mat), TipoProduto.MATERIAL_BASICO.name());
        painelEspecifico.add(noTopo(tin), TipoProduto.TINTA.name());
        painelEspecifico.add(noTopo(fer), TipoProduto.FERRAMENTA.name());
        painelEspecifico.add(noTopo(hid), TipoProduto.HIDRAULICA_ELETRICA.name());

        JPanel divisor = new JPanel(new BorderLayout());
        divisor.setOpaque(false);
        divisor.setBorder(BorderFactory.createEmptyBorder(8, 6, 0, 6));
        divisor.add(Ui.secao("Dados específicos da categoria"), BorderLayout.NORTH);

        JPanel conteudo = new JPanel(new BorderLayout());
        conteudo.setOpaque(false);
        conteudo.add(comum, BorderLayout.NORTH);
        JPanel baixo = new JPanel(new BorderLayout());
        baixo.setOpaque(false);
        baixo.add(divisor, BorderLayout.NORTH);
        baixo.add(painelEspecifico, BorderLayout.CENTER);
        conteudo.add(baixo, BorderLayout.CENTER);

        // troca de tipo: mostra os campos certos e sugere a unidade mais comum
        cbTipo.addActionListener(e -> {
            TipoProduto t = (TipoProduto) cbTipo.getSelectedItem();
            cartas.show(painelEspecifico, t.name());
            if (editando == null) {
                cbUnidade.setSelectedItem(unidadeSugerida(t));
            }
        });

        if (editando != null) {
            preencher(editando);
            cbTipo.setEnabled(false); // o tipo de um produto existente não muda
        } else {
            cbTipo.setSelectedIndex(0);
            cbUnidade.setSelectedItem(UnidadeMedida.SACO);
            tfEstoque.setText("0");
            tfMinimo.setText("0");
            tfGarantia.setText("0");
        }
        cartas.show(painelEspecifico, ((TipoProduto) cbTipo.getSelectedItem()).name());

        montar(editando == null ? "Novo produto" : "Editar produto",
                editando == null ? "Escolha a categoria e preencha os dados. Campos com * são obrigatórios."
                        : "Código " + editando.getCodigo() + " - altere os dados e salve.",
                conteudo, "Salvar produto");
    }

    private static JPanel noTopo(JPanel grade) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(grade, BorderLayout.NORTH);
        return p;
    }

    private static UnidadeMedida unidadeSugerida(TipoProduto t) {
        switch (t) {
            case TINTA:
                return UnidadeMedida.LATA;
            case MATERIAL_BASICO:
                return UnidadeMedida.SACO;
            default:
                return UnidadeMedida.UNIDADE;
        }
    }

    /** Joga os dados do objeto nos campos da tela. */
    private void preencher(Produto p) {
        cbTipo.setSelectedItem(p.getTipo());
        tfNome.setText(p.getNome());
        tfMarca.setText(p.getMarca());
        cbUnidade.setSelectedItem(p.getUnidade());
        tfCusto.setText(decimal(p.getPrecoCusto(), 2));
        tfVenda.setText(decimal(p.getPrecoVenda(), 2));
        tfEstoque.setText(decimal(p.getEstoqueAtual(), 3));
        tfMinimo.setText(decimal(p.getEstoqueMinimo(), 3));

        if (p instanceof MaterialBasico) {
            MaterialBasico m = (MaterialBasico) p;
            tfPeso.setText(decimal(m.getPesoUnidadeKg(), 3));
            tfValidadeMat.setText(Formatador.data(m.getValidade()));
        } else if (p instanceof Tinta) {
            Tinta t = (Tinta) p;
            tfCor.setText(t.getCor());
            cbAcabamento.setSelectedItem(t.getAcabamento());
            tfVolume.setText(decimal(t.getVolumeLitros(), 3));
            tfRendimento.setText(decimal(t.getRendimentoM2PorLitro(), 3));
            tfValidadeTinta.setText(Formatador.data(t.getValidade()));
        } else if (p instanceof Ferramenta) {
            Ferramenta f = (Ferramenta) p;
            cbVoltagem.setSelectedItem(f.getVoltagem());
            tfGarantia.setText(String.valueOf(f.getGarantiaMeses()));
        } else if (p instanceof MaterialHidraulicoEletrico) {
            MaterialHidraulicoEletrico h = (MaterialHidraulicoEletrico) p;
            cbLinha.setSelectedItem(h.getLinha());
            tfEspecificacao.setText(h.getEspecificacao());
            tfNorma.setText(h.getNormaTecnica());
        }
    }

    /** BigDecimal -> texto brasileiro sem separador de milhar e sem zeros inúteis (ex.: "38,9"). */
    private static String decimal(BigDecimal v, int casas) {
        if (v == null) {
            return "";
        }
        String s = v.setScale(casas, java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
        if (s.contains(".")) {
            s = s.replace('.', ',');
        }
        // preços ficam com 2 casas ("38,90"), para parecer dinheiro
        if (casas == 2) {
            return v.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString().replace('.', ',');
        }
        return s;
    }

    @Override
    protected void salvar() throws NegocioException {
        TipoProduto tipo = (TipoProduto) cbTipo.getSelectedItem();
        Produto p = editando != null ? editando : criar(tipo);

        // ---- parte comum ----
        p.setNome(tfNome.getText());
        p.setMarca(tfMarca.getText());
        p.setUnidade((UnidadeMedida) cbUnidade.getSelectedItem());
        p.setPrecoCusto(Formatador.lerDecimal(tfCusto.getText(), "Preço de custo"));
        p.setPrecoVenda(Formatador.lerDecimal(tfVenda.getText(), "Preço de venda"));
        p.setEstoqueAtual(Formatador.lerDecimalOuZero(tfEstoque.getText(), "Estoque atual"));
        p.setEstoqueMinimo(Formatador.lerDecimalOuZero(tfMinimo.getText(), "Estoque mínimo"));

        // ---- parte específica ----
        if (p instanceof MaterialBasico) {
            MaterialBasico m = (MaterialBasico) p;
            m.setPesoUnidadeKg(Formatador.lerDecimalOuZero(tfPeso.getText(), "Peso por unidade"));
            m.setValidade(Formatador.lerData(tfValidadeMat.getText(), "Validade"));
        } else if (p instanceof Tinta) {
            Tinta t = (Tinta) p;
            t.setCor(tfCor.getText());
            t.setAcabamento(String.valueOf(cbAcabamento.getSelectedItem()));
            t.setVolumeLitros(Formatador.lerDecimal(tfVolume.getText(), "Volume da embalagem"));
            t.setRendimentoM2PorLitro(Formatador.lerDecimal(tfRendimento.getText(), "Rendimento"));
            t.setValidade(Formatador.lerData(tfValidadeTinta.getText(), "Validade"));
        } else if (p instanceof Ferramenta) {
            Ferramenta f = (Ferramenta) p;
            f.setVoltagem(String.valueOf(cbVoltagem.getSelectedItem()).trim());
            f.setGarantiaMeses(Formatador.lerInteiro(tfGarantia.getText(), "Garantia"));
        } else if (p instanceof MaterialHidraulicoEletrico) {
            MaterialHidraulicoEletrico h = (MaterialHidraulicoEletrico) p;
            h.setLinha(String.valueOf(cbLinha.getSelectedItem()));
            h.setEspecificacao(tfEspecificacao.getText());
            h.setNormaTecnica(tfNorma.getText());
        }

        sistema.produtos.salvar(p); // valida (Produto.validar) e grava (DAO)
    }

    /** Cria a subclasse certa conforme o tipo escolhido (padrão "Factory"). */
    private static Produto criar(TipoProduto t) {
        switch (t) {
            case TINTA:
                return new Tinta();
            case FERRAMENTA:
                return new Ferramenta();
            case HIDRAULICA_ELETRICA:
                return new MaterialHidraulicoEletrico();
            default:
                return new MaterialBasico();
        }
    }
}
