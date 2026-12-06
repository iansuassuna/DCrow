import autenticacao.Autenticador;
import chamados.GerenciadorChamados;
import controle.ControleRemoto;
import fretes.GerenciadorFretes;
import monitoramento.GerenciadorAlertas;
import monitoramento.MonitorServidores;
import pagamentos.GerenciadorPagamentos;
import persistencia.ArquivoDados;
import persistencia.PersistenciaException;
import relatorios.GeradorRelatorios;
import servidores.GerenciadorServidores;
import ui.TelaLogin;
import usuarios.GerenciadorUsuarios;

import javax.swing.*;
import java.awt.*;

// RF06.1: abre o sistema com interface gráfica. Cria os mesmos gerenciadores do Sistema (console);
// as telas só chamam os gerenciadores, as regras continuam neles.
public class SistemaGrafico {
    private static final String PASTA_DADOS = "dados";

    public static void main(String[] args) {
        GerenciadorServidores gerenciadorServidores = new GerenciadorServidores();
        GerenciadorUsuarios gerenciadorUsuarios = new GerenciadorUsuarios();
        GerenciadorFretes gerenciadorFretes = new GerenciadorFretes();
        GerenciadorPagamentos gerenciadorPagamentos = new GerenciadorPagamentos(gerenciadorFretes);
        GerenciadorAlertas gerenciadorAlertas = new GerenciadorAlertas();
        MonitorServidores monitor = new MonitorServidores(gerenciadorServidores, gerenciadorAlertas);
        GerenciadorChamados gerenciadorChamados = new GerenciadorChamados();
        ControleRemoto controleRemoto = new ControleRemoto(gerenciadorServidores, gerenciadorFretes, gerenciadorChamados,
                gerenciadorPagamentos);
        Autenticador autenticador = new Autenticador(gerenciadorUsuarios);
        GeradorRelatorios geradorRelatorios = new GeradorRelatorios(gerenciadorServidores, gerenciadorFretes,
                gerenciadorPagamentos, gerenciadorAlertas);

        ArquivoDados arquivoDados = new ArquivoDados(PASTA_DADOS, gerenciadorUsuarios, gerenciadorServidores,
                gerenciadorFretes, gerenciadorPagamentos, gerenciadorAlertas, controleRemoto, gerenciadorChamados);
        // RF05: igual ao Sistema. Se a carga falhar, não abre, para não sobrescrever os arquivos.
        if (arquivoDados.existemDados()) {
            try {
                arquivoDados.carregar();
            } catch (PersistenciaException pe) {
                JOptionPane.showMessageDialog(null, "Erro ao carregar os dados (" + pe.getMessage() + ").\n"
                        + "Corrija ou remova a pasta " + PASTA_DADOS + " e abra o programa de novo.");
                return;
            }
        } else {
            Sistema.criarDadosDeExemplo(gerenciadorUsuarios, gerenciadorServidores);
        }

        aplicarVisual();
        TelaLogin telaLogin = new TelaLogin(gerenciadorServidores, gerenciadorUsuarios, gerenciadorFretes,
                gerenciadorPagamentos, gerenciadorAlertas, monitor, controleRemoto, geradorRelatorios,
                gerenciadorChamados, arquivoDados, autenticador);
        telaLogin.setVisible(true);
    }

    // Troca o visual padrão do Java pelo Nimbus (já vem com o Java, não precisa instalar nada)
    // e ajusta as cores principais. Precisa ser chamado antes de criar as janelas.
    static void aplicarVisual() {
        UIManager.put("nimbusFocus", new Color(52, 120, 200));        // contorno do campo selecionado
        UIManager.put("nimbusSelectionBackground", new Color(52, 120, 200)); // linha selecionada na tabela
        UIManager.put("control", new Color(236, 240, 244));           // fundo das janelas
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            // Se o Nimbus não estiver disponível, o programa continua com o visual padrão.
        }
    }
}
