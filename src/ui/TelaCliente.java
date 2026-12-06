package ui;

import autenticacao.Autenticador;
import chamados.Chamado;
import chamados.ChamadoException;
import chamados.GerenciadorChamados;
import chamados.TipoChamado;
import fretes.ContratoFrete;
import fretes.FreteException;
import fretes.GerenciadorFretes;
import monitoramento.MonitorServidores;
import pagamentos.CartaoCredito;
import pagamentos.GerenciadorPagamentos;
import pagamentos.MetodoPagamento;
import pagamentos.Pagamento;
import pagamentos.PagamentoException;
import pagamentos.Pix;
import pagamentos.SaldoConta;
import persistencia.ArquivoDados;
import persistencia.PersistenciaException;
import servidores.GerenciadorServidores;
import servidores.Servidor;
import usuarios.Cliente;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// RF06.1: Portal do Cliente em janela (catálogo de frete, contratos/pagamento e suporte).
public class TelaCliente extends Tela {
    private static final int SEGUNDOS_ENTRE_CICLOS = 3;

    private final Cliente cliente;
    private final GerenciadorServidores gerenciadorServidores;
    private final GerenciadorFretes gerenciadorFretes;
    private final GerenciadorPagamentos gerenciadorPagamentos;
    private final GerenciadorChamados gerenciadorChamados;
    private final MonitorServidores monitor;
    private final ArquivoDados arquivoDados;
    private final Autenticador autenticador;

    private final JLabel resumo = new JLabel();
    private final Tabela tabelaCatalogo = new Tabela("Id", "Tipo", "CPU", "RAM (GB)", "Armazenamento (GB)",
            "SO", "Diária");
    private final Tabela tabelaContratos = new Tabela("Contrato", "Servidor", "Início", "Fim", "Dias", "Total",
            "Status", "Pagar até");
    private final Tabela tabelaChamados = new Tabela("Id", "Status", "Tipo", "Servidor", "Assunto",
            "Autoriza formatar/remover", "Nova resposta");

    // Guardam o objeto de cada linha, na mesma ordem da tabela.
    private List<Servidor> servidoresNaTabela = new ArrayList<>();
    private List<ContratoFrete> contratosNaTabela = new ArrayList<>();
    private List<Chamado> chamadosNaTabela = new ArrayList<>();

    private final Timer timer;

    public TelaCliente(Cliente cliente, GerenciadorServidores gerenciadorServidores, GerenciadorFretes gerenciadorFretes,
                       GerenciadorPagamentos gerenciadorPagamentos, GerenciadorChamados gerenciadorChamados,
                       MonitorServidores monitor, ArquivoDados arquivoDados, Autenticador autenticador) {
        super("DCrow — Portal do Cliente — " + cliente.getNome(), 950, 500);
        this.cliente = cliente;
        this.gerenciadorServidores = gerenciadorServidores;
        this.gerenciadorFretes = gerenciadorFretes;
        this.gerenciadorPagamentos = gerenciadorPagamentos;
        this.gerenciadorChamados = gerenciadorChamados;
        this.monitor = monitor;
        this.arquivoDados = arquivoDados;
        this.autenticador = autenticador;

        JPanel topo = criarTopo("Portal do Cliente — " + cliente.getNome(), resumo, criarBotao("Sair", this::dispose));

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Catálogo", criarAba(tabelaCatalogo,
                criarBotao("Fretar", this::fretar)));
        abas.addTab("Meus contratos", criarAba(tabelaContratos,
                criarBotao("Pagar", this::pagarContrato),
                criarBotao("Cancelar / encerrar", this::cancelarOuEncerrar)));
        abas.addTab("Suporte", criarAba(tabelaChamados,
                criarBotao("Abrir chamado", this::abrirChamado),
                criarBotao("Ver conversa", this::verConversa),
                criarBotao("Responder", this::responderChamado),
                criarBotao("Autorizar / revogar formatação", this::alterarAutorizacao)));

        add(topo, BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);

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
        resumo.setText("Saldo em conta: " + Console.formatarValor(cliente.getSaldoConta())
                + "  |  Chamados com resposta do suporte: " + gerenciadorChamados.contarAguardandoCliente(cliente));
        atualizarCatalogo();
        atualizarContratos();
        atualizarChamados();
    }

    private void atualizarCatalogo() {
        servidoresNaTabela = gerenciadorServidores.listarDisponiveis();
        tabelaCatalogo.limpar();
        for (Servidor servidor : servidoresNaTabela) {
            tabelaCatalogo.adicionarLinha(servidor.getId(), servidor.getClass().getSimpleName(),
                    servidor.getModeloCpu(), servidor.getMemoriaRAMGB(), servidor.getArmazenamentoTotalGB(),
                    servidor.getSistemaOperacional(), Console.formatarValor(servidor.getValorDiaria()));
        }
    }

    private void atualizarContratos() {
        contratosNaTabela = gerenciadorFretes.listarContratosPor(cliente);
        tabelaContratos.limpar();
        for (ContratoFrete contrato : contratosNaTabela) {
            String pagarAte = "";
            Pagamento pendente = gerenciadorPagamentos.buscarPendente(contrato);
            if (pendente != null) {
                pagarAte = pendente.getDataVencimento().format(Console.FORMATO_DATA);
            }
            tabelaContratos.adicionarLinha(contrato.getId(),
                    "#" + contrato.getServidor().getId() + " " + contrato.getServidor().getClass().getSimpleName(),
                    contrato.getDataInicio().format(Console.FORMATO_DATA), contrato.getDataFim().format(Console.FORMATO_DATA),
                    contrato.getDias(), Console.formatarValor(contrato.getValorTotal()), contrato.getStatus(), pagarAte);
        }
    }

    private void atualizarChamados() {
        chamadosNaTabela = gerenciadorChamados.listarPor(cliente);
        tabelaChamados.limpar();
        for (Chamado chamado : chamadosNaTabela) {
            String autoriza = "NÃO";
            if (chamado.autorizaManutencao()) {
                autoriza = "SIM";
            }
            String novaResposta = "";
            if (chamado.estaAguardandoCliente()) {
                novaResposta = "SIM";
            }
            tabelaChamados.adicionarLinha(chamado.getId(), chamado.getStatus(), chamado.getTipo(),
                    "#" + chamado.getServidor().getId(), chamado.getAssunto(), autoriza, novaResposta);
        }
    }

    // RF03.2: escolhe a máquina no catálogo, vê o orçamento, confirma e (se quiser) já paga.
    private void fretar() {
        int linha = tabelaCatalogo.getSelectedRow();
        if (linha < 0) {
            mostrarErro("Selecione um servidor no catálogo.");
            return;
        }
        Servidor servidor = servidoresNaTabela.get(linha);
        Integer dias = lerInteiro("Quantos dias de frete?");
        if (dias == null) {
            return;
        }
        try {
            ContratoFrete orcamento = gerenciadorFretes.simular(cliente, servidor, dias);
            String texto = "Orçamento:\nValor bruto: " + Console.formatarValor(orcamento.getValorBruto());
            if (orcamento.getDesconto() > 0) {
                texto += "\nDesconto (" + ContratoFrete.DIAS_PARA_DESCONTO + "+ dias): -"
                        + Console.formatarValor(orcamento.getDesconto());
            }
            texto += "\nTotal: " + Console.formatarValor(orcamento.getValorTotal())
                    + "\nPeríodo: " + orcamento.getDataInicio().format(Console.FORMATO_DATA)
                    + " até " + orcamento.getDataFim().format(Console.FORMATO_DATA)
                    + "\n\nConfirmar frete?";
            if (!confirmar(texto)) {
                return;
            }
            ContratoFrete contrato = gerenciadorFretes.fretar(cliente, servidor, dias);
            Pagamento pagamento = gerenciadorPagamentos.gerarCobranca(contrato);
            salvarDados();
            atualizar();
            if (confirmar("Contrato nº " + contrato.getId() + " criado e servidor reservado.\nPague "
                    + Console.formatarValor(pagamento.getValor()) + " até "
                    + pagamento.getDataVencimento().format(Console.FORMATO_DATA) + " para ativá-lo.\n\nPagar agora?")) {
                pagar(pagamento);
            }
        } catch (FreteException | PagamentoException e) {
            mostrarErro("Não foi possível fretar: " + e.getMessage());
        }
    }

    private ContratoFrete contratoSelecionado() {
        int linha = tabelaContratos.getSelectedRow();
        if (linha < 0) {
            mostrarErro("Selecione um contrato na tabela.");
            return null;
        }
        return contratosNaTabela.get(linha);
    }

    private void pagarContrato() {
        ContratoFrete contrato = contratoSelecionado();
        if (contrato == null) {
            return;
        }
        Pagamento pendente = gerenciadorPagamentos.buscarPendente(contrato);
        if (pendente == null) {
            mostrarErro("O contrato nº " + contrato.getId() + " não tem cobrança pendente.");
            return;
        }
        pagar(pendente);
    }

    private void pagar(Pagamento pagamento) {
        String[] formas = {"PIX", "Cartão de crédito (até " + CartaoCredito.MAX_PARCELAS + "x)",
                "Saldo em conta (" + Console.formatarValor(cliente.getSaldoConta()) + ")"};
        int forma = escolher("Valor: " + Console.formatarValor(pagamento.getValor()) + "\nForma de pagamento:", formas);

        MetodoPagamento metodo;
        if (forma == 0) {
            metodo = new Pix();
        } else if (forma == 1) {
            Integer parcelas = lerInteiro("Em quantas parcelas? (juros acima de " + CartaoCredito.PARCELAS_SEM_JUROS + "x)");
            if (parcelas == null) {
                return;
            }
            try {
                metodo = new CartaoCredito(parcelas);
            } catch (IllegalArgumentException iae) {
                mostrarErro(iae.getMessage());
                return;
            }
        } else if (forma == 2) {
            metodo = new SaldoConta();
        } else {
            return;
        }

        String senha = lerSenha("Confirme sua senha");
        if (senha == null) {
            return;
        }
        try {
            gerenciadorPagamentos.pagar(pagamento, metodo, senha);
            mostrar("Pagamento aprovado via " + metodo.getDescricao() + " ("
                    + Console.formatarValor(pagamento.getValorPago()) + "). Contrato nº "
                    + pagamento.getContrato().getId() + " ativo!");
        } catch (PagamentoException pe) {
            mostrarErro("Pagamento não realizado: " + pe.getMessage());
        }
        salvarDados();
        atualizar();
    }

    // Pendente: cancela a cobrança. Ativo: encerra o contrato. Os dois liberam o servidor.
    private void cancelarOuEncerrar() {
        ContratoFrete contrato = contratoSelecionado();
        if (contrato == null) {
            return;
        }
        try {
            if (contrato.estaPendente()) {
                if (confirmar("Cancelar o contrato nº " + contrato.getId() + " e liberar o servidor?")) {
                    gerenciadorPagamentos.cancelar(gerenciadorPagamentos.buscarPendente(contrato));
                    mostrar("Contrato cancelado.");
                }
            } else if (contrato.estaAtivo()) {
                if (confirmar("Encerrar o contrato nº " + contrato.getId() + " e liberar o servidor?")) {
                    gerenciadorFretes.encerrar(contrato);
                    mostrar("Contrato encerrado.");
                }
            } else {
                mostrarErro("O contrato nº " + contrato.getId() + " já está " + contrato.getStatus() + ".");
            }
        } catch (FreteException | PagamentoException e) {
            mostrarErro("Não foi possível: " + e.getMessage());
        }
        salvarDados();
        atualizar();
    }

    // RF04: chamado sobre uma máquina fretada.
    private void abrirChamado() {
        List<Servidor> fretados = gerenciadorServidores.listarFretadosPor(cliente);
        if (fretados.isEmpty()) {
            mostrarErro("Os chamados são abertos para máquinas fretadas, e você não tem nenhuma.");
            return;
        }
        String[] maquinas = new String[fretados.size()];
        for (int i = 0; i < fretados.size(); i++) {
            maquinas[i] = Console.descreverServidor(fretados.get(i));
        }
        int maquina = escolher("Máquina do chamado:", maquinas);
        if (maquina < 0) {
            return;
        }
        int tipo = escolher("Tipo do chamado:", TipoChamado.values());
        if (tipo < 0) {
            return;
        }
        String assunto = lerTexto("Assunto:");
        if (assunto == null) {
            return;
        }
        String descricao = lerTexto("Descreva o problema:");
        if (descricao == null) {
            return;
        }
        boolean autoriza = confirmar("RN02: sem a sua autorização o data center não pode formatar nem remover "
                + "esta máquina.\nAutorizar formatação ou remoção, se for necessário?");
        try {
            Chamado chamado = gerenciadorChamados.abrir(cliente, fretados.get(maquina), TipoChamado.values()[tipo],
                    assunto, descricao, autoriza);
            mostrar("Chamado " + chamado.getId() + " aberto.");
        } catch (ChamadoException ce) {
            mostrarErro("Não foi possível: " + ce.getMessage());
        }
        salvarDados();
        atualizar();
    }

    private Chamado chamadoSelecionado() {
        int linha = tabelaChamados.getSelectedRow();
        if (linha < 0) {
            mostrarErro("Selecione um chamado na tabela.");
            return null;
        }
        return chamadosNaTabela.get(linha);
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
        String texto = lerTexto(Console.descreverConversa(chamado) + "\n\nSua mensagem:");
        if (texto == null) {
            return;
        }
        try {
            gerenciadorChamados.responder(chamado, cliente, texto);
            mostrar("Mensagem enviada.");
        } catch (ChamadoException ce) {
            mostrarErro("Não foi possível: " + ce.getMessage());
        }
        salvarDados();
        atualizar();
    }

    private void alterarAutorizacao() {
        Chamado chamado = chamadoSelecionado();
        if (chamado == null) {
            return;
        }
        try {
            gerenciadorChamados.alterarAutorizacao(chamado, cliente, !chamado.autorizaManutencao());
            mostrar("Autorização atualizada.");
        } catch (ChamadoException ce) {
            mostrarErro("Não foi possível: " + ce.getMessage());
        }
        salvarDados();
        atualizar();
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
