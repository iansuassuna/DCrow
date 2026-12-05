package servidores;

import usuarios.Cliente;

public abstract class Servidor {
    protected String modeloCpu = null;
    protected double memoriaRAMGB = 0;
    protected String sistemaOperacional = null;
    protected double armazenamentoTotalGB = 0;
    protected StatusServidor status = StatusServidor.LIVRE;
    protected double usoMemoriaRAM = 0;
    protected double usoCpu = 0;
    protected double usoArmazenamentoGB = 0;
    protected Cliente cliente = null;
    protected double valorDiaria = 0;

    public Servidor(String modeloCpu, double usoArmazenamento, double usoMemoria, double usoCpu, double armazenamentoTotalGB, double usoMemoriaRAM, StatusServidor status, String sistemaOperacional, double armazenamentoGB, double memoriaRAMGB) {
        this.modeloCpu = modeloCpu;
        this.usoArmazenamentoGB = usoArmazenamento;
        this.usoCpu = usoCpu;
        this.armazenamentoTotalGB = armazenamentoTotalGB;
        this.usoMemoriaRAM = usoMemoriaRAM;
        this.status = status;
        this.sistemaOperacional = sistemaOperacional;
        this.memoriaRAMGB = memoriaRAMGB;
    }

    // RN01: só pode ser fretado se estiver livre (nem fretado, nem offline, nem em manutenção)
    public boolean estaDisponivel() {
        return status == StatusServidor.LIVRE;
    }

    // LIVRE -> RESERVADO: o cliente confirmou o frete e falta pagar
    public void reservar(Cliente cliente) {
        if (!estaDisponivel()) {
            throw new IllegalStateException("Servidor indisponível para frete (status: " + status + ").");
        }
        this.cliente = cliente;
        this.status = StatusServidor.RESERVADO;
    }

    // RESERVADO -> FRETADO: pagamento aprovado
    public void confirmarFrete() {
        if (status != StatusServidor.RESERVADO) {
            throw new IllegalStateException("Só um servidor reservado pode ter o frete confirmado (status: " + status + ").");
        }
        this.status = StatusServidor.FRETADO;
    }

    public void liberar() {
        this.cliente = null;
        this.status = StatusServidor.LIVRE;
    }

    public boolean estaFretadoPor(Cliente cliente) {
        return status == StatusServidor.FRETADO && pertenceA(cliente);
    }

    public boolean estaReservadoPor(Cliente cliente) {
        return status == StatusServidor.RESERVADO && pertenceA(cliente);
    }

    private boolean pertenceA(Cliente cliente) {
        return this.cliente != null && this.cliente.equals(cliente);
    }

    public double calcularValorFretacao(int dias) {
        return valorDiaria * dias;
    }

    public String getModeloCpu() {
        return modeloCpu;
    }

    public void setModeloCpu(String modeloCpu) {
        this.modeloCpu = modeloCpu;
    }

    public double getMemoriaRAMGB() {
        return memoriaRAMGB;
    }

    public void setMemoriaRAMGB(double memoriaRAMGB) {
        this.memoriaRAMGB = memoriaRAMGB;
    }

    public String getSistemaOperacional() {
        return sistemaOperacional;
    }

    public void setSistemaOperacional(String sistemaOperacional) {
        this.sistemaOperacional = sistemaOperacional;
    }

    public double getArmazenamentoTotalGB() {
        return armazenamentoTotalGB;
    }

    public void setArmazenamentoTotalGB(double armazenamentoTotalGB) {
        this.armazenamentoTotalGB = armazenamentoTotalGB;
    }

    public StatusServidor getStatus() {
        return status;
    }

    // Para OFFLINE/MANUTENCAO/LIVRE. Fretar passa obrigatoriamente por fretar(cliente).
    public void setStatus(StatusServidor status) {
        if (status == StatusServidor.RESERVADO || status == StatusServidor.FRETADO) {
            throw new IllegalArgumentException("Reserva e frete passam pelo GerenciadorFretes, não por setStatus.");
        }
        if (status == StatusServidor.LIVRE) {
            this.cliente = null;
        }
        this.status = status;
    }

    public double getUsoMemoriaRAM() {
        return usoMemoriaRAM;
    }

    public void setUsoMemoriaRAM(double usoMemoriaRAM) {
        this.usoMemoriaRAM = usoMemoriaRAM;
    }

    public double getUsoCpu() {
        return usoCpu;
    }

    public void setUsoCpu(double usoCpu) {
        this.usoCpu = usoCpu;
    }

    public double getUsoArmazenamentoGB() {
        return usoArmazenamentoGB;
    }

    public void setUsoArmazenamentoGB(double usoArmazenamentoGB) {
        this.usoArmazenamentoGB = usoArmazenamentoGB;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public double getValorDiaria() {
        return valorDiaria;
    }

    public void setValorDiaria(double valorDiaria) {
        if (valorDiaria < 0) {
            throw new IllegalArgumentException("O valor da diária não pode ser negativo.");
        }
        this.valorDiaria = valorDiaria;
    }
}