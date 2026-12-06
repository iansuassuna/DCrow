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

import java.util.List;
import java.util.Scanner;

public class PortalCliente {
    private final Scanner sc;
    private final Cliente cliente;
    private final GerenciadorServidores gerenciadorServidores;
    private final GerenciadorFretes gerenciadorFretes;
    private final GerenciadorPagamentos gerenciadorPagamentos;
    private final GerenciadorChamados gerenciadorChamados;
    private final MonitorServidores monitor;
    private final ArquivoDados arquivoDados;
    private final Autenticador autenticador;

    public PortalCliente(Scanner sc, Cliente cliente, GerenciadorServidores gerenciadorServidores,
                         GerenciadorFretes gerenciadorFretes, GerenciadorPagamentos gerenciadorPagamentos,
                         GerenciadorChamados gerenciadorChamados, MonitorServidores monitor,
                         ArquivoDados arquivoDados, Autenticador autenticador) {
        this.sc = sc;
        this.cliente = cliente;
        this.gerenciadorServidores = gerenciadorServidores;
        this.gerenciadorFretes = gerenciadorFretes;
        this.gerenciadorPagamentos = gerenciadorPagamentos;
        this.gerenciadorChamados = gerenciadorChamados;
        this.monitor = monitor;
        this.arquivoDados = arquivoDados;
        this.autenticador = autenticador;
    }

    public void executar() {
        boolean rodando = true;
        while (rodando) {
            monitor.executarCiclo();
            salvarDados();
            int expirados = gerenciadorPagamentos.expirarVencidos();
            int contratosEncerrados = gerenciadorFretes.encerrarVencidos();
            if (contratosEncerrados > 0) {
                System.out.println(contratosEncerrados + " contrato(s) vencido(s): encerrado(s) e servidor(es) liberado(s).");
            }
            if (expirados > 0) {
                System.out.println(expirados + " cobrança(s) vencida(s): contrato(s) cancelado(s) e servidor(es) liberado(s).");
            }
            int respostas = gerenciadorChamados.contarAguardandoCliente(cliente);
            if (respostas > 0) {
                System.out.println("[!] " + respostas + " chamado(s) com resposta do suporte (opção 5).");
            }
            System.out.print("1- Listar Servidores Fretados\n2- Listar Servidores Disponíveis\n3- Fretar Máquina\n4- Meus Contratos\n"
                    + "5- Suporte (chamados)\n6- Sair\n");
            int opcao = Console.lerInteiro(sc, "Escolha uma opção: ");
            switch (opcao) {
                case 1:
                    listarMeusServidores();
                    break;
                case 2:
                    listarDisponiveis();
                    break;
                case 3:
                    fretarMaquina();
                    break;
                case 4:
                    gerenciarContratos();
                    break;
                case 5:
                    atenderSuporte();
                    break;
                case 6:
                    autenticador.logout();
                    rodando = false;
                    break;
                default:
                    System.out.println("Opção inválida!");
            }
        }
    }

    private void imprimirServidores(String titulo, List<Servidor> servidores) {
        System.out.println(titulo);
        for (Servidor servidor : servidores) {
            System.out.println("- " + Console.descreverServidor(servidor)
                    + " | Status: " + servidor.getStatus()
                    + " | Estado: " + servidor.getEstado());
        }
    }

    private void listarMeusServidores() {
        List<Servidor> fretados = gerenciadorServidores.listarFretadosPor(cliente);
        List<Servidor> reservados = gerenciadorServidores.listarReservadosPor(cliente);
        if (fretados.isEmpty() && reservados.isEmpty()) {
            System.out.println("Você não tem servidores fretados.");
        }
        if (!fretados.isEmpty()) {
            imprimirServidores("Servidores fretados:", fretados);
            for (Servidor servidor : fretados) {
                if (servidor.estaLigado()) {
                    System.out.println("  #" + servidor.getId() + " agora: " + Console.descreverTelemetria(servidor));
                }
            }
        }
        if (!reservados.isEmpty()) {
            imprimirServidores("Aguardando pagamento (pague em \"Meus Contratos\"):", reservados);
        }
    }

    private void listarDisponiveis() {
        List<Servidor> disponiveis = gerenciadorServidores.listarDisponiveis();
        if (disponiveis.isEmpty()) {
            System.out.println("Nenhum servidor disponível no momento.");
            return;
        }
        imprimirServidores("Servidores disponíveis:", disponiveis);
    }

    private void fretarMaquina() {
        List<Servidor> disponiveis = gerenciadorServidores.listarDisponiveis();
        if (disponiveis.isEmpty()) {
            System.out.println("Nenhum servidor disponível para frete no momento.");
            return;
        }

        System.out.println("Servidores disponíveis:");
        for (int i = 0; i < disponiveis.size(); i++) {
            System.out.println((i + 1) + "- " + Console.descreverServidor(disponiveis.get(i)));
        }

        int escolha = Console.lerInteiro(sc, "Escolha o servidor (0 para cancelar): ");
        if (escolha == 0) {
            System.out.println("Frete cancelado.");
            return;
        }
        if (escolha < 1 || escolha > disponiveis.size()) {
            System.out.println("Servidor inválido.");
            return;
        }
        Servidor servidor = disponiveis.get(escolha - 1);
        int dias = Console.lerInteiro(sc, "Quantos dias de frete? ");

        Pagamento pagamento;
        try {
            ContratoFrete orcamento = gerenciadorFretes.simular(cliente, servidor, dias);
            System.out.println("Orçamento:");
            System.out.println("  Valor bruto: " + Console.formatarValor(orcamento.getValorBruto()));
            if (orcamento.getDesconto() > 0) {
                System.out.println("  Desconto (" + ContratoFrete.DIAS_PARA_DESCONTO + "+ dias): -"
                        + Console.formatarValor(orcamento.getDesconto()));
            }
            System.out.println("  Total: " + Console.formatarValor(orcamento.getValorTotal()));
            System.out.println("  Período: " + orcamento.getDataInicio() + " até " + orcamento.getDataFim());

            if (!Console.confirmar(sc, "Confirmar frete?")) {
                System.out.println("Frete cancelado.");
                return;
            }

            ContratoFrete contrato = gerenciadorFretes.fretar(cliente, servidor, dias);
            pagamento = gerenciadorPagamentos.gerarCobranca(contrato);
            System.out.println("Contrato nº " + contrato.getId() + " criado e servidor reservado.");
            System.out.println("Pague " + Console.formatarValor(pagamento.getValor()) + " até "
                    + pagamento.getDataVencimento() + " para ativá-lo (em \"Meus Contratos\").");
        } catch (FreteException | PagamentoException e) {
            System.out.println("Não foi possível fretar: " + e.getMessage());
            return;
        }

        if (Console.confirmar(sc, "Pagar agora?")) {
            pagarCobranca(pagamento);
        }
    }

    private MetodoPagamento escolherMetodoPagamento(Pagamento pagamento) {
        System.out.println("Forma de pagamento:");
        System.out.println("1- PIX");
        System.out.println("2- Cartão de crédito (até " + CartaoCredito.MAX_PARCELAS + "x, juros acima de "
                + CartaoCredito.PARCELAS_SEM_JUROS + "x)");
        System.out.println("3- Saldo em conta (saldo: " + Console.formatarValor(cliente.getSaldoConta()) + ")");
        int opcao = Console.lerInteiro(sc, "Escolha (0 para voltar): ");
        switch (opcao) {
            case 1:
                return new Pix();
            case 2:
                int parcelas = Console.lerInteiro(sc, "Em quantas parcelas? ");
                try {
                    CartaoCredito cartao = new CartaoCredito(parcelas);
                    System.out.println("Total no cartão: " + Console.formatarValor(cartao.calcularValorFinal(pagamento.getValor()))
                            + " (" + parcelas + "x de " + Console.formatarValor(cartao.calcularValorParcela(pagamento.getValor())) + ")");
                    return cartao;
                } catch (IllegalArgumentException iae) {
                    System.out.println(iae.getMessage());
                    return null;
                }
            case 3:
                return new SaldoConta();
            case 0:
                return null;
            default:
                System.out.println("Opção inválida.");
                return null;
        }
    }

    private void pagarCobranca(Pagamento pagamento) {
        System.out.println("Cobrança nº " + pagamento.getId() + " | Contrato nº " + pagamento.getContrato().getId()
                + " | Valor: " + Console.formatarValor(pagamento.getValor())
                + " | Vencimento: " + pagamento.getDataVencimento());

        MetodoPagamento metodo = escolherMetodoPagamento(pagamento);
        if (metodo == null) {
            System.out.println("Pagamento não realizado. Você pode pagar depois em \"Meus Contratos\".");
            return;
        }

        System.out.print("Confirme sua senha: ");
        String senha = sc.next();
        try {
            gerenciadorPagamentos.pagar(pagamento, metodo, senha);
            System.out.println("Pagamento aprovado via " + metodo.getDescricao() + " ("
                    + Console.formatarValor(pagamento.getValorPago()) + "). Contrato nº "
                    + pagamento.getContrato().getId() + " ativo!");
        } catch (PagamentoException pe) {
            System.out.println("Pagamento não realizado: " + pe.getMessage());
        }
    }

    private void gerenciarContratos() {
        List<ContratoFrete> contratos = gerenciadorFretes.listarContratosPor(cliente);
        if (contratos.isEmpty()) {
            System.out.println("Você ainda não tem contratos.");
            return;
        }

        System.out.println("Meus contratos:");
        for (int i = 0; i < contratos.size(); i++) {
            ContratoFrete contrato = contratos.get(i);
            String linha = (i + 1) + "- Contrato nº " + contrato.getId()
                    + " | " + contrato.getServidor().getClass().getSimpleName()
                    + " (" + contrato.getServidor().getModeloCpu() + ")"
                    + " | " + contrato.getDataInicio() + " até " + contrato.getDataFim()
                    + " (" + contrato.getDias() + " dias)"
                    + " | Total: " + Console.formatarValor(contrato.getValorTotal())
                    + " | " + contrato.getStatus();
            Pagamento pendente = gerenciadorPagamentos.buscarPendente(contrato);
            if (pendente != null) {
                linha += " (pagar até " + pendente.getDataVencimento() + ")";
            }
            System.out.println(linha);
        }

        int escolha = Console.lerInteiro(sc, "Escolha um contrato (0 para voltar): ");
        if (escolha == 0) {
            return;
        }
        if (escolha < 1 || escolha > contratos.size()) {
            System.out.println("Contrato inválido.");
            return;
        }
        ContratoFrete contrato = contratos.get(escolha - 1);

        if (contrato.estaPendente()) {
            tratarContratoPendente(contrato);
            return;
        }

        if (!contrato.estaAtivo()) {
            System.out.println("O contrato nº " + contrato.getId() + " já está " + contrato.getStatus() + ".");
            return;
        }

        if (!Console.confirmar(sc, "Encerrar o contrato nº " + contrato.getId() + " e liberar o servidor?")) {
            System.out.println("Operação cancelada.");
            return;
        }
        try {
            gerenciadorFretes.encerrar(contrato);
            System.out.println("Contrato nº " + contrato.getId() + " encerrado. O servidor foi liberado.");
        } catch (FreteException fe) {
            System.out.println("Não foi possível encerrar: " + fe.getMessage());
        }
    }

    private void tratarContratoPendente(ContratoFrete contrato) {
        Pagamento pagamento = gerenciadorPagamentos.buscarPendente(contrato);
        int acao = Console.lerInteiro(sc, "1- Pagar\n2- Cancelar contrato\n0- Voltar\nEscolha: ");
        if (acao == 1) {
            pagarCobranca(pagamento);
        } else if (acao == 2) {
            if (!Console.confirmar(sc, "Cancelar o contrato nº " + contrato.getId() + " e liberar o servidor?")) {
                System.out.println("Operação cancelada.");
                return;
            }
            try {
                gerenciadorPagamentos.cancelar(pagamento);
                System.out.println("Contrato nº " + contrato.getId() + " cancelado. O servidor foi liberado.");
            } catch (PagamentoException pe) {
                System.out.println("Não foi possível cancelar: " + pe.getMessage());
            }
        }
    }

    private void atenderSuporte() {
        int opcao = Console.lerInteiro(sc, "1- Abrir chamado\n2- Meus chamados\n0- Voltar\nEscolha: ");
        try {
            if (opcao == 1) {
                abrirChamado();
            } else if (opcao == 2) {
                acompanharChamados();
            }
        } catch (ChamadoException ce) {
            System.out.println("Não foi possível: " + ce.getMessage());
        }
    }

    private void abrirChamado() throws ChamadoException {
        List<Servidor> fretados = gerenciadorServidores.listarFretadosPor(cliente);
        if (fretados.isEmpty()) {
            System.out.println("Os chamados são abertos para máquinas fretadas, e você não tem nenhuma.");
            return;
        }
        System.out.println("Suas máquinas:");
        for (int i = 0; i < fretados.size(); i++) {
            System.out.println((i + 1) + "- " + Console.descreverServidor(fretados.get(i)) + " | " + fretados.get(i).getEstado());
        }
        int escolha = Console.lerInteiro(sc, "Máquina do chamado (0 para voltar): ");
        if (escolha < 1 || escolha > fretados.size()) {
            return;
        }
        Servidor servidor = fretados.get(escolha - 1);

        TipoChamado[] tipos = TipoChamado.values();
        for (int i = 0; i < tipos.length; i++) {
            System.out.println((i + 1) + "- " + tipos[i]);
        }
        int tipo = Console.lerInteiro(sc, "Tipo: ");
        if (tipo < 1 || tipo > tipos.length) {
            System.out.println("Tipo inválido.");
            return;
        }
        String assunto = Console.lerTexto(sc, "Assunto: ");
        String descricao = Console.lerTexto(sc, "Descreva o problema: ");
        System.out.println("RN02: sem a sua autorização o data center não pode formatar nem remover esta máquina.");
        boolean autoriza = Console.confirmar(sc, "Autorizar formatação ou remoção, se for necessário?");

        Chamado chamado = gerenciadorChamados.abrir(cliente, servidor, tipos[tipo - 1], assunto, descricao, autoriza);
        System.out.println("Chamado " + chamado.getId() + " aberto. Acompanhe as respostas em \"Meus chamados\".");
    }

    private void acompanharChamados() throws ChamadoException {
        List<Chamado> chamados = gerenciadorChamados.listarPor(cliente);
        if (chamados.isEmpty()) {
            System.out.println("Você ainda não abriu chamados.");
            return;
        }
        for (Chamado chamado : chamados) {
            String linha = Console.descreverChamado(chamado);
            if (chamado.estaAguardandoCliente()) {
                linha += " [nova resposta]";
            }
            System.out.println(linha);
        }
        int id = Console.lerInteiro(sc, "Id do chamado (0 para voltar): ");
        Chamado chamado = gerenciadorChamados.buscarPorId(id);
        if (chamado == null || !chamado.getCliente().equals(cliente)) {
            return;
        }
        Console.imprimirConversa(chamado);
        if (!chamado.estaAberto()) {
            return;
        }

        String textoAutorizacao = "Autorizar formatação/remoção";
        if (chamado.autorizaManutencao()) {
            textoAutorizacao = "Revogar a autorização de formatação/remoção";
        }
        int acao = Console.lerInteiro(sc, "1- Responder\n2- " + textoAutorizacao + "\n0- Voltar\nEscolha: ");
        if (acao == 1) {
            gerenciadorChamados.responder(chamado, cliente, Console.lerTexto(sc, "Mensagem: "));
            System.out.println("Mensagem enviada.");
        } else if (acao == 2) {
            gerenciadorChamados.alterarAutorizacao(chamado, cliente, !chamado.autorizaManutencao());
            System.out.println("Autorização atualizada.");
        }
    }

    private void salvarDados() {
        try {
            arquivoDados.salvar();
        } catch (PersistenciaException pe) {
            System.out.println("[!] Não foi possível salvar os dados: " + pe.getMessage());
        }
    }
}
