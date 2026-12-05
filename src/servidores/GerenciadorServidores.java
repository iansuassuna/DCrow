package servidores;

import usuarios.Cliente;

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

    public Servidor criarServidorDedicado(String modeloCpu, double usoArmazenamento, double usoMemoria, double usoCpu, double armazenamentoTotalGB,
                                      double usoMemoriaRAM, StatusServidor status, String sistemaOperacional, double armazenamentoGB, double memoriaRAMGB){
        Servidor servidor = new ServidorDedicado(modeloCpu, usoArmazenamento, usoMemoria, usoCpu, armazenamentoTotalGB,
                usoMemoriaRAM, status, sistemaOperacional, armazenamentoGB, memoriaRAMGB);
        this.servidores.add(servidor);
        return servidor;
    }

    public Servidor criarServidorGPU(String modeloCpu, double usoArmazenamento, double usoMemoria, double usoCpu, double armazenamentoTotalGB,
                                 double usoMemoriaRAM, StatusServidor status, String sistemaOperacional, double armazenamentoGB, double memoriaRAMGB,
                                 int quantidadeGPUs, String modeloGPU, double memoriaVRAM, int nucleosCUDA, double potenciaMaxima){

        Servidor servidor = new ServidorGPU(
                modeloCpu,usoArmazenamento,usoMemoria,usoCpu,armazenamentoTotalGB,usoMemoriaRAM,status,sistemaOperacional,
                armazenamentoGB,memoriaRAMGB,quantidadeGPUs,modeloGPU,memoriaVRAM,nucleosCUDA,potenciaMaxima);
        this.servidores.add(servidor);
        return servidor;
    }

    public Servidor criarServidorStorage(String modeloCpu, double usoArmazenamento, double usoMemoria, double usoCpu, double armazenamentoTotalGB,
                                     double usoMemoriaRAM, StatusServidor status, String sistemaOperacional, double armazenamentoGB, double memoriaRAMGB,
                                     int qtdDiscos, String tipoDisco, String nivelRaid, double iopsMaximo, double capacidadeUtilDisponivel){

        Servidor servidor = new ServidorStorage(modeloCpu,usoArmazenamento,usoMemoria,usoCpu,armazenamentoTotalGB,
                usoMemoriaRAM,status,sistemaOperacional,armazenamentoGB,memoriaRAMGB,qtdDiscos,tipoDisco,nivelRaid,iopsMaximo,capacidadeUtilDisponivel);
        this.servidores.add(servidor);
        return servidor;

    }

    public void removerServidor(Servidor servidor) {
        this.servidores.remove(servidor);
    }

    public List<Servidor> getServidores() {
        return this.servidores;
    }

    public List<Servidor> listarDisponiveis() {
        List<Servidor> disponiveis = new ArrayList<>();
        for (Servidor servidor : servidores) {
            if (servidor.estaDisponivel()) {
                disponiveis.add(servidor);
            }
        }
        return disponiveis;
    }

    public List<Servidor> listarPorStatus(StatusServidor status) {
        List<Servidor> resultado = new ArrayList<>();
        for (Servidor servidor : servidores) {
            if (servidor.getStatus() == status) {
                resultado.add(servidor);
            }
        }
        return resultado;
    }

    public List<Servidor> listarReservadosPor(Cliente cliente) {
        List<Servidor> reservados = new ArrayList<>();
        for (Servidor servidor : servidores) {
            if (servidor.estaReservadoPor(cliente)) {
                reservados.add(servidor);
            }
        }
        return reservados;
    }

    public List<Servidor> listarFretadosPor(Cliente cliente) {
        List<Servidor> fretados = new ArrayList<>();
        for (Servidor servidor : servidores) {
            if (servidor.estaFretadoPor(cliente)) {
                fretados.add(servidor);
            }
        }
        return fretados;
    }
}