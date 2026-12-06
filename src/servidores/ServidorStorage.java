package servidores;

public class ServidorStorage extends Servidor{
    private int qtdDiscos = 0;
    private String tipoDisco = null;
    private String nivelRaid = null;
    private double iopsMaximo = 0;
    private double capacidadeUtilDisponivel = 0;

    public ServidorStorage(String modeloCpu, double usoArmazenamento, double usoCpu, double armazenamentoTotalGB, double usoMemoriaRAM, EstadoOperacional estado, String sistemaOperacional, double memoriaRAMGB,int qtdDiscos, String tipoDisco, String nivelRaid, double iopsMaximo, double capacidadeUtilDisponivel) {
        super(modeloCpu, usoArmazenamento, usoCpu, armazenamentoTotalGB, usoMemoriaRAM, estado, sistemaOperacional, memoriaRAMGB);
        this.qtdDiscos = qtdDiscos;
        this.tipoDisco = tipoDisco;
        this.nivelRaid = nivelRaid;
        this.iopsMaximo = iopsMaximo;
        this.capacidadeUtilDisponivel = capacidadeUtilDisponivel;
    }
    public void setQtdDiscos(int qtdDiscos) {
        this.qtdDiscos = qtdDiscos;
    }

    public void setTipoDisco(String tipoDisco) {
        this.tipoDisco = tipoDisco;
    }

    public void setNivelRaid(String nivelRaid) {
        this.nivelRaid = nivelRaid;
    }

    public void setIopsMaximo(double iopsMaximo) {
        this.iopsMaximo = iopsMaximo;
    }

    public void setCapacidadeUtilDisponivel(double capacidadeUtilDisponivel) {
        this.capacidadeUtilDisponivel = capacidadeUtilDisponivel;
    }
}
