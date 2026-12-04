package construmax.service;

import construmax.exception.PersistenciaException;
import construmax.model.ItemVenda;
import construmax.model.Venda;
import construmax.util.DadosLoja;
import construmax.util.Formatador;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

/**
 * Emissão da FATURA: monta o texto formatado da venda e permite salvá-lo
 * em arquivo .txt (pasta "faturas"), usando java.io.
 */
public class FaturaService {

    private static final int LARGURA = 78;

    /** Monta o texto completo da fatura (para exibir, imprimir ou salvar). */
    public String gerarTexto(Venda v) {
        StringBuilder sb = new StringBuilder();
        String dupla = Formatador.repetir('=', LARGURA);
        String simples = Formatador.repetir('-', LARGURA);

        sb.append(dupla).append('\n');
        sb.append(Formatador.centro(DadosLoja.RAZAO_SOCIAL.toUpperCase(), LARGURA)).append('\n');
        sb.append(Formatador.centro("CNPJ " + DadosLoja.CNPJ + "  |  " + DadosLoja.TELEFONE, LARGURA)).append('\n');
        sb.append(Formatador.centro(DadosLoja.ENDERECO, LARGURA)).append('\n');
        sb.append(dupla).append('\n');
        sb.append(Formatador.centro("FATURA Nº " + v.getFatura().getNumero(), LARGURA)).append('\n');
        sb.append("Emissão: ").append(Formatador.dataHora(v.getFatura().getDataEmissao())).append('\n');
        sb.append(simples).append('\n');
        sb.append("VENDEDOR : ").append(v.getVendedorNome()).append('\n');
        sb.append("CLIENTE  : ").append(v.getClienteNome()).append('\n');
        sb.append("DOCUMENTO: ").append(v.getClienteDocumento()).append('\n');
        sb.append("PAGAMENTO: ").append(v.getFormaPagamento().getDescricao()).append('\n');
        sb.append("ENTREGA  : ").append(v.isEntrega() ? "Sim (entrega no endereço do cliente)" : "Retirada na loja").append('\n');
        sb.append(simples).append('\n');

        // Cabeçalho da tabela de itens (larguras: 4 + 1 + 30 + 1 + 10 + 1 + 5 + 12 + 13 = 77)
        sb.append(Formatador.esquerda("ITEM", 4)).append(' ')
                .append(Formatador.esquerda("PRODUTO", 30)).append(' ')
                .append(Formatador.direita("QTD", 10)).append(' ')
                .append(Formatador.esquerda("UN", 5))
                .append(Formatador.direita("V. UNIT.", 12))
                .append(Formatador.direita("TOTAL", 13)).append('\n');
        sb.append(simples).append('\n');

        int n = 1;
        for (ItemVenda i : v.getItens()) {
            // Quebra o nome em linhas de até 30 caracteres, SEM cortar palavras ao meio.
            java.util.List<String> linhasDesc = quebrar(i.getDescricao(), 30);
            sb.append(Formatador.esquerda(String.format("%03d", n++), 4)).append(' ')
                    .append(Formatador.esquerda(linhasDesc.get(0), 30)).append(' ')
                    .append(Formatador.direita(Formatador.quantidade(i.getQuantidade()), 10)).append(' ')
                    .append(Formatador.esquerda(i.getUnidade().getSigla(), 5))
                    .append(Formatador.direita(Formatador.moeda(i.getPrecoUnitario()), 12))
                    .append(Formatador.direita(Formatador.moeda(i.getTotal()), 13)).append('\n');
            for (int k = 1; k < linhasDesc.size(); k++) {
                sb.append(Formatador.repetir(' ', 5)).append(linhasDesc.get(k)).append('\n');
            }
        }
        sb.append(simples).append('\n');

        sb.append(linhaTotal("Subtotal:", Formatador.moeda(v.getSubtotal())));
        if (v.getDescontoPercentual().signum() > 0) {
            sb.append(linhaTotal("Desconto (" + Formatador.percentual(v.getDescontoPercentual()) + "):",
                    "- " + Formatador.moeda(v.getValorDesconto())));
        }
        if (v.getFrete().signum() > 0) {
            sb.append(linhaTotal("Frete:", Formatador.moeda(v.getFrete())));
        }
        sb.append(linhaTotal("TOTAL A PAGAR:", Formatador.moeda(v.getTotal())));
        sb.append(dupla).append('\n');
        if (!v.getObservacao().isEmpty()) {
            sb.append("Obs.: ").append(v.getObservacao()).append('\n');
            sb.append(simples).append('\n');
        }
        sb.append(Formatador.centro("Obrigado pela preferência! Volte sempre.", LARGURA)).append('\n');
        sb.append(Formatador.centro("Troca somente com esta fatura em até 7 dias.", LARGURA)).append('\n');
        return sb.toString();
    }

    /** Quebra um texto em linhas de no máximo 'largura' caracteres, respeitando as palavras. */
    private java.util.List<String> quebrar(String texto, int largura) {
        java.util.List<String> linhas = new java.util.ArrayList<>();
        StringBuilder atual = new StringBuilder();
        for (String palavra : texto.split(" ")) {
            while (palavra.length() > largura) { // palavra gigante: corta de qualquer jeito
                if (atual.length() > 0) {
                    linhas.add(atual.toString());
                    atual.setLength(0);
                }
                linhas.add(palavra.substring(0, largura));
                palavra = palavra.substring(largura);
            }
            if (atual.length() > 0 && atual.length() + 1 + palavra.length() > largura) {
                linhas.add(atual.toString());
                atual.setLength(0);
            }
            if (atual.length() > 0) {
                atual.append(' ');
            }
            atual.append(palavra);
        }
        if (atual.length() > 0 || linhas.isEmpty()) {
            linhas.add(atual.toString());
        }
        return linhas;
    }

    private String linhaTotal(String rotulo, String valor) {
        return Formatador.direita(rotulo, 52) + Formatador.direita(valor, 26) + "\n";
    }

    /**
     * Salva a fatura em "faturas/FAT-aaaa-nnnnnn.txt" (UTF-8) e devolve o arquivo.
     * Usa java.io: File + BufferedWriter.
     */
    public File salvarArquivo(Venda v) throws PersistenciaException {
        File pasta = new File(System.getProperty("construmax.faturas", "faturas"));
        if (!pasta.exists() && !pasta.mkdirs()) {
            throw new PersistenciaException("Não foi possível criar a pasta: " + pasta.getAbsolutePath());
        }
        File arquivo = new File(pasta, v.getFatura().getNumero() + ".txt");
        try (BufferedWriter w = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(arquivo), StandardCharsets.UTF_8))) {
            w.write(gerarTexto(v));
        } catch (IOException e) {
            throw new PersistenciaException("Falha ao salvar a fatura: " + e.getMessage(), e);
        }
        return arquivo;
    }
}
