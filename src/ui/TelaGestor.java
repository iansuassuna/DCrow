package ui;

import autenticacao.Autenticador;
import chamados.Chamado;
import chamados.ChamadoException;
import chamados.GerenciadorChamados;
import controle.ControleRemoto;
import controle.ControleRemotoException;
import fretes.ContratoFrete;
import fretes.GerenciadorFretes;
import monitoramento.Alerta;
import monitoramento.ComparadorPorDataHora;
import monitoramento.GerenciadorAlertas;
import monitoramento.MonitorServidores;
import monitoramento.RegistroHistorico;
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
import usuarios.Cliente;
import usuarios.GerenciadorUsuarios;
import usuarios.Gestor;
import usuarios.UsuarioException;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// RF06.1: Painel do Gestor em janela. Tem tudo o que o PainelGestor (console) tem:
// monitoramento, controle remoto, alertas, chamados, servidores e racks, clientes,
// contratos, pagamentos e relatórios.
public class TelaGestor extends Tela {
    private static final int SEGUNDOS_ENTRE_CICLOS = 3;

    // Rótulos dos formulários de servidor (mesmas perguntas do PainelGestor.cadastrarServidor).
    private static final String[] CAMPOS_SERVIDOR = {"Modelo da CPU:", "Memória RAM (GB):", "Armazenamento (GB):",
            "Sistema operacional:", "Valor da diária (R$):"};
    private static final String[] CAMPOS_EDICAO = {"Modelo da CPU:", "Memória RAM (GB):", "Armazenamento total (GB):",
            "Valor da diária (R$):"};
    private static final String[] CAMPOS_GPU = {"Quantidade de GPUs:", "Modelo da GPU:", "VRAM por GPU (GB):",
            "Núcleos CUDA:", "Potência máxima (W):"};
    private static final String[] CAMPOS_STORAGE = {"Quantidade de discos:", "Tipo de disco (ex.: SSD):",
            "Nível de RAID (ex.: RAID 10):", "IOPS máximo:", "Capacidade útil (GB):"};

    private final Gestor gestor;
    private final GerenciadorServidores gerenciadorServidores;
    private final GerenciadorUsuarios gerenciadorUsuarios;
    private final GerenciadorFretes gerenciadorFretes;
    private final GerenciadorPagamentos gerenciadorPagamentos;
    private final GerenciadorAlertas gerenciadorAlertas;
    private final MonitorServidores monitor;
    private final ControleRemoto controleRemoto;
    private final GerenciadorChamados gerenciadorChamados;
    private final GeradorRelatorios geradorRelatorios;
    private final ArquivoDados arquivoDados;
    private final Autenticador autenticador;

    private final JLabel resumo = new JLabel();
    private final Tabela tabelaServidores = new Tabela("Id", "Tipo", "Estado", "Status", "CPU %", "RAM %",
            "Disco %", "Temp. °C", "SO", "Cliente");
    private final Tabela tabelaAlertas = new Tabela("Data/hora", "Nível", "Servidor", "Tipo", "Mensagem");
    private final Tabela tabelaChamados = new Tabela("Id", "Status", "Tipo", "Servidor", "Cliente", "Assunto",
            "Aguardando resposta");
    private final Tabela tabelaInventario = new Tabela("Id", "Tipo", "Rack", "CPU", "RAM (GB)", "Armaz. (GB)",
            "Especificações", "SO", "Diária", "Estado", "Status");
    private final Tabela tabelaRacks = new Tabela("Id", "Nome", "Localização", "Ocupação", "Vagas livres");
    private final Tabela tabelaClientes = new Tabela("Id", "Nome", "Documento", "E-mail", "Saldo", "Contratos");
    private final Tabela tabelaContratos = new Tabela("Contrato", "Cliente", "Servidor", "Início", "Fim", "Dias",
            "Total", "Status");
    private final Tabela tabelaPagamentos = new Tabela("Pagamento", "Contrato", "Cliente", "Valor", "Vencimento",
            "Status", "Forma", "Pago em");
    private final JTextArea areaRelatorio = new JTextArea();

    // Guardam o objeto de cada linha, na mesma ordem da tabela.
    // A lista de servidores serve para as duas tabelas de servidores (Monitoramento e Servidores).
    private List<Servidor> servidoresNaTabela = new ArrayList<>();
    private List<Chamado> chamadosNaTabela = new ArrayList<>();
    private List<Rack> racksNaTabela = new ArrayList<>();
    private List<Cliente> clientesNaTabela = new ArrayList<>();

    private final Timer timer;

    public TelaGestor(Gestor gestor, GerenciadorServidores gerenciadorServidores,
                      GerenciadorUsuarios gerenciadorUsuarios, GerenciadorFretes gerenciadorFretes,
                      GerenciadorPagamentos gerenciadorPagamentos, GerenciadorAlertas gerenciadorAlertas,
                      MonitorServidores monitor, ControleRemoto controleRemoto,
                      GeradorRelatorios geradorRelatorios, GerenciadorChamados gerenciadorChamados,
                      ArquivoDados arquivoDados, Autenticador autenticador) {
        super("DCrow — Painel do Gestor — " + gestor.getNome(), 1150, 620);
        this.gestor = gestor;
        this.gerenciadorServidores = gerenciadorServidores;
        this.gerenciadorUsuarios = gerenciadorUsuarios;
        this.gerenciadorFretes = gerenciadorFretes;
        this.gerenciadorPagamentos = gerenciadorPagamentos;
        this.gerenciadorAlertas = gerenciadorAlertas;
        this.monitor = monitor;
        this.controleRemoto = controleRemoto;
        this.gerenciadorChamados = gerenciadorChamados;
        this.geradorRelatorios = geradorRelatorios;
        this.arquivoDados = arquivoDados;
        this.autenticador = autenticador;

        JPanel topo = criarTopo("Painel do Gestor — " + gestor.getNome(), resumo, criarBotao("Sair", this::dispose));

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Monitoramento", criarAba(tabelaServidores,
                criarBotao("Ligar", () -> executarComando("Ligar")),
                criarBotao("Desligar", () -> executarComando("Desligar")),
                criarBotao("Reiniciar", () -> executarComando("Reiniciar")),
                criarBotao("Formatar", () -> executarComando("Formatar")),
                criarBotao("Manutenção", () -> executarComando("Manutenção")),
                criarBotao("Retirar da manutenção", () -> executarComando("Retirar da manutenção")),
                criarBotao("Simular temperatura", this::simularTemperatura),
                criarBotao("Simular falha", this::simularFalha),
                criarBotao("Histórico", this::mostrarHistorico)));
        abas.addTab("Alertas", criarAba(tabelaAlertas,
                criarBotao("Marcar todos como lidos", this::marcarAlertasComoLidos)));
        abas.addTab("Chamados", criarAba(tabelaChamados,
                criarBotao("Ver conversa", this::verConversa),
                criarBotao("Responder", this::responderChamado),
                criarBotao("Resolver", this::resolverChamado)));
        abas.addTab("Servidores", criarAba(tabelaInventario,
                criarBotao("Cadastrar servidor", this::cadastrarServidor),
                criarBotao("Editar servidor", this::editarServidor),
                criarBotao("Mover de rack", this::moverServidor),
                criarBotao("Remover servidor", this::removerServidor)));
        abas.addTab("Racks", criarAba(tabelaRacks,
                criarBotao("Cadastrar rack", this::cadastrarRack),
                criarBotao("Remover rack", this::removerRack)));
        abas.addTab("Clientes", criarAba(tabelaClientes,
                criarBotao("Cadastrar cliente", this::cadastrarCliente),
                criarBotao("Ver ficha", this::verFichaCliente)));
        abas.addTab("Contratos", criarAba(tabelaContratos));
        abas.addTab("Pagamentos", criarAba(tabelaPagamentos));
        areaRelatorio.setEditable(false);
        areaRelatorio.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        areaRelatorio.setText("Escolha um relatório nos botões abaixo.");
        abas.addTab("Relatórios", criarAba(areaRelatorio,
                criarBotao("Ocupação (fretadas vs. disponíveis)", this::relatorioOcupacao),
                criarBotao("Faturamento", this::relatorioFaturamento),
                criarBotao("Erros críticos", this::relatorioErrosCriticos)));

        add(topo, BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);

        // Monitoramento em tempo real: a cada poucos segundos gera novas leituras e atualiza a tela.
        timer = new Timer(SEGUNDOS_ENTRE_CICLOS * 1000, e -> executarCiclo());
        timer.start();
        atualizar();
    }

    private void executarCiclo() {
        gerenciadorFretes.encerrarVencidos();
        gerenciadorPagamentos.expirarVencidos();
        monitor.executarCiclo();
        salvarDados();
        atualizar();
    }

    private void atualizar() {
        atualizarResumo();
        atualizarServidores();
        atualizarAlertas();
        atualizarChamados();
        atualizarInventario(); // depois de atualizarServidores, porque usa a mesma lista
        atualizarRacks();
        atualizarClientes();
        atualizarContratos();
        atualizarPagamentos();
    }

    private void atualizarResumo() {
        int criticos = gerenciadorAlertas.contarCriticosNaoLidos();
        resumo.setText("Servidores: " + gerenciadorServidores.getServidores().size()
                + "  |  Ligados: " + gerenciadorServidores.listarPorEstado(EstadoOperacional.LIGADO).size()
                + "  |  Erro: " + gerenciadorServidores.listarPorEstado(EstadoOperacional.ERRO).size()
                + "  |  Alertas não lidos: " + gerenciadorAlertas.listarNaoLidos().size()
                + " (" + criticos + " críticos)"
                + "  |  Chamados aguardando resposta: " + gerenciadorChamados.contarAguardandoGestor());
        if (criticos > 0) {
            resumo.setForeground(COR_ALERTA_TOPO);
        } else {
            resumo.setForeground(COR_TEXTO_TOPO);
        }
    }

    private void atualizarServidores() {
        servidoresNaTabela = gerenciadorServidores.getServidores();
        tabelaServidores.limpar();
        for (Servidor servidor : servidoresNaTabela) {
            String cliente = "";
            if (servidor.getCliente() != null) {
                cliente = servidor.getCliente().getNome();
            }
            tabelaServidores.adicionarLinha(servidor.getId(), servidor.getClass().getSimpleName(),
                    servidor.getEstado(), servidor.getStatus(),
                    formatar(servidor.getUsoCpu()), formatar(servidor.getPercentualMemoriaRAM()),
                    formatar(servidor.getPercentualArmazenamento()), formatar(servidor.getTemperatura()),
                    servidor.getSistemaOperacional(), cliente);
        }
    }

    private void atualizarAlertas() {
        tabelaAlertas.limpar();
        for (Alerta alerta : gerenciadorAlertas.listarNaoLidos()) {
            tabelaAlertas.adicionarLinha(alerta.getDataHora().format(Console.FORMATO_DATA_HORA), alerta.getNivel(),
                    "#" + alerta.getServidor().getId(), alerta.getTipo(), alerta.getMensagem());
        }
    }

    private void atualizarChamados() {
        chamadosNaTabela = gerenciadorChamados.getChamados();
        tabelaChamados.limpar();
        for (Chamado chamado : chamadosNaTabela) {
            String aguardando = "";
            if (chamado.estaAguardandoGestor()) {
                aguardando = "SIM";
            }
            tabelaChamados.adicionarLinha(chamado.getId(), chamado.getStatus(), chamado.getTipo(),
                    "#" + chamado.getServidor().getId(), chamado.getCliente().getNome(), chamado.getAssunto(), aguardando);
        }
    }

    // Serve para as duas tabelas de servidores, porque as duas usam a lista servidoresNaTabela.
    private Servidor servidorSelecionado(Tabela tabela) {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            mostrarErro("Selecione um servidor na tabela.");
            return null;
        }
        return servidoresNaTabela.get(linha);
    }

    private Chamado chamadoSelecionado() {
        int linha = tabelaChamados.getSelectedRow();
        if (linha < 0) {
            mostrarErro("Selecione um chamado na tabela.");
            return null;
        }
        return chamadosNaTabela.get(linha);
    }

    // RF02.2: mesmo fluxo do PainelGestor.controlarRemotamente(), mas com botões.
    private void executarComando(String comando) {
        Servidor servidor = servidorSelecionado(tabelaServidores);
        if (servidor == null) {
            return;
        }
        boolean afetaCliente = comando.equals("Desligar") || comando.equals("Reiniciar") || comando.equals("Manutenção");
        if (afetaCliente && servidor.getCliente() != null) {
            if (!confirmar("O servidor está com o cliente " + servidor.getCliente().getNome()
                    + " (" + servidor.getStatus() + "). Continuar?")) {
                return;
            }
        }

        try {
            switch (comando) {
                case "Ligar":
                    controleRemoto.ligar(servidor, gestor);
                    break;
                case "Desligar":
                    controleRemoto.desligar(servidor, gestor);
                    break;
                case "Reiniciar":
                    controleRemoto.reiniciar(servidor, gestor);
                    break;
                case "Formatar":
                    controleRemoto.verificarSePodeFormatar(servidor);
                    String novoSistema = lerTexto("Novo sistema operacional:");
                    if (novoSistema == null || !confirmar("Formatar o servidor #" + servidor.getId()
                            + " apagando todos os dados e instalar " + novoSistema + "?")) {
                        return;
                    }
                    controleRemoto.formatar(servidor, novoSistema, gestor);
                    break;
                case "Manutenção":
                    controleRemoto.colocarEmManutencao(servidor, gestor);
                    break;
                case "Retirar da manutenção":
                    controleRemoto.retirarDaManutencao(servidor, gestor);
                    break;
                default:
                    return;
            }
            mostrar("Comando executado. Servidor #" + servidor.getId() + " agora está " + servidor.getEstado() + ".");
        } catch (ControleRemotoException cre) {
            mostrarErro("Comando recusado: " + cre.getMessage());
        }
        salvarDados();
        atualizar();
    }

    // Teste da RN03: força uma temperatura (95 °C ou mais desliga o servidor).
    private void simularTemperatura() {
        Servidor servidor = servidorSelecionado(tabelaServidores);
        if (servidor == null) {
            return;
        }
        if (!servidor.estaLigado()) {
            mostrarErro("O servidor #" + servidor.getId() + " está " + servidor.getEstado() + ".");
            return;
        }
        Integer temperatura = lerInteiro("Temperatura (°C):");
        if (temperatura == null) {
            return;
        }
        monitor.simularTemperatura(servidor, temperatura);
        if (!servidor.estaLigado()) {
            mostrar("Servidor #" + servidor.getId() + " desligado automaticamente (RN03).");
        }
        salvarDados();
        atualizar();
    }

    // Coloca o servidor no estado ERRO. Servidor desligado não pode falhar: simularFalha lança exceção.
    private void simularFalha() {
        Servidor servidor = servidorSelecionado(tabelaServidores);
        if (servidor == null) {
            return;
        }
        try {
            monitor.simularFalha(servidor);
            mostrar("Falha simulada. Servidor #" + servidor.getId() + " agora está " + servidor.getEstado() + ".");
        } catch (IllegalStateException ise) {
            mostrarErro(ise.getMessage());
        }
        salvarDados();
        atualizar();
    }

    private void mostrarHistorico() {
        Servidor servidor = servidorSelecionado(tabelaServidores);
        if (servidor == null) {
            return;
        }
        List<RegistroHistorico> historico = new ArrayList<>();
        historico.addAll(gerenciadorAlertas.listarPor(servidor));
        historico.addAll(controleRemoto.listarPor(servidor));
        Collections.sort(historico, new ComparadorPorDataHora());

        String texto = "";
        for (RegistroHistorico registro : historico) {
            texto += "[" + registro.getDataHora().format(Console.FORMATO_DATA_HORA) + "] " + registro.getDescricao() + "\n";
        }
        if (historico.isEmpty()) {
            texto = "Nenhum registro.";
        }
        mostrarTexto("Histórico do servidor #" + servidor.getId(), texto);
    }

    private void marcarAlertasComoLidos() {
        gerenciadorAlertas.marcarTodosComoLidos();
        salvarDados();
        atualizar();
    }

    private void verConversa() {
        Chamado chamado = chamadoSelecionado();
        if (chamado != null) {
            mostrarTexto("Chamado " + chamado.getId(), Console.descreverConversa(chamado));
        }
    }

    private void responderChamado() {
        Chamado chamado = chamadoSelecionado();
        if (chamado == null) {
            return;
        }
        String texto = lerTexto(Console.descreverConversa(chamado) + "\n\nSua resposta:");
        if (texto == null) {
            return;
        }
        try {
            gerenciadorChamados.responder(chamado, gestor, texto);
            mostrar("Resposta enviada.");
        } catch (ChamadoException ce) {
            mostrarErro("Não foi possível: " + ce.getMessage());
        }
        salvarDados();
        atualizar();
    }

    private void resolverChamado() {
        Chamado chamado = chamadoSelecionado();
        if (chamado == null) {
            return;
        }
        String texto = lerTexto("Mensagem final ao cliente:");
        if (texto == null) {
            return;
        }
        try {
            gerenciadorChamados.resolver(chamado, gestor, texto);
            mostrar("Chamado " + chamado.getId() + " resolvido.");
        } catch (ChamadoException ce) {
            mostrarErro("Não foi possível: " + ce.getMessage());
        }
        salvarDados();
        atualizar();
    }

    // ===================== Aba Servidores (RF01) =====================

    private void atualizarInventario() {
        tabelaInventario.limpar();
        for (Servidor servidor : servidoresNaTabela) {
            String rack = "sem rack";
            if (servidor.getRack() != null) {
                rack = servidor.getRack().getNome();
            }
            tabelaInventario.adicionarLinha(servidor.getId(), servidor.getClass().getSimpleName(), rack,
                    servidor.getModeloCpu(), servidor.getMemoriaRAMGB(), servidor.getArmazenamentoTotalGB(),
                    descreverEspecificacoes(servidor), servidor.getSistemaOperacional(),
                    Console.formatarValor(servidor.getValorDiaria()), servidor.getEstado(), servidor.getStatus());
        }
    }

    // Os campos que só existem em ServidorGPU e ServidorStorage.
    private String descreverEspecificacoes(Servidor servidor) {
        if (servidor instanceof ServidorGPU) {
            ServidorGPU gpu = (ServidorGPU) servidor;
            return gpu.getQuantidadeGPUs() + "x " + gpu.getModeloGPU() + " (" + gpu.getMemoriaVRAM() + " GB)";
        }
        if (servidor instanceof ServidorStorage) {
            ServidorStorage storage = (ServidorStorage) servidor;
            return storage.getQtdDiscos() + "x " + storage.getTipoDisco() + " " + storage.getNivelRaid();
        }
        return "";
    }

    private void cadastrarServidor() {
        List<Rack> racksComVaga = new ArrayList<>();
        for (Rack rack : gerenciadorServidores.getRacks()) {
            if (!rack.estaCheio()) {
                racksComVaga.add(rack);
            }
        }
        if (racksComVaga.isEmpty()) {
            mostrarErro("Não há vaga em nenhum rack. Cadastre um rack antes.");
            return;
        }
        int tipo = escolher("Tipo do servidor:", new String[]{"Dedicado", "GPU", "Storage"});
        if (tipo < 0) {
            return;
        }
        int posicaoRack = escolher("Rack:", descreverRacks(racksComVaga));
        if (posicaoRack < 0) {
            return;
        }
        String[] dados = lerFormulario("Novo servidor", CAMPOS_SERVIDOR);
        if (dados == null) {
            return;
        }

        try {
            String modeloCpu = dados[0];
            double memoriaRAMGB = converterDecimal(dados[1]);
            double armazenamentoGB = converterDecimal(dados[2]);
            String sistemaOperacional = dados[3];
            double diaria = converterDecimal(dados[4]);

            Servidor servidor;
            if (tipo == 0) {
                servidor = new ServidorDedicado(modeloCpu, 0, 0, armazenamentoGB, 0,
                        EstadoOperacional.LIGADO, sistemaOperacional, memoriaRAMGB);
            } else if (tipo == 1) {
                String[] gpu = lerFormulario("Especificações de GPU", CAMPOS_GPU);
                if (gpu == null) {
                    return;
                }
                servidor = new ServidorGPU(modeloCpu, 0, 0, armazenamentoGB, 0,
                        EstadoOperacional.LIGADO, sistemaOperacional, memoriaRAMGB,
                        Integer.parseInt(gpu[0]), gpu[1], converterDecimal(gpu[2]),
                        Integer.parseInt(gpu[3]), converterDecimal(gpu[4]));
            } else {
                String[] storage = lerFormulario("Especificações de Storage", CAMPOS_STORAGE);
                if (storage == null) {
                    return;
                }
                servidor = new ServidorStorage(modeloCpu, 0, 0, armazenamentoGB, 0,
                        EstadoOperacional.LIGADO, sistemaOperacional, memoriaRAMGB,
                        Integer.parseInt(storage[0]), storage[1], storage[2],
                        converterDecimal(storage[3]), converterDecimal(storage[4]));
            }
            servidor.setValorDiaria(diaria);

            Rack rack = racksComVaga.get(posicaoRack);
            gerenciadorServidores.adicionarServidor(servidor, rack);
            mostrar("Servidor #" + servidor.getId() + " cadastrado no rack " + rack.getNome() + ".");
        } catch (NumberFormatException nfe) {
            mostrarErro("Digite números válidos nos campos numéricos.");
        } catch (IllegalArgumentException iae) {
            mostrarErro("Operação recusada: " + iae.getMessage());
        } catch (InventarioException ie) {
            mostrarErro("Operação recusada: " + ie.getMessage());
        }
        salvarDados();
        atualizar();
    }

    // RF01.1: os campos já vêm preenchidos com os valores atuais.
    private void editarServidor() {
        Servidor servidor = servidorSelecionado(tabelaInventario);
        if (servidor == null) {
            return;
        }
        String[] atuais = {servidor.getModeloCpu(), String.valueOf(servidor.getMemoriaRAMGB()),
                String.valueOf(servidor.getArmazenamentoTotalGB()), String.valueOf(servidor.getValorDiaria())};
        String[] dados = lerFormulario("Editar servidor #" + servidor.getId(), CAMPOS_EDICAO, atuais);
        if (dados == null) {
            return;
        }

        try {
            // Primeiro converte tudo; só depois altera, para não salvar pela metade se um número estiver errado.
            double memoriaRAMGB = converterDecimal(dados[1]);
            double armazenamentoGB = converterDecimal(dados[2]);
            double diaria = converterDecimal(dados[3]);

            if (servidor instanceof ServidorGPU) {
                ServidorGPU gpu = (ServidorGPU) servidor;
                String[] atuaisGPU = {String.valueOf(gpu.getQuantidadeGPUs()), gpu.getModeloGPU(),
                        String.valueOf(gpu.getMemoriaVRAM()), String.valueOf(gpu.getNucleosCUDA()),
                        String.valueOf(gpu.getPotenciaMaxima())};
                String[] novos = lerFormulario("Especificações de GPU", CAMPOS_GPU, atuaisGPU);
                if (novos == null) {
                    return;
                }
                gpu.atualizarEspecificacoes(Integer.parseInt(novos[0]), novos[1], converterDecimal(novos[2]),
                        Integer.parseInt(novos[3]), converterDecimal(novos[4]));
            } else if (servidor instanceof ServidorStorage) {
                ServidorStorage storage = (ServidorStorage) servidor;
                String[] atuaisStorage = {String.valueOf(storage.getQtdDiscos()), storage.getTipoDisco(),
                        storage.getNivelRaid(), String.valueOf(storage.getIopsMaximo()),
                        String.valueOf(storage.getCapacidadeUtilDisponivel())};
                String[] novos = lerFormulario("Especificações de Storage", CAMPOS_STORAGE, atuaisStorage);
                if (novos == null) {
                    return;
                }
                storage.atualizarEspecificacoes(Integer.parseInt(novos[0]), novos[1], novos[2],
                        converterDecimal(novos[3]), converterDecimal(novos[4]));
            }

            servidor.setModeloCpu(dados[0]);
            servidor.setMemoriaRAMGB(memoriaRAMGB);
            servidor.setArmazenamentoTotalGB(armazenamentoGB);
            servidor.setValorDiaria(diaria);
            mostrar("Servidor #" + servidor.getId() + " atualizado! Contratos antigos mantêm a diária anterior.");
        } catch (NumberFormatException nfe) {
            mostrarErro("Digite números válidos nos campos numéricos.");
        } catch (IllegalArgumentException iae) {
            mostrarErro("Erro ao atualizar: " + iae.getMessage());
        }
        salvarDados();
        atualizar();
    }

    private void moverServidor() {
        Servidor servidor = servidorSelecionado(tabelaInventario);
        if (servidor == null) {
            return;
        }
        List<Rack> racks = gerenciadorServidores.getRacks();
        if (racks.isEmpty()) {
            mostrarErro("Nenhum rack cadastrado.");
            return;
        }
        int posicao = escolher("Mover o servidor #" + servidor.getId() + " para qual rack?", descreverRacks(racks));
        if (posicao < 0) {
            return;
        }
        Rack destino = racks.get(posicao);
        try {
            gerenciadorServidores.moverParaRack(servidor, destino);
            mostrar("Servidor #" + servidor.getId() + " movido para o rack " + destino.getNome() + ".");
        } catch (InventarioException ie) {
            mostrarErro("Operação recusada: " + ie.getMessage());
        }
        salvarDados();
        atualizar();
    }

    private void removerServidor() {
        Servidor servidor = servidorSelecionado(tabelaInventario);
        if (servidor == null) {
            return;
        }
        if (!confirmar("Remover o servidor #" + servidor.getId() + " do data center?")) {
            return;
        }
        try {
            controleRemoto.removerServidor(servidor, gestor);
            mostrar("Servidor #" + servidor.getId() + " removido.");
        } catch (ControleRemotoException cre) {
            mostrarErro("Operação recusada: " + cre.getMessage());
        }
        salvarDados();
        atualizar();
    }

    // ===================== Aba Racks (RF01) =====================

    private void atualizarRacks() {
        racksNaTabela = gerenciadorServidores.getRacks();
        tabelaRacks.limpar();
        for (Rack rack : racksNaTabela) {
            tabelaRacks.adicionarLinha(rack.getId(), rack.getNome(), rack.getLocalizacao(),
                    rack.getServidores().size() + "/" + rack.getCapacidade(), rack.getVagasLivres());
        }
    }

    // Texto de cada rack para as listas de escolha.
    private String[] descreverRacks(List<Rack> racks) {
        String[] descricoes = new String[racks.size()];
        for (int i = 0; i < racks.size(); i++) {
            Rack rack = racks.get(i);
            descricoes[i] = rack.getNome() + " (" + rack.getLocalizacao() + ") — vagas livres: " + rack.getVagasLivres();
        }
        return descricoes;
    }

    private void cadastrarRack() {
        String[] dados = lerFormulario("Novo rack",
                new String[]{"Nome (ex.: A1):", "Localização (ex.: Sala 1):", "Capacidade (servidores):"});
        if (dados == null) {
            return;
        }
        try {
            Rack rack = gerenciadorServidores.criarRack(dados[0], dados[1], Integer.parseInt(dados[2]));
            mostrar("Rack " + rack.getNome() + " cadastrado com id " + rack.getId() + ".");
        } catch (NumberFormatException nfe) {
            mostrarErro("A capacidade precisa ser um número inteiro.");
        } catch (InventarioException ie) {
            mostrarErro("Operação recusada: " + ie.getMessage());
        }
        salvarDados();
        atualizar();
    }

    private void removerRack() {
        int linha = tabelaRacks.getSelectedRow();
        if (linha < 0) {
            mostrarErro("Selecione um rack na tabela.");
            return;
        }
        Rack rack = racksNaTabela.get(linha);
        if (!confirmar("Remover o rack " + rack.getNome() + "?")) {
            return;
        }
        try {
            gerenciadorServidores.removerRack(rack);
            mostrar("Rack " + rack.getNome() + " removido.");
        } catch (InventarioException ie) {
            mostrarErro("Operação recusada: " + ie.getMessage());
        }
        salvarDados();
        atualizar();
    }

    // ===================== Aba Clientes (RF03.1) =====================

    private void atualizarClientes() {
        clientesNaTabela = gerenciadorUsuarios.listarClientes();
        tabelaClientes.limpar();
        for (Cliente cliente : clientesNaTabela) {
            tabelaClientes.adicionarLinha(cliente.getId(), cliente.getNome(),
                    cliente.getTipoDocumento() + ": " + cliente.getDocumentoFiscal(), cliente.getEmail(),
                    Console.formatarValor(cliente.getSaldoConta()), gerenciadorFretes.listarPorCliente(cliente).size());
        }
    }

    // Mesmo cadastro do PainelGestor.cadastrarClientePeloGestor, num formulário só.
    private void cadastrarCliente() {
        int tipo = escolher("Tipo de conta:", new String[]{"Pessoa Física", "Pessoa Jurídica"});
        if (tipo < 0) {
            return;
        }
        boolean pessoaFisica = tipo == 0;
        String[] rotulos = {"Razão Social:", "CNPJ:", "E-mail:", "Senha inicial:"};
        if (pessoaFisica) {
            rotulos = new String[]{"Nome:", "CPF:", "E-mail:", "Senha inicial:"};
        }
        String[] dados = lerFormulario("Novo cliente", rotulos);
        if (dados == null) {
            return;
        }
        try {
            Cliente novo;
            if (pessoaFisica) {
                novo = gerenciadorUsuarios.cadastrarPessoaFisica(dados[0], dados[2], dados[3], dados[1]);
            } else {
                novo = gerenciadorUsuarios.cadastrarPessoaJuridica(dados[0], dados[2], dados[3], dados[1]);
            }
            mostrar("Cliente " + novo.getNome() + " cadastrado com ID " + novo.getId() + ".");
        } catch (UsuarioException ue) {
            mostrarErro("Erro ao cadastrar: " + ue.getMessage());
        }
        salvarDados();
        atualizar();
    }

    // Mesma ficha do PainelGestor.consultarCliente, com os pagamentos também.
    private void verFichaCliente() {
        int linha = tabelaClientes.getSelectedRow();
        if (linha < 0) {
            mostrarErro("Selecione um cliente na tabela.");
            return;
        }
        Cliente cliente = clientesNaTabela.get(linha);
        String texto = "ID: " + cliente.getId() + " | Nome: " + cliente.getNome() + "\n"
                + cliente.getTipoDocumento() + ": " + cliente.getDocumentoFiscal() + " | E-mail: " + cliente.getEmail() + "\n"
                + "Saldo em conta: " + Console.formatarValor(cliente.getSaldoConta()) + "\n\n";

        List<ContratoFrete> contratos = gerenciadorFretes.listarPorCliente(cliente);
        texto += "Contratos (" + contratos.size() + "):\n";
        for (ContratoFrete contrato : contratos) {
            texto += "  Contrato #" + contrato.getId() + " | Servidor #" + contrato.getServidor().getId()
                    + " | " + contrato.getStatus() + " | até " + contrato.getDataFim().format(Console.FORMATO_DATA)
                    + " | " + Console.formatarValor(contrato.getValorTotal()) + "\n";
        }

        List<Pagamento> pagamentos = gerenciadorPagamentos.listarPorCliente(cliente);
        texto += "\nPagamentos (" + pagamentos.size() + "):\n";
        for (Pagamento pagamento : pagamentos) {
            texto += "  Pagamento #" + pagamento.getId() + " | Contrato #" + pagamento.getContrato().getId()
                    + " | " + pagamento.getStatus() + " | " + Console.formatarValor(valorDoPagamento(pagamento)) + "\n";
        }
        mostrarTexto("Ficha do cliente " + cliente.getNome(), texto);
    }

    // ===================== Abas Contratos e Pagamentos =====================

    private void atualizarContratos() {
        tabelaContratos.limpar();
        for (ContratoFrete contrato : gerenciadorFretes.getContratos()) {
            tabelaContratos.adicionarLinha(contrato.getId(), contrato.getCliente().getNome(),
                    "#" + contrato.getServidor().getId(), contrato.getDataInicio().format(Console.FORMATO_DATA),
                    contrato.getDataFim().format(Console.FORMATO_DATA), contrato.getDias(),
                    Console.formatarValor(contrato.getValorTotal()), contrato.getStatus());
        }
    }

    private void atualizarPagamentos() {
        tabelaPagamentos.limpar();
        for (Pagamento pagamento : gerenciadorPagamentos.getPagamentos()) {
            String forma = "";
            if (pagamento.getMetodo() != null) {
                forma = pagamento.getMetodo().getDescricao();
            }
            String pagoEm = "";
            if (pagamento.getDataPagamento() != null) {
                pagoEm = pagamento.getDataPagamento().format(Console.FORMATO_DATA);
            }
            tabelaPagamentos.adicionarLinha(pagamento.getId(), pagamento.getContrato().getId(),
                    pagamento.getCliente().getNome(), Console.formatarValor(valorDoPagamento(pagamento)),
                    pagamento.getDataVencimento().format(Console.FORMATO_DATA), pagamento.getStatus(), forma, pagoEm);
        }
    }

    // Pagamento aprovado mostra o que foi pago de verdade (com juros do cartão); os outros, o valor cobrado.
    private double valorDoPagamento(Pagamento pagamento) {
        if (pagamento.getStatus() == StatusPagamento.APROVADO) {
            return pagamento.getValorPago();
        }
        return pagamento.getValor();
    }

    // ===================== Aba Relatórios (RF06.2) =====================
    // Mesmo conteúdo dos relatórios do PainelGestor, montado como texto e mostrado na aba.

    private void relatorioOcupacao() {
        RelatorioOcupacao relatorio = geradorRelatorios.gerarOcupacao();
        String texto = "=== Relatório: máquinas fretadas vs. disponíveis ===\n"
                + "Gerado em " + relatorio.getDataGeracao().format(Console.FORMATO_DATA_HORA) + "\n\n"
                + "Total: " + relatorio.getTotalServidores()
                + " | Fretadas " + relatorio.getContratosAtivos().size()
                + " | Reservadas " + relatorio.getReservados().size()
                + " | Disponíveis " + relatorio.getDisponiveis().size()
                + " | Livres mas indisponíveis " + relatorio.getIndisponiveis().size() + "\n"
                + String.format("Taxa de ocupação: %.1f%%", relatorio.getTaxaOcupacao()) + "\n\n";

        texto += "Fretadas:\n";
        if (relatorio.getContratosAtivos().isEmpty()) {
            texto += "  (nenhuma)\n";
        }
        for (ContratoFrete contrato : relatorio.getContratosAtivos()) {
            texto += "  #" + contrato.getServidor().getId() + " " + contrato.getServidor().getClass().getSimpleName()
                    + " | Cliente: " + contrato.getCliente().getNome()
                    + " | Contrato " + contrato.getId() + " até " + contrato.getDataFim().format(Console.FORMATO_DATA)
                    + " | " + Console.formatarValor(contrato.getValorTotal()) + "\n";
        }
        texto += descreverListaDoRelatorio("Reservadas (aguardando pagamento):", relatorio.getReservados());
        texto += descreverListaDoRelatorio("Disponíveis (RN01: livres e ligadas):", relatorio.getDisponiveis());
        texto += descreverListaDoRelatorio("Livres mas indisponíveis:", relatorio.getIndisponiveis());
        mostrarRelatorio(texto);
    }

    private String descreverListaDoRelatorio(String titulo, List<Servidor> servidores) {
        String texto = "\n" + titulo + "\n";
        if (servidores.isEmpty()) {
            texto += "  (nenhuma)\n";
        }
        for (Servidor servidor : servidores) {
            texto += "  " + Console.descreverServidor(servidor) + " | " + servidor.getEstado() + "\n";
        }
        return texto;
    }

    private void relatorioFaturamento() {
        int periodo = escolher("Período:", new String[]{"Hoje", "Últimos 7 dias", "Este mês", "Escolher datas"});
        LocalDate hoje = LocalDate.now();
        LocalDate inicio;
        LocalDate fim = hoje;
        if (periodo == 0) {
            inicio = hoje;
        } else if (periodo == 1) {
            inicio = hoje.minusDays(6);
        } else if (periodo == 2) {
            inicio = hoje.withDayOfMonth(1);
        } else if (periodo == 3) {
            inicio = lerData("Data inicial (dd/mm/aaaa):");
            if (inicio == null) {
                return;
            }
            fim = lerData("Data final (dd/mm/aaaa):");
            if (fim == null) {
                return;
            }
        } else {
            return;
        }

        try {
            RelatorioFaturamento relatorio = geradorRelatorios.gerarFaturamento(inicio, fim);
            String texto = "=== Relatório: faturamento de " + relatorio.getInicio().format(Console.FORMATO_DATA)
                    + " a " + relatorio.getFim().format(Console.FORMATO_DATA) + " ===\n"
                    + "Gerado em " + relatorio.getDataGeracao().format(Console.FORMATO_DATA_HORA) + "\n\n";
            if (relatorio.getPagamentos().isEmpty()) {
                texto += "Nenhum pagamento aprovado no período.";
                mostrarRelatorio(texto);
                return;
            }
            for (Pagamento pagamento : relatorio.getPagamentos()) {
                texto += "  " + pagamento.getDataPagamento().format(Console.FORMATO_DATA)
                        + " | Contrato " + pagamento.getContrato().getId()
                        + " | " + pagamento.getCliente().getNome()
                        + " | Servidor #" + pagamento.getContrato().getServidor().getId()
                        + " | " + pagamento.getMetodo().getDescricao()
                        + " | " + Console.formatarValor(pagamento.getValorPago()) + "\n";
            }
            texto += "\nPagamentos: " + relatorio.getPagamentos().size()
                    + " | Ticket médio: " + Console.formatarValor(relatorio.getTicketMedio()) + "\n"
                    + "Descontos concedidos (RN04): " + Console.formatarValor(relatorio.getTotalDescontos())
                    + " | Juros do cartão: " + Console.formatarValor(relatorio.getTotalAcrescimos()) + "\n"
                    + "Faturamento total: " + Console.formatarValor(relatorio.getTotalRecebido());
            mostrarRelatorio(texto);
        } catch (RelatorioException re) {
            mostrarErro("Relatório não gerado: " + re.getMessage());
        }
    }

    private void relatorioErrosCriticos() {
        RelatorioErrosCriticos relatorio = geradorRelatorios.gerarErrosCriticos();
        String texto = "=== Relatório: máquinas com erro crítico ===\n"
                + "Gerado em " + relatorio.getDataGeracao().format(Console.FORMATO_DATA_HORA) + "\n\n";
        if (relatorio.getServidores().isEmpty()) {
            texto += "Nenhum erro crítico registrado.";
            mostrarRelatorio(texto);
            return;
        }
        for (Servidor servidor : relatorio.getServidores()) {
            List<Alerta> alertas = relatorio.listarAlertasDe(servidor);
            texto += "#" + servidor.getId() + " " + servidor.getClass().getSimpleName()
                    + " | " + alertas.size() + " erro(s) crítico(s)";
            if (gerenciadorServidores.buscarPorId(servidor.getId()) == null) {
                texto += " | removido do inventário\n";
            } else {
                texto += " | agora " + servidor.getEstado() + "\n";
            }
            for (Alerta alerta : alertas) {
                texto += "    " + alerta.getDataHora().format(Console.FORMATO_DATA_HORA) + " | " + alerta.getDescricao() + "\n";
            }
        }
        texto += "\nTotal: " + relatorio.getAlertas().size() + " erro(s) crítico(s) em "
                + relatorio.getServidores().size() + " máquina(s).";
        mostrarRelatorio(texto);
    }

    private void mostrarRelatorio(String texto) {
        areaRelatorio.setText(texto);
        areaRelatorio.setCaretPosition(0); // volta para o começo do texto
    }

    // ===================== Utilitários =====================

    private String formatar(double valor) {
        return String.format("%.1f", valor);
    }

    private void salvarDados() {
        try {
            arquivoDados.salvar();
        } catch (PersistenciaException pe) {
            mostrarErro("Não foi possível salvar os dados: " + pe.getMessage());
        }
    }

    // Chamado ao clicar em "Sair" ou fechar a janela.
    @Override
    public void dispose() {
        timer.stop();
        autenticador.logout();
        salvarDados();
        super.dispose();
    }
}
