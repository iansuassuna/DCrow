package ui;

import autenticacao.Autenticador;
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
    private final MonitorServidores monitor;
    private final Autenticador autenticador;

    public PortalCliente(Scanner sc, Cliente cliente, GerenciadorServidores gerenciadorServidores,
                         GerenciadorFretes gerenciadorFretes, GerenciadorPagamentos gerenciadorPagamentos,
                         MonitorServidores monitor, Autenticador autenticador) {
        this.sc = sc;
        this.cliente = cliente;
        this.gerenciadorServidores = gerenciadorServidores;
        this.gerenciadorFretes = gerenciadorFretes;
        this.gerenciadorPagamentos = gerenciadorPagamentos;
        this.monitor = monitor;
        this.autenticador = autenticador;
    }

    public void executar() {
        boolean rodando = true;
        while (rodando) {
            monitor.executarCiclo();
            int expirados = gerenciadorPagamentos.expirarVencidos();
            if (expirados > 0) {
                System.out.println(expirados + " cobrança(s) vencida(s): contrato(s) cancelado(s) e servidor(es) liberado(s).");
            }
            System.out.print("1- Listar Servidores Fretados\n2- Listar Servidores Disponíveis\n3- Fretar Máquina\n4- Meus Contratos\n5- Sair\n");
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
}
