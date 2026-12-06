package pagamentos;

import fretes.ContratoFrete;
import usuarios.Cliente;

import java.time.LocalDate;

public class Pagamento {
    public static final int DIAS_PARA_VENCIMENTO = 1;

    private final int id;
    private final ContratoFrete contrato;
    private final double valor;             // congelado na emissão, vem do contrato
    private final LocalDate dataEmissao;
    private final LocalDate dataVencimento;
    private StatusPagamento status;
    private MetodoPagamento metodo;         // definido quando o cliente paga
    private LocalDate dataPagamento;        // definido quando o cliente paga
    private double valorPago;               // pode ter juros, dependendo do método
    private double valorEstornado;

    // Só o GerenciadorPagamentos (mesmo pacote) cria pagamentos
    Pagamento(int id, ContratoFrete contrato, LocalDate dataEmissao) {
        this.id = id;
        this.contrato = contrato;
        this.valor = contrato.getValorTotal();
        this.dataEmissao = dataEmissao;
        this.dataVencimento = dataEmissao.plusDays(DIAS_PARA_VENCIMENTO);
        this.status = StatusPagamento.PENDENTE;
    }

    // Usado só ao carregar do arquivo: restaura uma cobrança como foi salva.
    Pagamento(int id, ContratoFrete contrato, double valor, LocalDate dataEmissao, LocalDate dataVencimento,
              StatusPagamento status, MetodoPagamento metodo, LocalDate dataPagamento, double valorPago,
              double valorEstornado) {
        this.id = id;
        this.contrato = contrato;
        this.valor = valor;
        this.dataEmissao = dataEmissao;
        this.dataVencimento = dataVencimento;
        this.status = status;
        this.metodo = metodo;
        this.dataPagamento = dataPagamento;
        this.valorPago = valorPago;
        this.valorEstornado = valorEstornado;
    }

    void aprovar(MetodoPagamento metodo, LocalDate data) {
        if (status != StatusPagamento.PENDENTE) {
            throw new IllegalStateException("O pagamento não está pendente.");
        }
        this.metodo = metodo;
        this.dataPagamento = data;
        this.valorPago = metodo.calcularValorFinal(valor);
        this.status = StatusPagamento.APROVADO;
    }

    void rejeitar() {
        if (status != StatusPagamento.PENDENTE) {
            throw new IllegalStateException("O pagamento não está pendente.");
        }
        this.status = StatusPagamento.REJEITADO;
    }

    void registrarEstorno(double valor) {
        if (status != StatusPagamento.APROVADO) {
            throw new IllegalStateException("Só um pagamento aprovado pode ser estornado.");
        }
        this.valorEstornado += valor;
    }

    // O que ficou com o data center depois dos estornos
    public double getValorLiquido() {
        return valorPago - valorEstornado;
    }

    public boolean estaVencido(LocalDate hoje) {
        return status == StatusPagamento.PENDENTE && hoje.isAfter(dataVencimento);
    }

    public boolean estaPendente() {
        return status == StatusPagamento.PENDENTE;
    }

    // GETTERS
    public int getId() { return id; }
    public ContratoFrete getContrato() { return contrato; }
    public Cliente getCliente() { return contrato.getCliente(); }
    public double getValor() { return valor; }
    public LocalDate getDataEmissao() { return dataEmissao; }
    public LocalDate getDataVencimento() { return dataVencimento; }
    public StatusPagamento getStatus() { return status; }
    public MetodoPagamento getMetodo() { return metodo; }
    public LocalDate getDataPagamento() { return dataPagamento; }
    public double getValorPago() { return valorPago; }
    public double getValorEstornado() { return valorEstornado; }
}
