package servidores;

public class ServidorDedicado extends Servidor{

    public ServidorDedicado(String modeloCpu, double usoArmazenamento, double usoMemoria, double usoCpu, double armazenamentoTotalGB, double usoMemoriaRAM, EstadoOperacional estado, String sistemaOperacional, double armazenamentoGB, double memoriaRAMGB) {
        super(modeloCpu, usoArmazenamento, usoCpu, armazenamentoTotalGB, usoMemoriaRAM, estado, sistemaOperacional, memoriaRAMGB);
    }
}
