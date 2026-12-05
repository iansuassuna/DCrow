package servidores;

public class ServidorDedicado extends Servidor{

    public ServidorDedicado(String modeloCpu, double usoArmazenamento, double usoMemoria, double usoCpu, double armazenamentoTotalGB, double usoMemoriaRAM, StatusServidor status, String sistemaOperacional, double armazenamentoGB, double memoriaRAMGB) {
        super(modeloCpu, usoArmazenamento, usoMemoria, usoCpu, armazenamentoTotalGB, usoMemoriaRAM, status, sistemaOperacional, armazenamentoGB, memoriaRAMGB);
    }
}
