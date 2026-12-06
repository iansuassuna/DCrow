package servidores;

public class ServidorGPU extends Servidor{

    private int quantidadeGPUs = 0;
    private String modeloGPU = null;
    private double memoriaVRAM = 0;
    private int nucleosCUDA = 0;
    private double potenciaMaxima = 0.0;

    public ServidorGPU(String modeloCpu, double usoArmazenamento, double usoCpu, double armazenamentoTotalGB, double usoMemoriaRAM, EstadoOperacional estado, String sistemaOperacional, double memoriaRAMGB, int quantidadeGPUs, String modeloGPU, double memoriaVRAM, int nucleosCUDA, double potenciaMaxima) {
        super(modeloCpu, usoArmazenamento, usoCpu, armazenamentoTotalGB, usoMemoriaRAM, estado, sistemaOperacional, memoriaRAMGB);
        validarEspecificacoes(quantidadeGPUs, memoriaVRAM, nucleosCUDA, potenciaMaxima);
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
    // Valida tudo antes de alterar, para não deixar a especificação pela metade.
    public void atualizarEspecificacoes(int quantidadeGPUs, String modeloGPU, double memoriaVRAM, int nucleosCUDA,
                                        double potenciaMaxima) {
        validarEspecificacoes(quantidadeGPUs, memoriaVRAM, nucleosCUDA, potenciaMaxima);
        this.quantidadeGPUs = quantidadeGPUs;
        this.modeloGPU = modeloGPU;
        this.memoriaVRAM = memoriaVRAM;
        this.nucleosCUDA = nucleosCUDA;
        this.potenciaMaxima = potenciaMaxima;
    }

    private void validarEspecificacoes(int quantidadeGPUs, double memoriaVRAM, int nucleosCUDA, double potenciaMaxima) {
        if (quantidadeGPUs <= 0) {
            throw new IllegalArgumentException("Quantidade de GPUs deve ser maior que zero.");
        }
        if (memoriaVRAM <= 0) {
            throw new IllegalArgumentException("Memória VRAM deve ser maior que zero.");
        }
        if (nucleosCUDA <= 0) {
            throw new IllegalArgumentException("Núcleos CUDA devem ser maiores que zero.");
        }
        if (potenciaMaxima <= 0) {
            throw new IllegalArgumentException("Potência máxima deve ser maior que zero.");
        }
    }

    public int getQuantidadeGPUs() {
        return quantidadeGPUs;
    }

    public void setQuantidadeGPUs(int quantidadeGPUs) {
        if (quantidadeGPUs <= 0) {
            throw new IllegalArgumentException("Quantidade de GPUs deve ser maior que zero.");
        }
        this.quantidadeGPUs = quantidadeGPUs;
    }

    public String getModeloGPU() {
        return modeloGPU;
    }

    public void setModeloGPU(String modeloGPU) {
        this.modeloGPU = modeloGPU;
    }

    public double getMemoriaVRAM() {
        return memoriaVRAM;
    }

    public void setMemoriaVRAM(double memoriaVRAM) {
        if (memoriaVRAM <= 0) {
            throw new IllegalArgumentException("Memória VRAM deve ser maior que zero.");
        }
        this.memoriaVRAM = memoriaVRAM;
    }

    public int getNucleosCUDA() {
        return nucleosCUDA;
    }

    public void setNucleosCUDA(int nucleosCUDA) {
        if (nucleosCUDA <= 0) {
            throw new IllegalArgumentException("Núcleos CUDA devem ser maiores que zero.");
        }
        this.nucleosCUDA = nucleosCUDA;
    }

    public double getPotenciaMaxima() {
        return potenciaMaxima;
    }

    public void setPotenciaMaxima(double potenciaMaxima) {
        if (potenciaMaxima <= 0) {
            throw new IllegalArgumentException("Potência máxima deve ser maior que zero.");
        }
        this.potenciaMaxima = potenciaMaxima;
    }
}

