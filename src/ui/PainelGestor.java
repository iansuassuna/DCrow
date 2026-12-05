package ui;

import autenticacao.Autenticador;
import fretes.GerenciadorFretes;
import pagamentos.GerenciadorPagamentos;
import servidores.EstadoOperacional;
import servidores.GerenciadorServidores;
import servidores.Servidor;
import servidores.StatusServidor;
import usuarios.Gestor;
import usuarios.GerenciadorUsuarios;

import java.util.List;
import java.util.Scanner;

public class PainelGestor {
    private final Scanner sc;
    private final Gestor gestor;
    private final GerenciadorServidores gerenciadorServidores;
    private final GerenciadorUsuarios gerenciadorUsuarios;
    private final GerenciadorFretes gerenciadorFretes;
    private final GerenciadorPagamentos gerenciadorPagamentos;
    private final Autenticador autenticador;

    public PainelGestor(Scanner sc, Gestor gestor, GerenciadorServidores gerenciadorServidores,
                        GerenciadorUsuarios gerenciadorUsuarios, GerenciadorFretes gerenciadorFretes,
                        GerenciadorPagamentos gerenciadorPagamentos, Autenticador autenticador) {
        this.sc = sc;
        this.gestor = gestor;
        this.gerenciadorServidores = gerenciadorServidores;
        this.gerenciadorUsuarios = gerenciadorUsuarios;
        this.gerenciadorFretes = gerenciadorFretes;
        this.gerenciadorPagamentos = gerenciadorPagamentos;
        this.autenticador = autenticador;
    }

    public void executar() {
        boolean rodando = true;
        while (rodando) {
            gerenciadorPagamentos.expirarVencidos();
            imprimirResumo();
            System.out.print("1- Servidores\n2- Alertas e logs\n3- Controle remoto\n4- Cadastro de servidores\n"
                    + "5- Clientes, contratos e pagamentos\n6- Relatórios\n7- Chamados\n0- Sair\n");
            int opcao = Console.lerInteiro(sc, "Escolha uma opção: ");
            switch (opcao) {
                case 1:
                    listarServidores();
                    break;
                case 2:
                    emDesenvolvimento("RF02");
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
        System.out.println();
    }

    private void listarServidores() {
        List<Servidor> servidores = gerenciadorServidores.getServidores();
        if (servidores.isEmpty()) {
            System.out.println("Nenhum servidor cadastrado.");
            return;
        }
        System.out.println("Servidores do data center:");
        for (Servidor servidor : servidores) {
            String linha = "- " + Console.descreverServidor(servidor)
                    + " | Status: " + servidor.getStatus()
                    + " | Estado: " + servidor.getEstado();
            if (servidor.getCliente() != null) {
                linha += " | Cliente: " + servidor.getCliente().getNome();
            }
            System.out.println(linha);
        }
    }

    private void emDesenvolvimento(String requisito) {
        System.out.println("Em desenvolvimento (" + requisito + ").");
    }
}
