package servidores;

import clientes.Cliente;

public abstract class Servidor {
    protected String modeloCpu = null;
    protected double memoriaRAMGB = 0;
    protected String sistemaOperacional = null;
    protected double armazenamentoTotalGB = 0;
    protected String status = null;
    protected double usoMemoriaRAM = 0;
    protected double usoCpu = 0;
    protected double usoArmazenamentoGB = 0;
    protected boolean fretado = false;
    protected Cliente cliente = null;
    protected double valorDiaria = 0;

    public Servidor(String modeloCpu, double usoArmazenamento, double usoMemoria, double usoCpu, double armazenamentoTotalGB, double usoMemoriaRAM, String status, String sistemaOperacional, double armazenamentoGB, double memoriaRAMGB) {
        this.modeloCpu = modeloCpu;
        this.usoArmazenamentoGB = usoArmazenamento;
        this.usoCpu = usoCpu;
        this.armazenamentoTotalGB = armazenamentoTotalGB;
        this.usoMemoriaRAM = usoMemoriaRAM;
        this.status = status;
        this.sistemaOperacional = sistemaOperacional;
        this.memoriaRAMGB = memoriaRAMGB;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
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

    public boolean isFretado() {
        return fretado;
    }

    public void setFretado(boolean fretado) {
        this.fretado = fretado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public double getValorDiaria() {
        return valorDiaria;
    }

    public void setValorDiaria(double valorDiaria) {
        this.valorDiaria = valorDiaria;
    }
}