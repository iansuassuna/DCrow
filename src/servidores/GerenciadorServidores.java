package servidores;

import usuarios.Cliente;

import java.util.ArrayList;
import java.util.List;

public class GerenciadorServidores {
    private List<Servidor> servidores;
    private final List<Rack> racks;
    private int proximoId;
    private int proximoIdRack;

    public GerenciadorServidores() {
        this.servidores = new ArrayList<>();
        this.racks = new ArrayList<>();
        this.proximoId = 1;
        this.proximoIdRack = 1;
    }

    public void adicionarServidor(Servidor servidor) {
        registrar(servidor);
    }

    public void adicionarServidor(Servidor servidor, Rack rack) throws InventarioException {
        if (servidor.getMemoriaRAMGB() <= 0 || servidor.getArmazenamentoTotalGB() <= 0) {
            throw new InventarioException("Memória RAM e armazenamento devem ser maiores que zero.");
        }
        verificarVaga(rack);
        registrar(servidor);
        rack.adicionar(servidor);
        servidor.definirRack(rack);
    }

    public Rack criarRack(String nome, String localizacao, int capacidade) throws InventarioException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new InventarioException("Informe o nome do rack.");
        }
        if (capacidade <= 0) {
            throw new InventarioException("A capacidade do rack deve ser de pelo menos 1 servidor.");
        }
        if (buscarRackPorNome(nome.trim()) != null) {
            throw new InventarioException("Já existe um rack chamado " + nome.trim() + ".");
        }
        Rack rack = new Rack(proximoIdRack, nome.trim(), localizacao, capacidade);
        proximoIdRack++;
        racks.add(rack);
        return rack;
    }

    public void removerRack(Rack rack) throws InventarioException {
        if (!rack.estaVazio()) {
            throw new InventarioException("O rack " + rack.getNome() + " ainda tem servidores. Mova-os antes de removê-lo.");
        }
        racks.remove(rack);
    }

    public void moverParaRack(Servidor servidor, Rack destino) throws InventarioException {
        if (destino.equals(servidor.getRack())) {
            throw new InventarioException("O servidor #" + servidor.getId() + " já está no rack " + destino.getNome() + ".");
        }
        verificarVaga(destino);
        if (servidor.getRack() != null) {
            servidor.getRack().remover(servidor);
        }
        destino.adicionar(servidor);
        servidor.definirRack(destino);
    }

    private void verificarVaga(Rack rack) throws InventarioException {
        if (rack.estaCheio()) {
            throw new InventarioException("O rack " + rack.getNome() + " está cheio (" + rack.getCapacidade() + " servidores).");
        }
    }

    public Rack buscarRackPorId(int id) {
        for (Rack rack : racks) {
            if (rack.getId() == id) {
                return rack;
            }
        }
        return null;
    }

    public Rack buscarRackPorNome(String nome) {
        for (Rack rack : racks) {
            if (rack.getNome().equalsIgnoreCase(nome)) {
                return rack;
            }
        }
        return null;
    }

    public List<Rack> getRacks() {
        return racks;
    }

    public List<Servidor> listarSemRack() {
        List<Servidor> resultado = new ArrayList<>();
        for (Servidor servidor : servidores) {
            if (servidor.getRack() == null) {
                resultado.add(servidor);
            }
        }
        return resultado;
    }

    public int contarVagasLivres() {
        int total = 0;
        for (Rack rack : racks) {
            total += rack.getVagasLivres();
        }
        return total;
    }

    private void registrar(Servidor servidor) {
        servidor.definirId(proximoId);
        proximoId++;
        this.servidores.add(servidor);
    }

    public Servidor buscarPorId(int id) {
        for (Servidor servidor : servidores) {
            if (servidor.getId() == id) {
                return servidor;
            }
        }
        return null;
    }

    public Servidor criarServidorDedicado(String modeloCpu, double usoArmazenamento, double usoMemoria, double usoCpu, double armazenamentoTotalGB,
                                      double usoMemoriaRAM, EstadoOperacional estado, String sistemaOperacional, double armazenamentoGB, double memoriaRAMGB){
        Servidor servidor = new ServidorDedicado(modeloCpu, usoArmazenamento, usoMemoria, usoCpu, armazenamentoTotalGB,
                usoMemoriaRAM, estado, sistemaOperacional, armazenamentoGB, memoriaRAMGB);
        registrar(servidor);
        return servidor;
    }

    public Servidor criarServidorGPU(String modeloCpu, double usoArmazenamento, double usoMemoria, double usoCpu, double armazenamentoTotalGB,
                                 double usoMemoriaRAM, EstadoOperacional estado, String sistemaOperacional, double armazenamentoGB, double memoriaRAMGB,
                                 int quantidadeGPUs, String modeloGPU, double memoriaVRAM, int nucleosCUDA, double potenciaMaxima){

        Servidor servidor = new ServidorGPU(
                modeloCpu,usoArmazenamento,usoMemoria,usoCpu,armazenamentoTotalGB,usoMemoriaRAM,estado,sistemaOperacional,
                armazenamentoGB,memoriaRAMGB,quantidadeGPUs,modeloGPU,memoriaVRAM,nucleosCUDA,potenciaMaxima);
        registrar(servidor);
        return servidor;
    }

    public Servidor criarServidorStorage(String modeloCpu, double usoArmazenamento, double usoMemoria, double usoCpu, double armazenamentoTotalGB,
                                     double usoMemoriaRAM, EstadoOperacional estado, String sistemaOperacional, double armazenamentoGB, double memoriaRAMGB,
                                     int qtdDiscos, String tipoDisco, String nivelRaid, double iopsMaximo, double capacidadeUtilDisponivel){

        Servidor servidor = new ServidorStorage(modeloCpu,usoArmazenamento,usoMemoria,usoCpu,armazenamentoTotalGB,
                usoMemoriaRAM,estado,sistemaOperacional,armazenamentoGB,memoriaRAMGB,qtdDiscos,tipoDisco,nivelRaid,iopsMaximo,capacidadeUtilDisponivel);
        registrar(servidor);
        return servidor;

    }

    // Para remover pelo painel use ControleRemoto.removerServidor, que aplica a RN02.
    public void removerServidor(Servidor servidor) {
        if (servidor.getRack() != null) {
            servidor.getRack().remover(servidor);
            servidor.definirRack(null);
        }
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

    public List<Servidor> listarPorEstado(EstadoOperacional estado) {
        List<Servidor> resultado = new ArrayList<>();
        for (Servidor servidor : servidores) {
            if (servidor.getEstado() == estado) {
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