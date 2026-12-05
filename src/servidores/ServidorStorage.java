package servidores;

public class ServidorStorage extends Servidor{
    private int qtdDiscos = 0;
    private String tipoDisco = null;
    private String nivelRaid = null;
    private double iopsMaximo = 0;
    private double capacidadeUtilDisponivel = 0;

    public ServidorStorage(String modeloCpu, double usoArmazenamento, double usoMemoria, double usoCpu, double armazenamentoTotalGB, double usoMemoriaRAM, StatusServidor status, String sistemaOperacional, double armazenamentoGB, double memoriaRAMGB,int qtdDiscos, String tipoDisco, String nivelRaid, double iopsMaximo, double capacidadeUtilDisponivel) {
        super(modeloCpu, usoArmazenamento, usoMemoria, usoCpu, armazenamentoTotalGB, usoMemoriaRAM, status, sistemaOperacional, armazenamentoGB, memoriaRAMGB);
        this.qtdDiscos = qtdDiscos;
        this.tipoDisco = tipoDisco;
        this.nivelRaid = nivelRaid;
        this.iopsMaximo = iopsMaximo;
        this.capacidadeUtilDisponivel = capacidadeUtilDisponivel;
    }

}
