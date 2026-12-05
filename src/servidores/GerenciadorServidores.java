package servidores;

import java.util.ArrayList;
import java.util.List;

public class GerenciadorServidores {
    private List<Servidor> servidores;

    public GerenciadorServidores() {
        this.servidores = new ArrayList<>();
    }

    public void adicionarServidor(Servidor servidor) {
        this.servidores.add(servidor);
    }

    public void criarServidorDedicado(String modeloCpu, double usoArmazenamento, double usoMemoria, double usoCpu, double armazenamentoTotalGB,
                                      double usoMemoriaRAM, String status, String sistemaOperacional, double armazenamentoGB, double memoriaRAMGB){
        this.servidores.add(new ServidorDedicado(modeloCpu, usoArmazenamento, usoMemoria, usoCpu, armazenamentoTotalGB,
                usoMemoriaRAM, status, sistemaOperacional, armazenamentoGB, memoriaRAMGB));
    }

    public void criarServidorGPU(String modeloCpu, double usoArmazenamento, double usoMemoria, double usoCpu, double armazenamentoTotalGB,
                                 double usoMemoriaRAM, String status, String sistemaOperacional, double armazenamentoGB, double memoriaRAMGB,
                                 int quantidadeGPUs, String modeloGPU, double memoriaVRAM, int nucleosCUDA, double potenciaMaxima){

        this.servidores.add(new ServidorGPU(
                modeloCpu,usoArmazenamento,usoMemoria,usoCpu,armazenamentoTotalGB,usoMemoriaRAM,status,sistemaOperacional,
                armazenamentoGB,memoriaRAMGB,quantidadeGPUs,modeloGPU,memoriaVRAM,nucleosCUDA,potenciaMaxima));
    }

    public void criarServidorStorage(String modeloCpu, double usoArmazenamento, double usoMemoria, double usoCpu, double armazenamentoTotalGB,
                                     double usoMemoriaRAM, String status, String sistemaOperacional, double armazenamentoGB, double memoriaRAMGB,
                                     int qtdDiscos, String tipoDisco, String nivelRaid, double iopsMaximo, double capacidadeUtilDisponivel){

        this.servidores.add(new ServidorStorage(modeloCpu,usoArmazenamento,usoMemoria,usoCpu,armazenamentoTotalGB,
                usoMemoriaRAM,status,sistemaOperacional,armazenamentoGB,memoriaRAMGB,qtdDiscos,tipoDisco,nivelRaid,iopsMaximo,capacidadeUtilDisponivel));

    }

    public void removerServidor(Servidor servidor) {
        this.servidores.remove(servidor);
    }

    public List<Servidor> getServidores() {
        return this.servidores;
    }
}