package servidores;

import usuarios.Cliente;

public abstract class Servidor {
    public static final double TEMPERATURA_AMBIENTE = 25;

    private int id;
    protected String modeloCpu = null;
    protected double memoriaRAMGB = 0;
    protected String sistemaOperacional = null;
    protected double armazenamentoTotalGB = 0;
    protected StatusServidor status = StatusServidor.LIVRE;
    protected EstadoOperacional estado;
    protected double usoMemoriaRAM = 0;
    protected double usoCpu = 0;
    protected double usoArmazenamentoGB = 0;
    protected double temperatura = TEMPERATURA_AMBIENTE;
    protected Cliente cliente = null;
    protected double valorDiaria = 0;
    private Rack rack;

    public Servidor(String modeloCpu, double usoArmazenamento, double usoCpu, double armazenamentoTotalGB, double usoMemoriaRAM, EstadoOperacional estado, String sistemaOperacional, double memoriaRAMGB) {
        if (armazenamentoTotalGB <= 0 || memoriaRAMGB <= 0) {
            throw new IllegalArgumentException("Capacidade de RAM e armazenamento devem ser maiores que zero.");
        }
        if (usoArmazenamento < 0 || usoArmazenamento > armazenamentoTotalGB) {
            throw new IllegalArgumentException("Uso de armazenamento inválido.");
        }
        if (usoMemoriaRAM < 0 || usoMemoriaRAM > memoriaRAMGB) {
            throw new IllegalArgumentException("Uso de memória RAM inválido.");
        }
        if (usoCpu < 0 || usoCpu > 100) {
            throw new IllegalArgumentException("Uso de CPU deve estar entre 0 e 100%.");
        }
        if (estado == null) {
            throw new IllegalArgumentException("O estado operacional inicial não pode ser nulo.");
        }
        this.modeloCpu = modeloCpu;
        this.usoArmazenamentoGB = usoArmazenamento;
        this.usoCpu = usoCpu;
        this.armazenamentoTotalGB = armazenamentoTotalGB;
        this.usoMemoriaRAM = usoMemoriaRAM;
        this.estado = estado;
        this.sistemaOperacional = sistemaOperacional;
        this.memoriaRAMGB = memoriaRAMGB;
    }

    // Usado só ao carregar do arquivo, para voltar ao status em que o servidor foi salvo.
    void restaurarSituacaoComercial(StatusServidor status, Cliente cliente) {
        if (status != StatusServidor.LIVRE && cliente == null) {
            throw new IllegalArgumentException("Servidor " + status + " sem cliente.");
        }
        this.status = status;
        this.cliente = cliente;
    }

    void definirId(int id) {
        if (this.id != 0) {
            throw new IllegalStateException("O servidor já tem id.");
        }
        this.id = id;
    }

    // RN01: livre para frete e funcionando
    public boolean estaDisponivel() {
        return status == StatusServidor.LIVRE && estado == EstadoOperacional.LIGADO;
    }

    public void reservar(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("É obrigatório informar um cliente para reservar o servidor.");
        }
        if (!estaDisponivel()) {
            throw new IllegalStateException("Servidor indisponível para frete (status: " + status + ", estado: " + estado + ").");
        }
        this.cliente = cliente;
        this.status = StatusServidor.RESERVADO;
    }

    public void confirmarFrete() {
        if (status != StatusServidor.RESERVADO) {
            throw new IllegalStateException("Só um servidor reservado pode ter o frete confirmado (status: " + status + ").");
        }
        this.status = StatusServidor.FRETADO;
    }

    public void liberar() {
        this.cliente = null;
        this.status = StatusServidor.LIVRE;
    }

    public boolean estaLigado() {
        return estado == EstadoOperacional.LIGADO;
    }

    public void registrarLeitura(double usoCpu, double usoMemoriaRAM, double temperatura) {
        if (usoCpu < 0 || usoCpu > 100) {
            throw new IllegalArgumentException("Uso de CPU deve estar entre 0 e 100%.");
        }
        if (usoMemoriaRAM < 0 || usoMemoriaRAM > memoriaRAMGB) {
            throw new IllegalArgumentException("Uso de RAM deve estar entre 0 e " + memoriaRAMGB + "GB.");
        }
        this.usoCpu = usoCpu;
        this.usoMemoriaRAM = usoMemoriaRAM;
        this.temperatura = temperatura;
    }

    public void ligar() {
        if (estado != EstadoOperacional.DESLIGADO && estado != EstadoOperacional.ERRO) {
            throw new IllegalStateException("Só um servidor desligado ou com erro pode ser ligado (estado: " + estado + ").");
        }
        this.estado = EstadoOperacional.LIGADO;
    }

    public void desligar() {
        if (estado != EstadoOperacional.LIGADO && estado != EstadoOperacional.ERRO) {
            throw new IllegalStateException("Só um servidor ligado ou com erro pode ser desligado (estado: " + estado + ").");
        }
        this.estado = EstadoOperacional.DESLIGADO;
        zerarUso();
    }

    public void reiniciar() {
        if (estado != EstadoOperacional.LIGADO) {
            throw new IllegalStateException("Só um servidor ligado pode ser reiniciado (estado: " + estado + ").");
        }
        zerarUso();
    }

    public void formatar(String novoSistemaOperacional) {
        if (estado == EstadoOperacional.DESLIGADO) {
            throw new IllegalStateException("Um servidor desligado não pode ser formatado.");
        }
        this.sistemaOperacional = novoSistemaOperacional;
        this.usoArmazenamentoGB = 0;
    }

    public void entrarEmManutencao() {
        if (estado == EstadoOperacional.MANUTENCAO) {
            throw new IllegalStateException("O servidor já está em manutenção.");
        }
        this.estado = EstadoOperacional.MANUTENCAO;
        zerarUso();
    }

    public void sairDaManutencao() {
        if (estado != EstadoOperacional.MANUTENCAO) {
            throw new IllegalStateException("O servidor não está em manutenção.");
        }
        this.estado = EstadoOperacional.LIGADO;
    }

    private void zerarUso() {
        this.usoCpu = 0;
        this.usoMemoriaRAM = 0;
    }

    // RN03
    public void desligarEmergencia() {
        this.estado = EstadoOperacional.DESLIGADO;
        zerarUso();
    }
    public void registrarFalha() {
        if (estado == EstadoOperacional.DESLIGADO) {
            throw new IllegalStateException("Um servidor desligado não pode sofrer falha operacional.");
        }
        this.estado = EstadoOperacional.ERRO;
        zerarUso();
    }

    // Temperatura de um servidor ligado e ocioso; tipos que esquentam mais sobrescrevem.
    public double getTemperaturaBase() {
        return 30;
    }

    public double getPercentualMemoriaRAM() {
        if (memoriaRAMGB == 0) {
            return 0;
        }
        return usoMemoriaRAM / memoriaRAMGB * 100;
    }

    public double getPercentualArmazenamento() {
        if (armazenamentoTotalGB == 0) {
            return 0;
        }
        return usoArmazenamentoGB / armazenamentoTotalGB * 100;
    }

    public double getTemperatura() {
        return temperatura;
    }

    public boolean estaFretadoPor(Cliente cliente) {
        return status == StatusServidor.FRETADO && pertenceA(cliente);
    }

    public boolean estaReservadoPor(Cliente cliente) {
        return status == StatusServidor.RESERVADO && pertenceA(cliente);
    }

    private boolean pertenceA(Cliente cliente) {
        return this.cliente != null && this.cliente.equals(cliente);
    }

    public double calcularValorFretacao(int dias) {
        if (dias <= 0) {
            throw new IllegalArgumentException("A quantidade de dias para fretação deve ser maior que zero.");
        }
        return valorDiaria * dias;
    }

    public String getModeloCpu() {
        return modeloCpu;
    }

    public void setModeloCpu(String modeloCpu) {
        this.modeloCpu = modeloCpu;
    }

    public double getMemoriaRAMGB() {
        return memoriaRAMGB;
    }

    public void setMemoriaRAMGB(double memoriaRAMGB) {
        if (memoriaRAMGB <= 0 || memoriaRAMGB < usoMemoriaRAM) {
            throw new IllegalArgumentException("Capacidade de RAM inválida ou menor que o uso atual.");
        }
        this.memoriaRAMGB = memoriaRAMGB;
    }

    public String getSistemaOperacional() {
        return sistemaOperacional;
    }

    public void setSistemaOperacional(String sistemaOperacional) {
        this.sistemaOperacional = sistemaOperacional;
    }

    public double getArmazenamentoTotalGB() {
        return armazenamentoTotalGB;
    }

    public void setArmazenamentoTotalGB(double armazenamentoTotalGB) {
        if (armazenamentoTotalGB <= 0 || armazenamentoTotalGB < usoArmazenamentoGB) {
            throw new IllegalArgumentException("Capacidade de armazenamento inválida ou menor que o uso atual.");
        }
        this.armazenamentoTotalGB = armazenamentoTotalGB;
    }

    void definirRack(Rack rack) {
        this.rack = rack;
    }

    public Rack getRack() {
        return rack;
    }

    public int getId() {
        return id;
    }

    public StatusServidor getStatus() {
        return status;
    }

    public EstadoOperacional getEstado() {
        return estado;
    }

    public double getUsoMemoriaRAM() {
        return usoMemoriaRAM;
    }

    public void setUsoMemoriaRAM(double usoMemoriaRAM) {
        if (usoMemoriaRAM < 0 || usoMemoriaRAM > memoriaRAMGB) {
            throw new IllegalArgumentException("Uso de RAM deve estar entre 0 e " + memoriaRAMGB + "GB.");
        }
        this.usoMemoriaRAM = usoMemoriaRAM;
    }

    public double getUsoCpu() {
        return usoCpu;
    }

    public void setUsoCpu(double usoCpu) {
        if (usoCpu < 0 || usoCpu > 100) {
            throw new IllegalArgumentException("Uso de CPU deve estar entre 0 e 100%.");
        }
        this.usoCpu = usoCpu;
    }

    public double getUsoArmazenamentoGB() {
        return usoArmazenamentoGB;
    }

    public void setUsoArmazenamentoGB(double usoArmazenamentoGB) {
        if (usoArmazenamentoGB < 0 || usoArmazenamentoGB > armazenamentoTotalGB) {
            throw new IllegalArgumentException("Uso de armazenamento deve estar entre 0 e " + armazenamentoTotalGB + "GB.");
        }
        this.usoArmazenamentoGB = usoArmazenamentoGB;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public double getValorDiaria() {
        return valorDiaria;
    }

    public void setValorDiaria(double valorDiaria) {
        if (valorDiaria < 0) {
            throw new IllegalArgumentException("O valor da diária não pode ser negativo.");
        }
        this.valorDiaria = valorDiaria;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Servidor)) {
            return false;
        }
        Servidor outro = (Servidor) o;
        return id != 0 && id == outro.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
