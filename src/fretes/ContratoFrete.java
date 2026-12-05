package fretes;

import servidores.Servidor;
import usuarios.Cliente;

import java.time.LocalDate;

public class ContratoFrete {
    // RN04: frete de 30 dias ou mais tem 10% de desconto
    public static final int DIAS_PARA_DESCONTO = 30;
    public static final double PERCENTUAL_DESCONTO = 0.10;

    private int id; // 0 enquanto for orçamento
    private final Cliente cliente;
    private final Servidor servidor;
    private final LocalDate dataInicio;
    private final int dias;
    private StatusContrato status;

    // Só o GerenciadorFretes (mesmo pacote) cria contratos
    ContratoFrete(Cliente cliente, Servidor servidor, LocalDate dataInicio, int dias) {
        this.cliente = cliente;
        this.servidor = servidor;
        this.dataInicio = dataInicio;
        this.dias = dias;
        this.status = StatusContrato.ORCAMENTO;
    }

    void ativar(int id) {
        if (status != StatusContrato.ORCAMENTO) {
            throw new IllegalStateException("Só um orçamento pode ser ativado.");
        }
        this.id = id;
        this.status = StatusContrato.ATIVO;
    }

    void encerrar() {
        if (status != StatusContrato.ATIVO) {
            throw new IllegalStateException("Só um contrato ativo pode ser encerrado.");
        }
        this.status = StatusContrato.ENCERRADO;
    }

    public double getValorBruto() {
        return servidor.calcularValorFretacao(dias);
    }

    public double getDesconto() {
        if (dias >= DIAS_PARA_DESCONTO) {
            return getValorBruto() * PERCENTUAL_DESCONTO;
        }
        return 0;
    }

    public double getValorTotal() {
        return getValorBruto() - getDesconto();
    }

    public LocalDate getDataFim() {
        return dataInicio.plusDays(dias);
    }

    public int getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public Servidor getServidor() { return servidor; }
    public LocalDate getDataInicio() { return dataInicio; }
    public int getDias() { return dias; }
    public StatusContrato getStatus() { return status; }
    public boolean estaAtivo() { return status == StatusContrato.ATIVO; }
}
