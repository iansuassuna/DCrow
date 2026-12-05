package ui;

import autenticacao.Autenticador;
import controle.ControleRemoto;
import controle.ControleRemotoException;
import fretes.GerenciadorFretes;
import monitoramento.Alerta;
import monitoramento.ComparadorPorDataHora;
import monitoramento.GerenciadorAlertas;
import monitoramento.MonitorServidores;
import monitoramento.RegistroHistorico;
import pagamentos.GerenciadorPagamentos;
import servidores.EstadoOperacional;
import servidores.GerenciadorServidores;
import servidores.InventarioException;
import servidores.Rack;
import servidores.Servidor;
import servidores.ServidorDedicado;
import servidores.ServidorGPU;
import servidores.ServidorStorage;
import servidores.StatusServidor;
import usuarios.Gestor;
import usuarios.GerenciadorUsuarios;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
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
    private final ControleRemoto controleRemoto;
    private final Autenticador autenticador;

    public PainelGestor(Scanner sc, Gestor gestor, GerenciadorServidores gerenciadorServidores,
                        GerenciadorUsuarios gerenciadorUsuarios, GerenciadorFretes gerenciadorFretes,
                        GerenciadorPagamentos gerenciadorPagamentos, GerenciadorAlertas gerenciadorAlertas,
                        MonitorServidores monitor, ControleRemoto controleRemoto, Autenticador autenticador) {
        this.sc = sc;
        this.gestor = gestor;
        this.gerenciadorServidores = gerenciadorServidores;
        this.gerenciadorUsuarios = gerenciadorUsuarios;
        this.gerenciadorFretes = gerenciadorFretes;
        this.gerenciadorPagamentos = gerenciadorPagamentos;
        this.gerenciadorAlertas = gerenciadorAlertas;
        this.monitor = monitor;
        this.controleRemoto = controleRemoto;
        this.autenticador = autenticador;
    }

    public void executar() {
        boolean rodando = true;
        while (rodando) {
            gerenciadorPagamentos.expirarVencidos();
            int novosAlertas = monitor.executarCiclo();
            imprimirResumo();
            avisarNovosAlertas(novosAlertas);
            System.out.print("1- Monitoramento\n2- Alertas e logs\n3- Controle remoto\n4- Servidores e racks\n"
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
                    controlarRemotamente();
                    break;
                case 4:
                    gerenciarInventario();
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
                + " | Fretados " + gerenciadorServidores.listarPorStatus(StatusServidor.FRETADO).size()
                + " | Racks: " + gerenciadorServidores.getRacks().size()
                + " (" + gerenciadorServidores.contarVagasLivres() + " vagas livres)");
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
            List<RegistroHistorico> historico = new ArrayList<>();
            historico.addAll(gerenciadorAlertas.getAlertas());
            historico.addAll(controleRemoto.getComandos());
            imprimirHistorico("Histórico de alertas e comandos:", historico);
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

    private void controlarRemotamente() {
        System.out.println("Servidores:");
        for (Servidor servidor : gerenciadorServidores.getServidores()) {
            String linha = "#" + servidor.getId() + " " + servidor.getClass().getSimpleName()
                    + " | " + servidor.getEstado() + " | " + servidor.getStatus()
                    + " | SO: " + servidor.getSistemaOperacional()
                    + " | " + String.format("%.1f °C", servidor.getTemperatura());
            if (servidor.getCliente() != null) {
                linha += " | Cliente: " + servidor.getCliente().getNome();
            }
            System.out.println(linha);
        }

        int id = Console.lerInteiro(sc, "Id do servidor (0 para voltar): ");
        if (id == 0) {
            return;
        }
        Servidor servidor = gerenciadorServidores.buscarPorId(id);
        if (servidor == null) {
            System.out.println("Servidor não encontrado.");
            return;
        }

        System.out.print("1- Ligar\n2- Desligar\n3- Reiniciar\n4- Formatar / reinstalar SO\n"
                + "5- Colocar em manutenção\n6- Retirar da manutenção\n7- Histórico deste servidor\n0- Voltar\n");
        int opcao = Console.lerInteiro(sc, "Escolha: ");
        if (opcao == 0) {
            return;
        }
        if (opcao == 7) {
            List<RegistroHistorico> historico = new ArrayList<>();
            historico.addAll(gerenciadorAlertas.listarPor(servidor));
            historico.addAll(controleRemoto.listarPor(servidor));
            imprimirHistorico("Histórico do servidor #" + servidor.getId() + ":", historico);
            return;
        }
        if (opcao < 1 || opcao > 7) {
            System.out.println("Opção inválida!");
            return;
        }

        boolean afetaCliente = opcao == 2 || opcao == 3 || opcao == 5;
        if (afetaCliente && servidor.getCliente() != null) {
            if (!Console.confirmar(sc, "O servidor está com o cliente " + servidor.getCliente().getNome()
                    + " (" + servidor.getStatus() + "). Continuar?")) {
                System.out.println("Comando cancelado.");
                return;
            }
        }

        try {
            switch (opcao) {
                case 1:
                    controleRemoto.ligar(servidor, gestor);
                    break;
                case 2:
                    controleRemoto.desligar(servidor, gestor);
                    break;
                case 3:
                    controleRemoto.reiniciar(servidor, gestor);
                    break;
                case 4:
                    controleRemoto.verificarSePodeFormatar(servidor);
                    String novoSistema = Console.lerTexto(sc, "Novo sistema operacional: ");
                    if (!Console.confirmar(sc, "Formatar o servidor #" + servidor.getId()
                            + " apagando todos os dados e instalar " + novoSistema + "?")) {
                        System.out.println("Comando cancelado.");
                        return;
                    }
                    controleRemoto.formatar(servidor, novoSistema, gestor);
                    break;
                case 5:
                    controleRemoto.colocarEmManutencao(servidor, gestor);
                    break;
                case 6:
                    controleRemoto.retirarDaManutencao(servidor, gestor);
                    break;
                default:
                    break;
            }
            System.out.println("Comando executado. Servidor #" + servidor.getId() + " agora está "
                    + servidor.getEstado() + " | SO: " + servidor.getSistemaOperacional() + ".");
        } catch (ControleRemotoException cre) {
            System.out.println("Comando recusado: " + cre.getMessage());
        }
    }

    private void imprimirHistorico(String titulo, List<RegistroHistorico> historico) {
        if (historico.isEmpty()) {
            System.out.println("Nenhum registro.");
            return;
        }
        Collections.sort(historico, new ComparadorPorDataHora());
        System.out.println(titulo);
        for (RegistroHistorico registro : historico) {
            System.out.println("[" + registro.getDataHora().format(FORMATO_DATA_HORA) + "] #"
                    + registro.getServidor().getId() + " " + registro.getServidor().getClass().getSimpleName()
                    + " | " + registro.getDescricao());
        }
    }

    private void gerenciarInventario() {
        boolean noInventario = true;
        while (noInventario) {
            System.out.print("1- Listar por rack\n2- Cadastrar rack\n3- Cadastrar servidor\n4- Alterar diária\n"
                    + "5- Mover servidor de rack\n6- Remover servidor\n7- Remover rack\n0- Voltar\n");
            int opcao = Console.lerInteiro(sc, "Escolha: ");
            try {
                switch (opcao) {
                    case 1:
                        listarPorRack();
                        break;
                    case 2:
                        cadastrarRack();
                        break;
                    case 3:
                        cadastrarServidor();
                        break;
                    case 4:
                        alterarDiaria();
                        break;
                    case 5:
                        moverServidor();
                        break;
                    case 6:
                        removerServidor();
                        break;
                    case 7:
                        removerRack();
                        break;
                    case 0:
                        noInventario = false;
                        break;
                    default:
                        System.out.println("Opção inválida!");
                }
            } catch (InventarioException ie) {
                System.out.println("Operação recusada: " + ie.getMessage());
            } catch (ControleRemotoException cre) {
                System.out.println("Operação recusada: " + cre.getMessage());
            }
        }
    }

    private void listarPorRack() {
        for (Rack rack : gerenciadorServidores.getRacks()) {
            System.out.println("Rack " + rack.getNome() + " (id " + rack.getId() + ", " + rack.getLocalizacao() + ") — "
                    + rack.getServidores().size() + "/" + rack.getCapacidade() + " ocupado");
            imprimirServidoresDoInventario(rack.getServidores());
        }
        List<Servidor> semRack = gerenciadorServidores.listarSemRack();
        if (!semRack.isEmpty()) {
            System.out.println("Sem rack:");
            imprimirServidoresDoInventario(semRack);
        }
        if (gerenciadorServidores.getRacks().isEmpty() && semRack.isEmpty()) {
            System.out.println("Nenhum rack ou servidor cadastrado.");
        }
    }

    private void imprimirServidoresDoInventario(List<Servidor> servidores) {
        if (servidores.isEmpty()) {
            System.out.println("  (vazio)");
        }
        for (Servidor servidor : servidores) {
            System.out.println("  " + Console.descreverServidor(servidor)
                    + " | " + servidor.getEstado() + " | " + servidor.getStatus());
        }
    }

    private void cadastrarRack() throws InventarioException {
        String nome = Console.lerTexto(sc, "Nome do rack (ex.: A1): ");
        String localizacao = Console.lerTexto(sc, "Localização (ex.: Sala 1): ");
        int capacidade = Console.lerInteiro(sc, "Capacidade (quantidade de servidores): ");
        Rack rack = gerenciadorServidores.criarRack(nome, localizacao, capacidade);
        System.out.println("Rack " + rack.getNome() + " cadastrado com id " + rack.getId() + ".");
    }

    private Rack escolherRack(String mensagem) {
        System.out.println("Racks:");
        for (Rack rack : gerenciadorServidores.getRacks()) {
            System.out.println("  id " + rack.getId() + " - " + rack.getNome() + " (" + rack.getLocalizacao()
                    + ") | vagas livres: " + rack.getVagasLivres());
        }
        int id = Console.lerInteiro(sc, mensagem);
        Rack rack = gerenciadorServidores.buscarRackPorId(id);
        if (rack == null) {
            System.out.println("Rack não encontrado.");
        }
        return rack;
    }

    private Servidor escolherServidor() {
        int id = Console.lerInteiro(sc, "Id do servidor: ");
        Servidor servidor = gerenciadorServidores.buscarPorId(id);
        if (servidor == null) {
            System.out.println("Servidor não encontrado.");
        }
        return servidor;
    }

    private void cadastrarServidor() throws InventarioException {
        if (gerenciadorServidores.contarVagasLivres() == 0) {
            System.out.println("Não há vaga em nenhum rack. Cadastre um rack antes.");
            return;
        }
        int tipo = Console.lerInteiro(sc, "Tipo: 1- Dedicado  2- GPU  3- Storage: ");
        if (tipo < 1 || tipo > 3) {
            System.out.println("Tipo inválido.");
            return;
        }
        String modeloCpu = Console.lerTexto(sc, "Modelo da CPU: ");
        double memoriaRAMGB = Console.lerDecimal(sc, "Memória RAM (GB): ");
        double armazenamentoGB = Console.lerDecimal(sc, "Armazenamento (GB): ");
        String sistemaOperacional = Console.lerTexto(sc, "Sistema operacional: ");
        double diaria = Console.lerDecimal(sc, "Valor da diária (R$): ");

        Servidor servidor;
        if (tipo == 1) {
            servidor = new ServidorDedicado(modeloCpu, 0, 0, 0, armazenamentoGB, 0,
                    EstadoOperacional.LIGADO, sistemaOperacional, armazenamentoGB, memoriaRAMGB);
        } else if (tipo == 2) {
            int quantidadeGPUs = Console.lerInteiro(sc, "Quantidade de GPUs: ");
            String modeloGPU = Console.lerTexto(sc, "Modelo da GPU: ");
            double memoriaVRAM = Console.lerDecimal(sc, "VRAM por GPU (GB): ");
            int nucleosCUDA = Console.lerInteiro(sc, "Núcleos CUDA: ");
            double potenciaMaxima = Console.lerDecimal(sc, "Potência máxima (W): ");
            servidor = new ServidorGPU(modeloCpu, 0, 0, 0, armazenamentoGB, 0,
                    EstadoOperacional.LIGADO, sistemaOperacional, armazenamentoGB, memoriaRAMGB,
                    quantidadeGPUs, modeloGPU, memoriaVRAM, nucleosCUDA, potenciaMaxima);
        } else {
            int quantidadeDiscos = Console.lerInteiro(sc, "Quantidade de discos: ");
            String tipoDisco = Console.lerTexto(sc, "Tipo de disco (ex.: SSD): ");
            String nivelRaid = Console.lerTexto(sc, "Nível de RAID (ex.: RAID 10): ");
            double iopsMaximo = Console.lerDecimal(sc, "IOPS máximo: ");
            double capacidadeUtil = Console.lerDecimal(sc, "Capacidade útil (GB): ");
            servidor = new ServidorStorage(modeloCpu, 0, 0, 0, armazenamentoGB, 0,
                    EstadoOperacional.LIGADO, sistemaOperacional, armazenamentoGB, memoriaRAMGB,
                    quantidadeDiscos, tipoDisco, nivelRaid, iopsMaximo, capacidadeUtil);
        }

        try {
            servidor.setValorDiaria(diaria);
        } catch (IllegalArgumentException iae) {
            System.out.println(iae.getMessage());
            return;
        }

        Rack rack = escolherRack("Id do rack: ");
        if (rack == null) {
            return;
        }
        gerenciadorServidores.adicionarServidor(servidor, rack);
        System.out.println("Servidor #" + servidor.getId() + " cadastrado no rack " + rack.getNome() + ".");
    }

    private void alterarDiaria() {
        Servidor servidor = escolherServidor();
        if (servidor == null) {
            return;
        }
        System.out.println("Diária atual: " + Console.formatarValor(servidor.getValorDiaria()));
        double novaDiaria = Console.lerDecimal(sc, "Nova diária (R$): ");
        try {
            servidor.setValorDiaria(novaDiaria);
            System.out.println("Diária alterada. Contratos já feitos mantêm o valor antigo.");
        } catch (IllegalArgumentException iae) {
            System.out.println(iae.getMessage());
        }
    }

    private void moverServidor() throws InventarioException {
        Servidor servidor = escolherServidor();
        if (servidor == null) {
            return;
        }
        Rack destino = escolherRack("Id do rack de destino: ");
        if (destino == null) {
            return;
        }
        gerenciadorServidores.moverParaRack(servidor, destino);
        System.out.println("Servidor #" + servidor.getId() + " movido para o rack " + destino.getNome() + ".");
    }

    private void removerServidor() throws ControleRemotoException {
        Servidor servidor = escolherServidor();
        if (servidor == null) {
            return;
        }
        if (!Console.confirmar(sc, "Remover o servidor #" + servidor.getId() + " do data center?")) {
            System.out.println("Operação cancelada.");
            return;
        }
        controleRemoto.removerServidor(servidor, gestor);
        System.out.println("Servidor #" + servidor.getId() + " removido.");
    }

    private void removerRack() throws InventarioException {
        Rack rack = escolherRack("Id do rack a remover: ");
        if (rack == null) {
            return;
        }
        gerenciadorServidores.removerRack(rack);
        System.out.println("Rack " + rack.getNome() + " removido.");
    }

    private void emDesenvolvimento(String requisito) {
        System.out.println("Em desenvolvimento (" + requisito + ").");
    }
}
