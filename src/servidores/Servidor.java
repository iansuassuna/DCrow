package servidores;

public abstract class Servidor {
    protected String modeloCpu = null;
    protected double memoriaRAMGB = 0;
    protected double armazenamentoGB = 0;
    protected String sistemaOperacional = null;
    protected String status = null;
    protected double usoMemoriaRAM = 0;
    protected double armazenamentoTotalGB = 0;
    protected double usoCpu = 0;
    protected double usoMemoria = 0;
    protected double usoArmazenamento = 0;

    public Servidor(String modeloCpu, double usoArmazenamento, double usoMemoria, double usoCpu, double armazenamentoTotalGB, double usoMemoriaRAM, String status, String sistemaOperacional, double armazenamentoGB, double memoriaRAMGB) {
        this.modeloCpu = modeloCpu;
        this.usoArmazenamento = usoArmazenamento;
        this.usoMemoria = usoMemoria;
        this.usoCpu = usoCpu;
        this.armazenamentoTotalGB = armazenamentoTotalGB;
        this.usoMemoriaRAM = usoMemoriaRAM;
        this.status = status;
        this.sistemaOperacional = sistemaOperacional;
        this.armazenamentoGB = armazenamentoGB;
        this.memoriaRAMGB = memoriaRAMGB;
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

    public double getArmazenamentoGB() {
        return armazenamentoGB;
    }

    public void setArmazenamentoGB(double armazenamentoGB) {
        this.armazenamentoGB = armazenamentoGB;
    }

    public String getSistemaOperacional() {
        return sistemaOperacional;
    }

    public void setSistemaOperacional(String sistemaOperacional) {
        this.sistemaOperacional = sistemaOperacional;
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

    public double getArmazenamentoTotalGB() {
        return armazenamentoTotalGB;
    }

    public void setArmazenamentoTotalGB(double armazenamentoTotalGB) {
        this.armazenamentoTotalGB = armazenamentoTotalGB;
    }

    public double getUsoCpu() {
        return usoCpu;
    }

    public void setUsoCpu(double usoCpu) {
        this.usoCpu = usoCpu;
    }

    public double getUsoMemoria() {
        return usoMemoria;
    }

    public void setUsoMemoria(double usoMemoria) {
        this.usoMemoria = usoMemoria;
    }

    public double getUsoArmazenamento() {
        return usoArmazenamento;
    }

    public void setUsoArmazenamento(double usoArmazenamento) {
        this.usoArmazenamento = usoArmazenamento;
    }
}