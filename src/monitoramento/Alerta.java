package monitoramento;

import servidores.Servidor;

import java.time.LocalDateTime;

public class Alerta implements RegistroHistorico {
    private final int id;
    private final Servidor servidor;
    private final TipoAlerta tipo;
    private final NivelAlerta nivel;
    private final String mensagem;
    private final LocalDateTime dataHora;
    private boolean lido;

    Alerta(int id, Servidor servidor, TipoAlerta tipo, NivelAlerta nivel, String mensagem, LocalDateTime dataHora) {
        this.id = id;
        this.servidor = servidor;
        this.tipo = tipo;
        this.nivel = nivel;
        this.mensagem = mensagem;
        this.dataHora = dataHora;
        this.lido = false;
    }

    public void marcarComoLido() {
        this.lido = true;
    }

    @Override
    public String getDescricao() {
        return nivel + " | " + tipo + " | " + mensagem;
    }

    public int getId() { return id; }
    @Override
    public Servidor getServidor() { return servidor; }
    public TipoAlerta getTipo() { return tipo; }
    public NivelAlerta getNivel() { return nivel; }
    public String getMensagem() { return mensagem; }
    @Override
    public LocalDateTime getDataHora() { return dataHora; }
    public boolean foiLido() { return lido; }
}
