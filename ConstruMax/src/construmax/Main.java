package construmax;

import construmax.exception.NegocioException;
import construmax.model.Funcionario;
import construmax.service.DadosExemplo;
import construmax.service.Sistema;
import construmax.view.JanelaPrincipal;
import construmax.view.LoginDialog;
import construmax.view.Mensagem;
import construmax.view.Tema;
import construmax.view.TrocarSenhaDialog;

import javax.swing.SwingUtilities;

/**
 * PONTO DE ENTRADA da aplicação.
 *
 * Fluxo: aplica o tema -> cria o Sistema (que abre/cria os arquivos de dados) ->
 * se estiver vazio, oferece carregar dados de exemplo -> tela de LOGIN -> janela principal.
 *
 * Toda interface Swing deve ser criada na "Event Dispatch Thread" (EDT) - por isso o
 * SwingUtilities.invokeLater.
 *
 * Opção de linha de comando:  -Dconstrumax.exemplo=true  carrega os exemplos sem perguntar.
 */
public class Main {

    public static void main(String[] args) {
        // suaviza as letras (antialiasing) em todos os sistemas
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            Tema.aplicar();
            try {
                Sistema sistema = new Sistema();
                boolean vazio = sistema.produtos.contar() == 0 && sistema.clientes.contar() == 0;
                if (vazio) {
                    boolean automatico = Boolean.getBoolean("construmax.exemplo");
                    if (automatico || Mensagem.confirmar(null, "Bem-vindo ao ConstruMax",
                            "Nenhum dado foi encontrado.\n\nDeseja carregar dados de exemplo (produtos, clientes, "
                                    + "funcionários, compras e vendas fictícios) para conhecer o sistema?",
                            "Carregar exemplos", "Começar vazio")) {
                        DadosExemplo.carregarSeVazio(sistema);
                    }
                }
                entrar(sistema);
            } catch (NegocioException e) {
                Mensagem.erro(null, "Não foi possível iniciar o sistema:\n" + e.getMessage());
                System.exit(1);
            }
        });
    }

    /**
     * Pede o login. Se a pessoa fechar a tela sem entrar, o programa termina.
     * Depois de entrar, exige a troca de senha (se for provisória) e abre a janela principal;
     * ao clicar em "Sair" na janela, esta mesma rotina roda de novo (volta ao login).
     */
    private static void entrar(Sistema sistema) {
        Funcionario usuario = LoginDialog.pedir(null, sistema);
        if (usuario == null) {
            System.exit(0);
            return;
        }
        sistema.sessao.entrar(usuario);

        if (usuario.isTrocarSenha()) {
            TrocarSenhaDialog d = new TrocarSenhaDialog(null, sistema, true);
            d.setVisible(true);
            if (!d.foiConfirmado()) { // não trocou: encerra a sessão e volta ao login
                sistema.sessao.sair();
                entrar(sistema);
                return;
            }
        }
        new JanelaPrincipal(sistema, () -> SwingUtilities.invokeLater(() -> entrar(sistema))).setVisible(true);
    }
}
