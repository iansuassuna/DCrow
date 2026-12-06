package ui;

import autenticacao.Autenticador;
import chamados.Chamado;
import chamados.ChamadoException;
import chamados.GerenciadorChamados;
import controle.ControleRemoto;
import controle.ControleRemotoException;
import fretes.GerenciadorFretes;
import monitoramento.Alerta;
import monitoramento.ComparadorPorDataHora;
import monitoramento.GerenciadorAlertas;
import monitoramento.MonitorServidores;
import monitoramento.RegistroHistorico;
import fretes.ContratoFrete;
import pagamentos.GerenciadorPagamentos;
import pagamentos.Pagamento;
import pagamentos.StatusPagamento;
import persistencia.ArquivoDados;
import persistencia.PersistenciaException;
import relatorios.GeradorRelatorios;
import relatorios.RelatorioErrosCriticos;
import relatorios.RelatorioException;
import relatorios.RelatorioFaturamento;
import relatorios.RelatorioOcupacao;
import servidores.EstadoOperacional;
import servidores.GerenciadorServidores;
import servidores.InventarioException;
import servidores.Rack;
import servidores.Servidor;
import servidores.ServidorDedicado;
import servidores.ServidorGPU;
import servidores.ServidorStorage;
import servidores.StatusServidor;
import usuarios.Cliente;
import usuarios.Gestor;
import usuarios.GerenciadorUsuarios;
import usuarios.Usuario;
import usuarios.UsuarioException;

import java.time.LocalDate;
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
    private final GeradorRelatorios geradorRelatorios;
    private final GerenciadorChamados gerenciadorChamados;
    private final ArquivoDados arquivoDados;
    private final Autenticador autenticador;

    public PainelGestor(Scanner sc, Gestor gestor, GerenciadorServidores gerenciadorServidores,
                        GerenciadorUsuarios gerenciadorUsuarios, GerenciadorFretes gerenciadorFretes,
                        GerenciadorPagamentos gerenciadorPagamentos, GerenciadorAlertas gerenciadorAlertas,
                        MonitorServidores monitor, ControleRemoto controleRemoto,
                        GeradorRelatorios geradorRelatorios, GerenciadorChamados gerenciadorChamados,
                        ArquivoDados arquivoDados, Autenticador autenticador) {
        this.sc = sc;
        this.gestor = gestor;
        this.gerenciadorServidores = gerenciadorServidores;
        this.gerenciadorUsuarios = gerenciadorUsuarios;
        this.gerenciadorFretes = gerenciadorFretes;
        this.gerenciadorPagamentos = gerenciadorPagamentos;
        this.gerenciadorAlertas = gerenciadorAlertas;
        this.monitor = monitor;
        this.controleRemoto = controleRemoto;
        this.geradorRelatorios = geradorRelatorios;
        this.gerenciadorChamados = gerenciadorChamados;
        this.arquivoDados = arquivoDados;
        this.autenticador = autenticador;
    }

    public void executar() {
        boolean rodando = true;
        while (rodando) {
            gerenciadorFretes.encerrarVencidos();
            gerenciadorPagamentos.expirarVencidos();
            int novosAlertas = monitor.executarCiclo();
            salvarDados();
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
                    gerenciarClientesEContratos();
                    break;
                case 6:
                    emitirRelatorios();
                    break;
                case 7:
                    atenderChamados();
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
        System.out.println("Chamados abertos: " + gerenciadorChamados.listarAbertos().size()
                + " (" + gerenciadorChamados.contarAguardandoGestor() + " aguardando resposta)");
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
            System.out.print("1- Listar por rack\n2- Cadastrar rack\n3- Cadastrar servidor\n4- Atualizar servidor\n"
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
                        atualizarServidor();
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
        try {
            if (tipo == 1) {
                servidor = new ServidorDedicado(modeloCpu, 0, 0, armazenamentoGB, 0,
                        EstadoOperacional.LIGADO, sistemaOperacional, memoriaRAMGB);
            } else if (tipo == 2) {
                int quantidadeGPUs = Console.lerInteiro(sc, "Quantidade de GPUs: ");
                String modeloGPU = Console.lerTexto(sc, "Modelo da GPU: ");
                double memoriaVRAM = Console.lerDecimal(sc, "VRAM por GPU (GB): ");
                int nucleosCUDA = Console.lerInteiro(sc, "Núcleos CUDA: ");
                double potenciaMaxima = Console.lerDecimal(sc, "Potência máxima (W): ");
                servidor = new ServidorGPU(modeloCpu, 0, 0, armazenamentoGB, 0,
                        EstadoOperacional.LIGADO, sistemaOperacional, memoriaRAMGB,
                        quantidadeGPUs, modeloGPU, memoriaVRAM, nucleosCUDA, potenciaMaxima);
            } else {
                int quantidadeDiscos = Console.lerInteiro(sc, "Quantidade de discos: ");
                String tipoDisco = Console.lerTexto(sc, "Tipo de disco (ex.: SSD): ");
                String nivelRaid = Console.lerTexto(sc, "Nível de RAID (ex.: RAID 10): ");
                double iopsMaximo = Console.lerDecimal(sc, "IOPS máximo: ");
                double capacidadeUtil = Console.lerDecimal(sc, "Capacidade útil (GB): ");
                servidor = new ServidorStorage(modeloCpu, 0, 0, armazenamentoGB, 0,
                        EstadoOperacional.LIGADO, sistemaOperacional, memoriaRAMGB,
                        quantidadeDiscos, tipoDisco, nivelRaid, iopsMaximo, capacidadeUtil);
            }
            servidor.setValorDiaria(diaria);
        } catch (IllegalArgumentException iae) {
            System.out.println("Operação recusada: " + iae.getMessage());
            return;
        }

        Rack rack = escolherRack("Id do rack: ");
        if (rack == null) {
            return;
        }
        gerenciadorServidores.adicionarServidor(servidor, rack);
        System.out.println("Servidor #" + servidor.getId() + " cadastrado no rack " + rack.getNome() + ".");
    }

    private void atualizarServidor() {
        Servidor servidor = escolherServidor();
        if (servidor == null) {
            return;
        }

        System.out.println("Editando: " + Console.descreverServidor(servidor));
        System.out.println("1- Valor da diária (atual: " + Console.formatarValor(servidor.getValorDiaria()) + ")");
        System.out.println("2- Modelo da CPU (atual: " + servidor.getModeloCpu() + ")");
        System.out.println("3- Memória RAM (atual: " + servidor.getMemoriaRAMGB() + " GB)");
        System.out.println("4- Armazenamento total (atual: " + servidor.getArmazenamentoTotalGB() + " GB)");

        if (servidor instanceof ServidorGPU) {
            System.out.println("5- Especificações de GPU");
        } else if (servidor instanceof ServidorStorage) {
            System.out.println("5- Especificações de Storage");
        }
        System.out.println("0- Voltar");

        int opcao = Console.lerInteiro(sc, "O que deseja editar? ");
        try {
            switch (opcao) {
                case 1:
                    double novaDiaria = Console.lerDecimal(sc, "Nova diária (R$): ");
                    servidor.setValorDiaria(novaDiaria);
                    System.out.println("Diária atualizada! Contratos antigos mantêm o valor anterior.");
                    break;
                case 2:
                    String novaCpu = Console.lerTexto(sc, "Novo modelo de CPU: ");
                    servidor.setModeloCpu(novaCpu);
                    System.out.println("CPU atualizada!");
                    break;
                case 3:
                    double novaRam = Console.lerDecimal(sc, "Nova capacidade de RAM (GB): ");
                    servidor.setMemoriaRAMGB(novaRam);
                    System.out.println("RAM atualizada!");
                    break;
                case 4:
                    double novoDisco = Console.lerDecimal(sc, "Novo armazenamento total (GB): ");
                    servidor.setArmazenamentoTotalGB(novoDisco);
                    System.out.println("Armazenamento atualizado!");
                    break;
                case 5:
                    if (servidor instanceof ServidorGPU) {
                        int quantidadeGPUs = Console.lerInteiro(sc, "Nova quantidade de GPUs: ");
                        String modeloGPU = Console.lerTexto(sc, "Novo modelo da GPU: ");
                        double memoriaVRAM = Console.lerDecimal(sc, "Nova VRAM por GPU (GB): ");
                        int nucleosCUDA = Console.lerInteiro(sc, "Novos núcleos CUDA: ");
                        double potenciaMaxima = Console.lerDecimal(sc, "Nova potência máxima (W): ");
                        ((ServidorGPU) servidor).atualizarEspecificacoes(quantidadeGPUs, modeloGPU, memoriaVRAM,
                                nucleosCUDA, potenciaMaxima);
                        System.out.println("Especificações de GPU atualizadas!");
                    } else if (servidor instanceof ServidorStorage) {
                        int qtdDiscos = Console.lerInteiro(sc, "Nova quantidade de discos: ");
                        String tipoDisco = Console.lerTexto(sc, "Novo tipo de disco: ");
                        String nivelRaid = Console.lerTexto(sc, "Novo nível de RAID: ");
                        double iopsMaximo = Console.lerDecimal(sc, "Novo IOPS máximo: ");
                        double capacidadeUtil = Console.lerDecimal(sc, "Nova capacidade útil (GB): ");
                        ((ServidorStorage) servidor).atualizarEspecificacoes(qtdDiscos, tipoDisco, nivelRaid,
                                iopsMaximo, capacidadeUtil);
                        System.out.println("Especificações de Storage atualizadas!");
                    } else {
                        System.out.println("Opção inválida!");
                    }
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Opção inválida!");
            }
        } catch (IllegalArgumentException iae) {
            System.out.println("Erro ao atualizar: " + iae.getMessage());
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

    private void gerenciarClientesEContratos() {
        boolean noMenu = true;
        while (noMenu) {
            System.out.print("1- Listar clientes\n2- Consultar detalhes de um cliente\n"
                    + "3- Cadastrar novo cliente\n4- Listar contratos ativos\n"
                    + "5- Listar pagamentos\n0- Voltar\n");
            int opcao = Console.lerInteiro(sc, "Escolha: ");
            switch (opcao) {
                case 1:
                    listarClientes();
                    break;
                case 2:
                    consultarCliente();
                    break;
                case 3:
                    cadastrarClientePeloGestor();
                    break;
                case 4:
                    listarContratosAtivos();
                    break;
                case 5:
                    listarPagamentosGestor();
                    break;
                case 0:
                    noMenu = false;
                    break;
                default:
                    System.out.println("Opção inválida!");
            }
        }
    }

    private void listarClientes() {
        List<Cliente> clientes = gerenciadorUsuarios.listarClientes();
        if (clientes.isEmpty()) {
            System.out.println("Nenhum cliente cadastrado.");
            return;
        }
        System.out.println("Clientes cadastrados:");
        for (Cliente c : clientes) {
            System.out.println("  ID " + c.getId() + " | " + c.getNome()
                    + " | " + c.getTipoDocumento() + ": " + c.getDocumentoFiscal()
                    + " | E-mail: " + c.getEmail()
                    + " | Saldo: " + Console.formatarValor(c.getSaldoConta()));
        }
    }

    private void consultarCliente() {
        String termo = Console.lerTexto(sc, "Informe o ID ou e-mail do cliente: ");
        Cliente cliente = gerenciadorUsuarios.buscarPorId(termo);
        if (cliente == null) {
            Usuario usuario = gerenciadorUsuarios.buscarUsuarioPorEmail(termo);
            if (usuario instanceof Cliente) {
                cliente = (Cliente) usuario;
            }
        }
        if (cliente == null) {
            System.out.println("Cliente não encontrado.");
            return;
        }

        System.out.println("\n--- Ficha do Cliente ---");
        System.out.println("ID: " + cliente.getId() + " | Nome: " + cliente.getNome());
        System.out.println(cliente.getTipoDocumento() + ": " + cliente.getDocumentoFiscal()
                + " | E-mail: " + cliente.getEmail());
        System.out.println("Saldo em conta: " + Console.formatarValor(cliente.getSaldoConta()));

        List<ContratoFrete> contratos = gerenciadorFretes.listarPorCliente(cliente);
        System.out.println("Contratos (" + contratos.size() + "):");
        if (contratos.isEmpty()) {
            System.out.println("  (nenhum contrato)");
        } else {
            for (ContratoFrete cf : contratos) {
                System.out.println("  Contrato #" + cf.getId()
                        + " | Servidor #" + cf.getServidor().getId()
                        + " | Status: " + cf.getStatus()
                        + " | Até " + cf.getDataFim().format(Console.FORMATO_DATA)
                        + " | Valor: " + Console.formatarValor(cf.getValorTotal()));
            }
        }
    }

    private void cadastrarClientePeloGestor() {
        int tipo = Console.lerInteiro(sc, "Tipo de conta (1- Pessoa Física  2- Pessoa Jurídica): ");
        if (tipo != 1 && tipo != 2) {
            System.out.println("Tipo inválido.");
            return;
        }
        String nome = Console.lerTexto(sc, "Nome / Razão Social: ");
        String email = Console.lerTexto(sc, "E-mail: ");
        String senha = Console.lerTexto(sc, "Senha inicial: ");
        try {
            Cliente novo;
            if (tipo == 1) {
                String cpf = Console.lerTexto(sc, "CPF: ");
                novo = gerenciadorUsuarios.cadastrarPessoaFisica(nome, email, senha, cpf);
            } else {
                String cnpj = Console.lerTexto(sc, "CNPJ: ");
                novo = gerenciadorUsuarios.cadastrarPessoaJuridica(nome, email, senha, cnpj);
            }
            System.out.println("Cliente " + novo.getNome() + " cadastrado com ID " + novo.getId() + ".");
        } catch (UsuarioException ue) {
            System.out.println("Erro ao cadastrar: " + ue.getMessage());
        }
    }

    private void listarContratosAtivos() {
        List<ContratoFrete> ativos = gerenciadorFretes.listarContratosAtivos();
        if (ativos.isEmpty()) {
            System.out.println("Nenhum contrato ativo no momento.");
            return;
        }
        System.out.println("Contratos ativos:");
        for (ContratoFrete cf : ativos) {
            System.out.println("  Contrato #" + cf.getId()
                    + " | Cliente: " + cf.getCliente().getNome()
                    + " | Servidor #" + cf.getServidor().getId()
                    + " | Início: " + cf.getDataInicio().format(Console.FORMATO_DATA)
                    + " | Fim: " + cf.getDataFim().format(Console.FORMATO_DATA)
                    + " | Total: " + Console.formatarValor(cf.getValorTotal()));
        }
    }

    private void listarPagamentosGestor() {
        List<Pagamento> pagamentos = gerenciadorPagamentos.getPagamentos();
        if (pagamentos.isEmpty()) {
            System.out.println("Nenhum pagamento registrado.");
            return;
        }
        System.out.println("Pagamentos registrados:");
        for (Pagamento p : pagamentos) {
            double valor = p.getValor();
            if (p.getStatus() == StatusPagamento.APROVADO) {
                valor = p.getValorPago();
            }
            System.out.println("  Pagamento #" + p.getId()
                    + " | Contrato #" + p.getContrato().getId()
                    + " | Cliente: " + p.getCliente().getNome()
                    + " | Status: " + p.getStatus()
                    + " | Valor: " + Console.formatarValor(valor));
        }
    }

    private void emitirRelatorios() {
        System.out.print("1- Máquinas fretadas vs. disponíveis\n2- Faturamento no período\n"
                + "3- Histórico de erros críticos\n0- Voltar\n");
        int opcao = Console.lerInteiro(sc, "Escolha: ");
        switch (opcao) {
            case 1:
                imprimirOcupacao(geradorRelatorios.gerarOcupacao());
                break;
            case 2:
                emitirFaturamento();
                break;
            case 3:
                imprimirErrosCriticos(geradorRelatorios.gerarErrosCriticos());
                break;
            case 0:
                break;
            default:
                System.out.println("Opção inválida!");
        }
    }

    private void imprimirOcupacao(RelatorioOcupacao relatorio) {
        System.out.println();
        System.out.println("=== Relatório: máquinas fretadas vs. disponíveis ===");
        System.out.println("Gerado em " + relatorio.getDataGeracao().format(FORMATO_DATA_HORA));
        System.out.println("Total: " + relatorio.getTotalServidores()
                + " | Fretadas " + relatorio.getContratosAtivos().size()
                + " | Reservadas " + relatorio.getReservados().size()
                + " | Disponíveis " + relatorio.getDisponiveis().size()
                + " | Livres mas indisponíveis " + relatorio.getIndisponiveis().size());
        System.out.println(String.format("Taxa de ocupação: %.1f%%", relatorio.getTaxaOcupacao()));

        System.out.println("Fretadas:");
        if (relatorio.getContratosAtivos().isEmpty()) {
            System.out.println("  (nenhuma)");
        }
        for (ContratoFrete contrato : relatorio.getContratosAtivos()) {
            System.out.println("  #" + contrato.getServidor().getId() + " " + contrato.getServidor().getClass().getSimpleName()
                    + " | Cliente: " + contrato.getCliente().getNome()
                    + " | Contrato " + contrato.getId() + " até " + contrato.getDataFim().format(Console.FORMATO_DATA)
                    + " | " + Console.formatarValor(contrato.getValorTotal()));
        }
        imprimirListaRelatorio("Reservadas (aguardando pagamento):", relatorio.getReservados());
        imprimirListaRelatorio("Disponíveis (RN01: livres e ligadas):", relatorio.getDisponiveis());
        imprimirListaRelatorio("Livres mas indisponíveis:", relatorio.getIndisponiveis());
    }

    private void imprimirListaRelatorio(String titulo, List<Servidor> servidores) {
        System.out.println(titulo);
        if (servidores.isEmpty()) {
            System.out.println("  (nenhuma)");
        }
        for (Servidor servidor : servidores) {
            System.out.println("  " + Console.descreverServidor(servidor) + " | " + servidor.getEstado());
        }
    }

    private void emitirFaturamento() {
        System.out.print("1- Hoje\n2- Últimos 7 dias\n3- Este mês\n4- Escolher datas\n");
        int opcao = Console.lerInteiro(sc, "Período: ");
        LocalDate hoje = LocalDate.now();
        LocalDate inicio;
        LocalDate fim = hoje;
        switch (opcao) {
            case 1:
                inicio = hoje;
                break;
            case 2:
                inicio = hoje.minusDays(6);
                break;
            case 3:
                inicio = hoje.withDayOfMonth(1);
                break;
            case 4:
                inicio = Console.lerData(sc, "Data inicial (dd/mm/aaaa): ");
                fim = Console.lerData(sc, "Data final (dd/mm/aaaa): ");
                break;
            default:
                System.out.println("Opção inválida!");
                return;
        }
        try {
            imprimirFaturamento(geradorRelatorios.gerarFaturamento(inicio, fim));
        } catch (RelatorioException re) {
            System.out.println("Relatório não gerado: " + re.getMessage());
        }
    }

    private void imprimirFaturamento(RelatorioFaturamento relatorio) {
        System.out.println();
        System.out.println("=== Relatório: faturamento de " + relatorio.getInicio().format(Console.FORMATO_DATA)
                + " a " + relatorio.getFim().format(Console.FORMATO_DATA) + " ===");
        System.out.println("Gerado em " + relatorio.getDataGeracao().format(FORMATO_DATA_HORA));
        if (relatorio.getPagamentos().isEmpty()) {
            System.out.println("Nenhum pagamento aprovado no período.");
            return;
        }
        for (Pagamento pagamento : relatorio.getPagamentos()) {
            System.out.println("  " + pagamento.getDataPagamento().format(Console.FORMATO_DATA)
                    + " | Contrato " + pagamento.getContrato().getId()
                    + " | " + pagamento.getCliente().getNome()
                    + " | Servidor #" + pagamento.getContrato().getServidor().getId()
                    + " | " + pagamento.getMetodo().getDescricao()
                    + " | " + Console.formatarValor(pagamento.getValorPago()));
        }
        System.out.println("Pagamentos: " + relatorio.getPagamentos().size()
                + " | Ticket médio: " + Console.formatarValor(relatorio.getTicketMedio()));
        System.out.println("Descontos concedidos (RN04): " + Console.formatarValor(relatorio.getTotalDescontos())
                + " | Juros do cartão: " + Console.formatarValor(relatorio.getTotalAcrescimos()));
        System.out.println("Faturamento total: " + Console.formatarValor(relatorio.getTotalRecebido()));
    }

    private void imprimirErrosCriticos(RelatorioErrosCriticos relatorio) {
        System.out.println();
        System.out.println("=== Relatório: máquinas com erro crítico ===");
        System.out.println("Gerado em " + relatorio.getDataGeracao().format(FORMATO_DATA_HORA));
        if (relatorio.getServidores().isEmpty()) {
            System.out.println("Nenhum erro crítico registrado.");
            return;
        }
        for (Servidor servidor : relatorio.getServidores()) {
            List<Alerta> alertas = relatorio.listarAlertasDe(servidor);
            String linha = "#" + servidor.getId() + " " + servidor.getClass().getSimpleName()
                    + " | " + alertas.size() + " erro(s) crítico(s)";
            if (gerenciadorServidores.buscarPorId(servidor.getId()) == null) {
                linha += " | removido do inventário";
            } else {
                linha += " | agora " + servidor.getEstado();
            }
            System.out.println(linha);
            for (Alerta alerta : alertas) {
                System.out.println("    " + alerta.getDataHora().format(FORMATO_DATA_HORA) + " | " + alerta.getDescricao());
            }
        }
        System.out.println("Total: " + relatorio.getAlertas().size() + " erro(s) crítico(s) em "
                + relatorio.getServidores().size() + " máquina(s).");
    }

    private void atenderChamados() {
        List<Chamado> lista = gerenciadorChamados.listarAbertos();
        int opcao = Console.lerInteiro(sc, "1- Chamados abertos\n2- Todos os chamados\n0- Voltar\nEscolha: ");
        if (opcao == 2) {
            lista = gerenciadorChamados.getChamados();
        } else if (opcao != 1) {
            return;
        }
        if (lista.isEmpty()) {
            System.out.println("Nenhum chamado.");
            return;
        }
        for (Chamado chamado : lista) {
            String linha = Console.descreverChamado(chamado) + " | " + chamado.getCliente().getNome();
            if (chamado.estaAguardandoGestor()) {
                linha += " [aguardando resposta]";
            }
            System.out.println(linha);
        }

        int id = Console.lerInteiro(sc, "Id do chamado (0 para voltar): ");
        Chamado chamado = gerenciadorChamados.buscarPorId(id);
        if (chamado == null) {
            return;
        }
        Console.imprimirConversa(chamado);
        if (!chamado.estaAberto()) {
            return;
        }
        int acao = Console.lerInteiro(sc, "1- Responder\n2- Resolver chamado\n0- Voltar\nEscolha: ");
        try {
            if (acao == 1) {
                gerenciadorChamados.responder(chamado, gestor, Console.lerTexto(sc, "Mensagem: "));
                System.out.println("Resposta enviada.");
            } else if (acao == 2) {
                gerenciadorChamados.resolver(chamado, gestor, Console.lerTexto(sc, "Mensagem final ao cliente: "));
                System.out.println("Chamado " + chamado.getId() + " resolvido.");
            }
        } catch (ChamadoException ce) {
            System.out.println("Não foi possível: " + ce.getMessage());
        }
    }

    private void emDesenvolvimento(String requisito) {
        System.out.println("Em desenvolvimento (" + requisito + ").");
    }

    private void salvarDados() {
        try {
            arquivoDados.salvar();
        } catch (PersistenciaException pe) {
            System.out.println("[!] Não foi possível salvar os dados: " + pe.getMessage());
        }
    }
}
