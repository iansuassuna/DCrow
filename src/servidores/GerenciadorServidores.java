package servidores;

import arquivo.Campos;
import usuarios.Cliente;
import usuarios.GerenciadorUsuarios;
import usuarios.Usuario;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GerenciadorServidores {
    private List<Servidor> servidores;
    private final List<Rack> racks;
    // Saem do inventário, mas continuam no histórico (alertas, comandos, contratos e chamados antigos).
    private final List<Servidor> removidos;
    private int proximoId;
    private int proximoIdRack;

    public GerenciadorServidores() {
        this.servidores = new ArrayList<>();
        this.racks = new ArrayList<>();
        this.removidos = new ArrayList<>();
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

    public Servidor criarServidorDedicado(String modeloCpu, double usoArmazenamento, double usoCpu, double armazenamentoTotalGB,
                                          double usoMemoriaRAM, EstadoOperacional estado, String sistemaOperacional, double memoriaRAMGB) {
        Servidor servidor = new ServidorDedicado(modeloCpu, usoArmazenamento, usoCpu, armazenamentoTotalGB,
                usoMemoriaRAM, estado, sistemaOperacional, memoriaRAMGB);
        registrar(servidor);
        return servidor;
    }

    public Servidor criarServidorGPU(String modeloCpu, double usoArmazenamento, double usoCpu, double armazenamentoTotalGB,
                                     double usoMemoriaRAM, EstadoOperacional estado, String sistemaOperacional, double memoriaRAMGB,
                                     int quantidadeGPUs, String modeloGPU, double memoriaVRAM, int nucleosCUDA, double potenciaMaxima) {
        Servidor servidor = new ServidorGPU(modeloCpu, usoArmazenamento, usoCpu, armazenamentoTotalGB,
                usoMemoriaRAM, estado, sistemaOperacional, memoriaRAMGB,
                quantidadeGPUs, modeloGPU, memoriaVRAM, nucleosCUDA, potenciaMaxima);
        registrar(servidor);
        return servidor;
    }

    public Servidor criarServidorStorage(String modeloCpu, double usoArmazenamento, double usoCpu, double armazenamentoTotalGB,
                                         double usoMemoriaRAM, EstadoOperacional estado, String sistemaOperacional, double memoriaRAMGB,
                                         int qtdDiscos, String tipoDisco, String nivelRaid, double iopsMaximo, double capacidadeUtilDisponivel) {
        Servidor servidor = new ServidorStorage(modeloCpu, usoArmazenamento, usoCpu, armazenamentoTotalGB,
                usoMemoriaRAM, estado, sistemaOperacional, memoriaRAMGB,
                qtdDiscos, tipoDisco, nivelRaid, iopsMaximo, capacidadeUtilDisponivel);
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
        this.removidos.add(servidor);
    }

    public Servidor buscarPorIdIncluindoRemovidos(int id) {
        Servidor servidor = buscarPorId(id);
        if (servidor != null) {
            return servidor;
        }
        for (Servidor removido : removidos) {
            if (removido.getId() == id) {
                return removido;
            }
        }
        return null;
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

    // Arquivo racks.txt: id;nome;localizacao;capacidade
    public void salvarRacks(PrintWriter saida) {
        for (Rack rack : racks) {
            saida.println(rack.getId() + ";" + Campos.texto(rack.getNome()) + ";"
                    + Campos.texto(rack.getLocalizacao()) + ";" + rack.getCapacidade());
        }
    }

    public void carregarRack(Scanner campos) {
        int id = campos.nextInt();
        String nome = Campos.lerTexto(campos);
        String localizacao = Campos.lerTexto(campos);
        int capacidade = campos.nextInt();
        if (buscarRackPorId(id) != null) {
            throw new IllegalArgumentException("Rack " + id + " repetido.");
        }
        racks.add(new Rack(id, nome, localizacao, capacidade));
        proximoIdRack = Math.max(proximoIdRack, id + 1);
    }

    // Arquivo servidores.txt:
    // id;ATIVO/REMOVIDO;tipo;cpu;ramGB;discoGB;usoDiscoGB;SO;diaria;estado;status;idCliente;idRack;campos do tipo
    public void salvarServidores(PrintWriter saida) {
        for (Servidor servidor : servidores) {
            saida.println(descreverParaArquivo(servidor, "ATIVO"));
        }
        for (Servidor servidor : removidos) {
            saida.println(descreverParaArquivo(servidor, "REMOVIDO"));
        }
    }

    private String descreverParaArquivo(Servidor servidor, String situacao) {
        String idCliente = null;
        if (servidor.getCliente() != null) {
            idCliente = servidor.getCliente().getId();
        }
        String idRack = Campos.VAZIO;
        if (servidor.getRack() != null) {
            idRack = String.valueOf(servidor.getRack().getId());
        }
        String linha = servidor.getId() + ";" + situacao + ";" + tipoParaArquivo(servidor) + ";"
                + Campos.texto(servidor.getModeloCpu()) + ";" + servidor.getMemoriaRAMGB() + ";"
                + servidor.getArmazenamentoTotalGB() + ";" + servidor.getUsoArmazenamentoGB() + ";"
                + Campos.texto(servidor.getSistemaOperacional()) + ";" + servidor.getValorDiaria() + ";"
                + servidor.getEstado() + ";" + servidor.getStatus() + ";" + Campos.texto(idCliente) + ";" + idRack;
        if (servidor instanceof ServidorGPU) {
            ServidorGPU gpu = (ServidorGPU) servidor;
            linha += ";" + gpu.getQuantidadeGPUs() + ";" + Campos.texto(gpu.getModeloGPU()) + ";"
                    + gpu.getMemoriaVRAM() + ";" + gpu.getNucleosCUDA() + ";" + gpu.getPotenciaMaxima();
        } else if (servidor instanceof ServidorStorage) {
            ServidorStorage storage = (ServidorStorage) servidor;
            linha += ";" + storage.getQtdDiscos() + ";" + Campos.texto(storage.getTipoDisco()) + ";"
                    + Campos.texto(storage.getNivelRaid()) + ";" + storage.getIopsMaximo() + ";"
                    + storage.getCapacidadeUtilDisponivel();
        }
        return linha;
    }

    private String tipoParaArquivo(Servidor servidor) {
        if (servidor instanceof ServidorGPU) {
            return "GPU";
        }
        if (servidor instanceof ServidorStorage) {
            return "STORAGE";
        }
        return "DEDICADO";
    }

    public void carregarServidor(Scanner campos, GerenciadorUsuarios gerenciadorUsuarios) {
        int id = campos.nextInt();
        String situacao = campos.next();
        String tipo = campos.next();
        String modeloCpu = Campos.lerTexto(campos);
        double memoriaRAMGB = campos.nextDouble();
        double armazenamentoGB = campos.nextDouble();
        double usoArmazenamentoGB = campos.nextDouble();
        String sistemaOperacional = Campos.lerTexto(campos);
        double valorDiaria = campos.nextDouble();
        EstadoOperacional estado = EstadoOperacional.valueOf(campos.next());
        StatusServidor status = StatusServidor.valueOf(campos.next());
        String idCliente = Campos.lerTexto(campos);
        String idRack = Campos.lerTexto(campos);

        if (buscarPorIdIncluindoRemovidos(id) != null) {
            throw new IllegalArgumentException("Servidor " + id + " repetido.");
        }

        Servidor servidor;
        if (tipo.equals("DEDICADO")) {
            servidor = new ServidorDedicado(modeloCpu, usoArmazenamentoGB, 0, armazenamentoGB, 0,
                    estado, sistemaOperacional, memoriaRAMGB);
        } else if (tipo.equals("GPU")) {
            int quantidadeGPUs = campos.nextInt();
            String modeloGPU = Campos.lerTexto(campos);
            double memoriaVRAM = campos.nextDouble();
            int nucleosCUDA = campos.nextInt();
            double potenciaMaxima = campos.nextDouble();
            servidor = new ServidorGPU(modeloCpu, usoArmazenamentoGB, 0, armazenamentoGB, 0,
                    estado, sistemaOperacional, memoriaRAMGB,
                    quantidadeGPUs, modeloGPU, memoriaVRAM, nucleosCUDA, potenciaMaxima);
        } else if (tipo.equals("STORAGE")) {
            int qtdDiscos = campos.nextInt();
            String tipoDisco = Campos.lerTexto(campos);
            String nivelRaid = Campos.lerTexto(campos);
            double iopsMaximo = campos.nextDouble();
            double capacidadeUtil = campos.nextDouble();
            servidor = new ServidorStorage(modeloCpu, usoArmazenamentoGB, 0, armazenamentoGB, 0,
                    estado, sistemaOperacional, memoriaRAMGB,
                    qtdDiscos, tipoDisco, nivelRaid, iopsMaximo, capacidadeUtil);
        } else {
            throw new IllegalArgumentException("Tipo de servidor desconhecido: " + tipo + ".");
        }

        Cliente cliente = null;
        if (idCliente != null) {
            Usuario usuario = gerenciadorUsuarios.buscarUsuarioPorId(idCliente);
            if (!(usuario instanceof Cliente)) {
                throw new IllegalArgumentException("Cliente " + idCliente + " não encontrado.");
            }
            cliente = (Cliente) usuario;
        }
        Rack rack = null;
        if (idRack != null) {
            rack = buscarRackPorId(Integer.parseInt(idRack));
            if (rack == null) {
                throw new IllegalArgumentException("Rack " + idRack + " não encontrado.");
            }
        }

        servidor.definirId(id);
        servidor.setValorDiaria(valorDiaria);
        servidor.restaurarSituacaoComercial(status, cliente);
        if (situacao.equals("REMOVIDO")) {
            removidos.add(servidor);
        } else {
            servidores.add(servidor);
            if (rack != null) {
                rack.adicionar(servidor);
                servidor.definirRack(rack);
            }
        }
        proximoId = Math.max(proximoId, id + 1);
    }
}
