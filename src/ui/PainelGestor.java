package ui;

import autenticacao.Autenticador;
import fretes.GerenciadorFretes;
import monitoramento.Alerta;
import monitoramento.GerenciadorAlertas;
import monitoramento.MonitorServidores;
import pagamentos.GerenciadorPagamentos;
import servidores.EstadoOperacional;
import servidores.GerenciadorServidores;
import servidores.Servidor;
import servidores.StatusServidor;
import usuarios.Gestor;
import usuarios.GerenciadorUsuarios;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class PainelGestor {
    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM HH:mm:ss");

    private final Scanner sc;
    private final Gestor gestor;
    private final GerenciadorServidores gerenciadorServidores;
    private final GerenciadorUsuarios gerenciadorUsuarios;
    private final GerenciadorFretes gerenciadorFretes;
    private final GerenciadorPagamentos gerenciadorPagamentos;
    private final GerenciadorAlertas gerenciadorAlertas;
    private final MonitorServidores monitor;
    private final Autenticador autenticador;

    public PainelGestor(Scanner sc, Gestor gestor, GerenciadorServidores gerenciadorServidores,
                        GerenciadorUsuarios gerenciadorUsuarios, GerenciadorFretes gerenciadorFretes,
                        GerenciadorPagamentos gerenciadorPagamentos, GerenciadorAlertas gerenciadorAlertas,
                        MonitorServidores monitor, Autenticador autenticador) {
        this.sc = sc;
        this.gestor = gestor;
        this.gerenciadorServidores = gerenciadorServidores;
        this.gerenciadorUsuarios = gerenciadorUsuarios;
        this.gerenciadorFretes = gerenciadorFretes;
        this.gerenciadorPagamentos = gerenciadorPagamentos;
        this.gerenciadorAlertas = gerenciadorAlertas;
        this.monitor = monitor;
        this.autenticador = autenticador;
    }

    public void executar() {
        boolean rodando = true;
        while (rodando) {
            gerenciadorPagamentos.expirarVencidos();
            int novosAlertas = monitor.executarCiclo();
            imprimirResumo();
            avisarNovosAlertas(novosAlertas);
            System.out.print("1- Monitoramento\n2- Alertas e logs\n3- Controle remoto\n4- Cadastro de servidores\n"
                    + "5- Clientes, contratos e pagamentos\n6- Relatórios\n7- Chamados\n0- Sair\n");
            int opcao = Console.lerInteiro(sc, "Escolha uma opção: ");
            switch (opcao) {
                case 1:
                    monitorar();
                    break;
                case 2:
                    gerenciarAlertas();
                    break;
                case 3:
                    emDesenvolvimento("RF02");
                    break;
                case 4:
                    emDesenvolvimento("RF01");
                    break;
                case 5:
                    emDesenvolvimento("RF03");
                    break;
                case 6:
                    emDesenvolvimento("RF06");
                    break;
                case 7:
                    emDesenvolvimento("RF04");
                    break;
                case 0:
                    autenticador.logout();
                    rodando = false;
                    break;
                default:
                    System.out.println("Opção inválida!");
            }
        }
    }

    private void imprimirResumo() {
        System.out.println();
        System.out.println("=== Painel do Gestor — " + gestor.getNome() + " ===");
        System.out.println("Servidores: " + gerenciadorServidores.getServidores().size()
                + " | Livres " + gerenciadorServidores.listarPorStatus(StatusServidor.LIVRE).size()
                + " | Reservados " + gerenciadorServidores.listarPorStatus(StatusServidor.RESERVADO).size()
                + " | Fretados " + gerenciadorServidores.listarPorStatus(StatusServidor.FRETADO).size());
        System.out.println("Operação: Ligados " + gerenciadorServidores.listarPorEstado(EstadoOperacional.LIGADO).size()
                + " | Desligados " + gerenciadorServidores.listarPorEstado(EstadoOperacional.DESLIGADO).size()
                + " | Manutenção " + gerenciadorServidores.listarPorEstado(EstadoOperacional.MANUTENCAO).size()
                + " | Erro " + gerenciadorServidores.listarPorEstado(EstadoOperacional.ERRO).size());
        System.out.println("Clientes: " + gerenciadorUsuarios.listarClientes().size()
                + " | Contratos ativos: " + gerenciadorFretes.listarContratosAtivos().size()
                + " | Cobranças pendentes: " + gerenciadorPagamentos.listarPendentes().size()
                + " | Total recebido: " + Console.formatarValor(gerenciadorPagamentos.calcularTotalRecebido()));
        int naoLidos = gerenciadorAlertas.listarNaoLidos().size();
        int criticos = gerenciadorAlertas.contarCriticosNaoLidos();
        String linhaAlertas = "Alertas não lidos: " + naoLidos;
        if (criticos > 0) {
            linhaAlertas += " (" + criticos + " CRÍTICO(S) — veja a opção 2)";
        }
        System.out.println(linhaAlertas);
        System.out.println();
    }

    private void avisarNovosAlertas(int quantidade) {
        if (quantidade > 0) {
            System.out.println("[!] " + quantidade + " novo(s) alerta(s) do monitoramento.");
        }
    }

    private void monitorar() {
        boolean noMonitoramento = true;
        while (noMonitoramento) {
            imprimirTelemetria();
            int opcao = Console.lerInteiro(sc, "1- Atualizar leituras\n2- Simular temperatura (teste da RN03)\n0- Voltar\nEscolha: ");
            switch (opcao) {
                case 1:
                    avisarNovosAlertas(monitor.executarCiclo());
                    break;
                case 2:
                    simularTemperatura();
                    break;
                case 0:
                    noMonitoramento = false;
                    break;
                default:
                    System.out.println("Opção inválida!");
            }
        }
    }

    private void imprimirTelemetria() {
        List<Servidor> servidores = gerenciadorServidores.getServidores();
        if (servidores.isEmpty()) {
            System.out.println("Nenhum servidor cadastrado.");
            return;
        }
        System.out.println("Telemetria dos servidores:");
        for (Servidor servidor : servidores) {
            String linha = "#" + servidor.getId() + " " + servidor.getClass().getSimpleName()
                    + " | " + servidor.getEstado() + " | " + servidor.getStatus()
                    + " | " + Console.descreverTelemetria(servidor);
            if (servidor.getTemperatura() > MonitorServidores.TEMPERATURA_CRITICA) {
                linha += " [!]";
            }
            if (servidor.getCliente() != null) {
                linha += " | Cliente: " + servidor.getCliente().getNome();
            }
            System.out.println(linha);
        }
    }

    private void simularTemperatura() {
        int id = Console.lerInteiro(sc, "Id do servidor: ");
        Servidor servidor = gerenciadorServidores.buscarPorId(id);
        if (servidor == null) {
            System.out.println("Servidor não encontrado.");
            return;
        }
        if (!servidor.estaLigado()) {
            System.out.println("O servidor #" + id + " está " + servidor.getEstado() + ".");
            return;
        }
        int temperatura = Console.lerInteiro(sc, "Temperatura (°C): ");
        int alertasAntes = gerenciadorAlertas.getAlertas().size();
        monitor.simularTemperatura(servidor, temperatura);
        if (!servidor.estaLigado()) {
            System.out.println("Servidor #" + id + " desligado automaticamente (RN03).");
        }
        avisarNovosAlertas(gerenciadorAlertas.getAlertas().size() - alertasAntes);
    }

    private void gerenciarAlertas() {
        List<Alerta> naoLidos = gerenciadorAlertas.listarNaoLidos();
        if (naoLidos.isEmpty()) {
            System.out.println("Nenhum alerta novo.");
        } else {
            System.out.println("Alertas não lidos:");
            imprimirAlertas(naoLidos);
        }

        int opcao = Console.lerInteiro(sc, "1- Marcar todos como lidos\n2- Ver histórico completo\n0- Voltar\nEscolha: ");
        if (opcao == 1) {
            gerenciadorAlertas.marcarTodosComoLidos();
            System.out.println("Alertas marcados como lidos.");
        } else if (opcao == 2) {
            List<Alerta> todos = gerenciadorAlertas.getAlertas();
            if (todos.isEmpty()) {
                System.out.println("Nenhum alerta registrado.");
            } else {
                System.out.println("Histórico de alertas:");
                imprimirAlertas(todos);
            }
        }
    }

    private void imprimirAlertas(List<Alerta> alertas) {
        for (Alerta alerta : alertas) {
            System.out.println("[" + alerta.getDataHora().format(FORMATO_DATA_HORA) + "] "
                    + alerta.getNivel() + " | #" + alerta.getServidor().getId() + " "
                    + alerta.getServidor().getClass().getSimpleName()
                    + " | " + alerta.getTipo() + " | " + alerta.getMensagem());
        }
    }

    private void emDesenvolvimento(String requisito) {
        System.out.println("Em desenvolvimento (" + requisito + ").");
    }
}
