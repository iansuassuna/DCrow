package servidores;

public class ServidorStorage {
    private int qtdDiscos = 0;
    private String tipoDisco = null;
    private String nivelRaid = null;
    private double iopsMaximo = 0;
    private double capacidadeUtilDisponivel = 0;

    public ServidorStorage(int qtdDiscos, String tipoDisco, String nivelRaid, double iopsMaximo, double capacidadeUtilDisponivel) {
        this.qtdDiscos = qtdDiscos;
        this.tipoDisco = tipoDisco;
        this.nivelRaid = nivelRaid;
        this.iopsMaximo = iopsMaximo;
        this.capacidadeUtilDisponivel = capacidadeUtilDisponivel;
    }

}
