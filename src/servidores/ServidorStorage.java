package servidores;

public class ServidorStorage extends Servidor{
    private int qtdDiscos = 0;
    private String tipoDisco = null;
    private String nivelRaid = null;
    private double iopsMaximo = 0;
    private double capacidadeUtilDisponivel = 0;

    public ServidorStorage(String modeloCpu, double usoArmazenamento, double usoCpu, double armazenamentoTotalGB, double usoMemoriaRAM, EstadoOperacional estado, String sistemaOperacional, double memoriaRAMGB,int qtdDiscos, String tipoDisco, String nivelRaid, double iopsMaximo, double capacidadeUtilDisponivel) {
        super(modeloCpu, usoArmazenamento, usoCpu, armazenamentoTotalGB, usoMemoriaRAM, estado, sistemaOperacional, memoriaRAMGB);
        validarEspecificacoes(qtdDiscos, iopsMaximo, capacidadeUtilDisponivel);
        this.qtdDiscos = qtdDiscos;
        this.tipoDisco = tipoDisco;
        this.nivelRaid = nivelRaid;
        this.iopsMaximo = iopsMaximo;
        this.capacidadeUtilDisponivel = capacidadeUtilDisponivel;
    }
    // Valida tudo antes de alterar, para não deixar a especificação pela metade.
    public void atualizarEspecificacoes(int qtdDiscos, String tipoDisco, String nivelRaid, double iopsMaximo,
                                        double capacidadeUtilDisponivel) {
        validarEspecificacoes(qtdDiscos, iopsMaximo, capacidadeUtilDisponivel);
        this.qtdDiscos = qtdDiscos;
        this.tipoDisco = tipoDisco;
        this.nivelRaid = nivelRaid;
        this.iopsMaximo = iopsMaximo;
        this.capacidadeUtilDisponivel = capacidadeUtilDisponivel;
    }

    private void validarEspecificacoes(int qtdDiscos, double iopsMaximo, double capacidadeUtilDisponivel) {
        if (qtdDiscos <= 0) {
            throw new IllegalArgumentException("Quantidade de discos deve ser maior que zero.");
        }
        if (iopsMaximo <= 0) {
            throw new IllegalArgumentException("IOPS máximo deve ser maior que zero.");
        }
        if (capacidadeUtilDisponivel <= 0) {
            throw new IllegalArgumentException("Capacidade útil deve ser maior que zero.");
        }
    }

    public void setQtdDiscos(int qtdDiscos) {
        validarEspecificacoes(qtdDiscos, iopsMaximo, capacidadeUtilDisponivel);
        this.qtdDiscos = qtdDiscos;
    }

    public void setTipoDisco(String tipoDisco) {
        this.tipoDisco = tipoDisco;
    }

    public void setNivelRaid(String nivelRaid) {
        this.nivelRaid = nivelRaid;
    }

    public void setIopsMaximo(double iopsMaximo) {
        validarEspecificacoes(qtdDiscos, iopsMaximo, capacidadeUtilDisponivel);
        this.iopsMaximo = iopsMaximo;
    }

    public void setCapacidadeUtilDisponivel(double capacidadeUtilDisponivel) {
        validarEspecificacoes(qtdDiscos, iopsMaximo, capacidadeUtilDisponivel);
        this.capacidadeUtilDisponivel = capacidadeUtilDisponivel;
    }

    public int getQtdDiscos() { return qtdDiscos; }
    public String getTipoDisco() { return tipoDisco; }
    public String getNivelRaid() { return nivelRaid; }
    public double getIopsMaximo() { return iopsMaximo; }
    public double getCapacidadeUtilDisponivel() { return capacidadeUtilDisponivel; }
}
