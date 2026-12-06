package pagamentos;

import arquivo.Campos;
import fretes.ContratoFrete;
import fretes.FreteException;
import fretes.GerenciadorFretes;
import usuarios.Cliente;

import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GerenciadorPagamentos {
    private final List<Pagamento> pagamentos;
    private final GerenciadorFretes gerenciadorFretes;
    private int proximoId;

    public GerenciadorPagamentos(GerenciadorFretes gerenciadorFretes) {
        this.pagamentos = new ArrayList<>();
        this.gerenciadorFretes = gerenciadorFretes;
        this.proximoId = 1;
    }

    // Cria a cobrança de um contrato que acabou de ser fretado (PENDENTE)
    public Pagamento gerarCobranca(ContratoFrete contrato) throws PagamentoException {
        return gerarCobranca(contrato, LocalDate.now());
    }

    public Pagamento gerarCobranca(ContratoFrete contrato, LocalDate dataEmissao) throws PagamentoException {
        if (!contrato.estaPendente()) {
            throw new PagamentoException("O contrato " + contrato.getId() + " não está aguardando pagamento.");
        }
        if (buscarPendente(contrato) != null) {
            throw new PagamentoException("O contrato " + contrato.getId() + " já tem uma cobrança em aberto.");
        }
        Pagamento pagamento = new Pagamento(proximoId, contrato, dataEmissao);
        proximoId++;
        pagamentos.add(pagamento);
        return pagamento;
    }

    public void pagar(Pagamento pagamento, MetodoPagamento metodo, String senha) throws PagamentoException {
        pagar(pagamento, metodo, senha, LocalDate.now());
    }

    public void pagar(Pagamento pagamento, MetodoPagamento metodo, String senha, LocalDate hoje) throws PagamentoException {
        // 1. Validar tudo antes de mexer em dinheiro
        if (!pagamento.estaPendente()) {
            throw new PagamentoException("Este pagamento não está pendente (status: " + pagamento.getStatus() + ").");
        }
        if (!pagamento.getCliente().verificarSenha(senha)) {
            throw new PagamentoException("Senha incorreta.");
        }
        if (pagamento.estaVencido(hoje)) {
            expirar(pagamento);
            throw new PagamentoException("Pagamento vencido em " + pagamento.getDataVencimento()
                    + ". O contrato foi cancelado e o servidor liberado.");
        }

        // 2. Processar (pode falhar, ex.: saldo insuficiente; nesse caso nada mudou)
        metodo.processar(pagamento);

        // 3. Registrar e ativar o contrato
        pagamento.aprovar(metodo, hoje);
        try {
            gerenciadorFretes.confirmarPagamento(pagamento.getContrato());
        } catch (FreteException fe) {
            // Não deve acontecer: o contrato de um pagamento pendente está sempre pendente
            throw new IllegalStateException("Contrato inconsistente com o pagamento.", fe);
        }
    }

    // Cliente desistiu antes de pagar
    public void cancelar(Pagamento pagamento) throws PagamentoException {
        if (!pagamento.estaPendente()) {
            throw new PagamentoException("Só é possível cancelar um pagamento pendente.");
        }
        expirar(pagamento);
    }

    // Rejeita as cobranças vencidas e libera os servidores reservados
    public int expirarVencidos() {
        return expirarVencidos(LocalDate.now());
    }

    public int expirarVencidos(LocalDate hoje) {
        int quantidade = 0;
        for (Pagamento pagamento : pagamentos) {
            if (pagamento.estaVencido(hoje)) {
                expirar(pagamento);
                quantidade++;
            }
        }
        return quantidade;
    }

    public Pagamento buscarPendente(ContratoFrete contrato) {
        for (Pagamento pagamento : pagamentos) {
            if (pagamento.getContrato().getId() == contrato.getId() && pagamento.estaPendente()) {
                return pagamento;
            }
        }
        return null;
    }

    public List<Pagamento> listarPorCliente(Cliente cliente) {
        List<Pagamento> resultado = new ArrayList<>();
        for (Pagamento pagamento : pagamentos) {
            if (pagamento.getCliente().equals(cliente)) {
                resultado.add(pagamento);
            }
        }
        return resultado;
    }

    public List<Pagamento> listarPendentes() {
        List<Pagamento> resultado = new ArrayList<>();
        for (Pagamento pagamento : pagamentos) {
            if (pagamento.estaPendente()) {
                resultado.add(pagamento);
            }
        }
        return resultado;
    }

    public double calcularTotalRecebido() {
        double total = 0;
        for (Pagamento pagamento : pagamentos) {
            if (pagamento.getStatus() == StatusPagamento.APROVADO) {
                total += pagamento.getValorLiquido();
            }
        }
        return total;
    }

    // Devolve parte do valor ao saldo do cliente e registra no pagamento, para os relatórios descontarem.
    public void estornar(ContratoFrete contrato, double valor) {
        if (valor <= 0) {
            return;
        }
        Pagamento aprovado = null;
        for (Pagamento pagamento : pagamentos) {
            if (pagamento.getContrato().getId() == contrato.getId()
                    && pagamento.getStatus() == StatusPagamento.APROVADO) {
                aprovado = pagamento;
            }
        }
        if (aprovado == null) {
            throw new IllegalStateException("O contrato " + contrato.getId() + " não tem pagamento aprovado.");
        }
        aprovado.registrarEstorno(valor);
        contrato.getCliente().creditar(valor);
    }

    public List<Pagamento> getPagamentos() {
        return pagamentos;
    }

    private void expirar(Pagamento pagamento) {
        pagamento.rejeitar();
        try {
            gerenciadorFretes.cancelar(pagamento.getContrato());
        } catch (FreteException fe) {
            throw new IllegalStateException("Contrato inconsistente com o pagamento.", fe);
        }
    }

    // Arquivo pagamentos.txt:
    // id;idContrato;valor;dataEmissao;dataVencimento;status;metodo;parcelas;dataPagamento;valorPago;valorEstornado
    public void salvar(PrintWriter saida) {
        for (Pagamento pagamento : pagamentos) {
            saida.println(pagamento.getId() + ";" + pagamento.getContrato().getId() + ";" + pagamento.getValor() + ";"
                    + Campos.data(pagamento.getDataEmissao()) + ";" + Campos.data(pagamento.getDataVencimento()) + ";"
                    + pagamento.getStatus() + ";" + metodoParaArquivo(pagamento.getMetodo()) + ";"
                    + Campos.data(pagamento.getDataPagamento()) + ";" + pagamento.getValorPago() + ";"
                    + pagamento.getValorEstornado());
        }
    }

    // A forma de pagamento vira dois campos: o tipo e as parcelas (só o cartão usa).
    private String metodoParaArquivo(MetodoPagamento metodo) {
        if (metodo instanceof Pix) {
            return "PIX;0";
        }
        if (metodo instanceof CartaoCredito) {
            return "CARTAO;" + ((CartaoCredito) metodo).getParcelas();
        }
        if (metodo instanceof SaldoConta) {
            return "SALDO;0";
        }
        return Campos.VAZIO + ";0";
    }

    private MetodoPagamento metodoDoArquivo(String tipo, int parcelas) {
        if (tipo == null) {
            return null;
        }
        switch (tipo) {
            case "PIX":
                return new Pix();
            case "CARTAO":
                return new CartaoCredito(parcelas);
            case "SALDO":
                return new SaldoConta();
            default:
                throw new IllegalArgumentException("Forma de pagamento desconhecida: " + tipo + ".");
        }
    }

    public void carregarLinha(Scanner campos) {
        int id = campos.nextInt();
        int idContrato = campos.nextInt();
        double valor = campos.nextDouble();
        LocalDate dataEmissao = Campos.lerData(campos);
        LocalDate dataVencimento = Campos.lerData(campos);
        StatusPagamento status = StatusPagamento.valueOf(campos.next());
        String tipoMetodo = Campos.lerTexto(campos);
        int parcelas = campos.nextInt();
        LocalDate dataPagamento = Campos.lerData(campos);
        double valorPago = campos.nextDouble();
        double valorEstornado = campos.nextDouble();

        ContratoFrete contrato = gerenciadorFretes.buscarPorId(idContrato);
        if (contrato == null) {
            throw new IllegalArgumentException("Contrato " + idContrato + " não encontrado.");
        }
        for (Pagamento pagamento : pagamentos) {
            if (pagamento.getId() == id) {
                throw new IllegalArgumentException("Pagamento " + id + " repetido.");
            }
        }
        pagamentos.add(new Pagamento(id, contrato, valor, dataEmissao, dataVencimento, status,
                metodoDoArquivo(tipoMetodo, parcelas), dataPagamento, valorPago, valorEstornado));
        proximoId = Math.max(proximoId, id + 1);
    }
}
