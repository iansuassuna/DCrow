package servidores;

public class ServidorGPU extends Servidor{

    private int quantidadeGPUs = 0;
    private String modeloGPU = null;
    private double memoriaVRAM = 0;
    private int nucleosCUDA = 0;
    private double potenciaMaxima = 0.0;

    public ServidorGPU(String modeloCpu, double usoArmazenamento, double usoMemoria, double usoCpu, double armazenamentoTotalGB, double usoMemoriaRAM, EstadoOperacional estado, String sistemaOperacional, double armazenamentoGB, double memoriaRAMGB, int quantidadeGPUs, String modeloGPU, double memoriaVRAM, int nucleosCUDA, double potenciaMaxima) {
        super(modeloCpu, usoArmazenamento, usoMemoria, usoCpu, armazenamentoTotalGB, usoMemoriaRAM, estado, sistemaOperacional, armazenamentoGB, memoriaRAMGB);
        this.quantidadeGPUs = quantidadeGPUs;
        this.modeloGPU = modeloGPU;
        this.memoriaVRAM = memoriaVRAM;
        this.nucleosCUDA = nucleosCUDA;
        this.potenciaMaxima = potenciaMaxima;
    }

    @Override
    public double getTemperaturaBase() {
        return 40;
    }
}
