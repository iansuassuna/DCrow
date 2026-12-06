package servidores;

public class ServidorDedicado extends Servidor{

    public ServidorDedicado(String modeloCpu, double usoArmazenamento, double usoCpu, double armazenamentoTotalGB, double usoMemoriaRAM, EstadoOperacional estado, String sistemaOperacional,  double memoriaRAMGB) {
        super(modeloCpu, usoArmazenamento, usoCpu, armazenamentoTotalGB, usoMemoriaRAM, estado, sistemaOperacional, memoriaRAMGB);
    }
}
