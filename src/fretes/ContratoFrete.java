package fretes;

import servidores.Servidor;
import usuarios.Cliente;
import java.time.temporal.ChronoUnit;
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
    private final double valorDiaria; // congelado na criação: mudar a diária depois não altera contratos já feitos
    private StatusContrato status;

    // Só o GerenciadorFretes (mesmo pacote) cria contratos
    ContratoFrete(Cliente cliente, Servidor servidor, LocalDate dataInicio, int dias) {
        this.cliente = cliente;
        this.servidor = servidor;
        this.dataInicio = dataInicio;
        this.dias = dias;
        this.valorDiaria = servidor.getValorDiaria();
        this.status = StatusContrato.ORCAMENTO;
    }

    // Usado só ao carregar do arquivo: restaura um contrato já registrado.
    ContratoFrete(int id, Cliente cliente, Servidor servidor, LocalDate dataInicio, int dias, double valorDiaria,
                  StatusContrato status) {
        this.id = id;
        this.cliente = cliente;
        this.servidor = servidor;
        this.dataInicio = dataInicio;
        this.dias = dias;
        this.valorDiaria = valorDiaria;
        this.status = status;
    }

    // ORCAMENTO -> PENDENTE: o cliente confirmou, falta pagar
    void registrar(int id) {
        if (status != StatusContrato.ORCAMENTO) {
            throw new IllegalStateException("Só um orçamento pode ser registrado.");
        }
        this.id = id;
        this.status = StatusContrato.PENDENTE;
    }

    // PENDENTE -> ATIVO: pagamento aprovado
    void ativar() {
        if (status != StatusContrato.PENDENTE) {
            throw new IllegalStateException("Só um contrato pendente pode ser ativado.");
        }
        this.status = StatusContrato.ATIVO;
    }

    // PENDENTE -> CANCELADO: pagamento não realizado
    void cancelar() {
        if (status != StatusContrato.PENDENTE) {
            throw new IllegalStateException("Só um contrato pendente pode ser cancelado.");
        }
        this.status = StatusContrato.CANCELADO;
    }

    void encerrar() {
        if (status != StatusContrato.ATIVO) {
            throw new IllegalStateException("Só um contrato ativo pode ser encerrado.");
        }
        this.status = StatusContrato.ENCERRADO;
    }

    public double getValorBruto() {
        return valorDiaria * dias;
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
    public double getValorDiaria() { return valorDiaria; }
    public boolean estaAtivo() { return status == StatusContrato.ATIVO; }
    public boolean estaPendente() { return status == StatusContrato.PENDENTE; }
    // Contratos que geraram receita (pagos)
    public boolean foiPago() { return status == StatusContrato.ATIVO || status == StatusContrato.ENCERRADO; }

    public boolean estaVencido() {
        if (this.status != StatusContrato.ATIVO) {
            return false;
        }
        LocalDate hoje = LocalDate.now();
        if (!hoje.isBefore(getDataFim())) {
            return true;
        } else {
            return false;
        }
    }
    public double calcularEstorno() {
        if (this.status != StatusContrato.ATIVO) {
            return 0;
        }
        LocalDate hoje = LocalDate.now();
        long diasRestantes = ChronoUnit.DAYS.between(hoje, getDataFim());
        if (diasRestantes <= 0) {
            return 0;
        }
        double valorPorDia = getValorTotal() / dias;
        return valorPorDia * diasRestantes;
    }
}
