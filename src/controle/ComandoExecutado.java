package controle;

import monitoramento.RegistroHistorico;
import servidores.Servidor;
import usuarios.Gestor;

import java.time.LocalDateTime;

public class ComandoExecutado implements RegistroHistorico {
    private final int id;
    private final Servidor servidor;
    private final ComandoRemoto comando;
    private final Gestor operador;
    private final String detalhe;
    private final LocalDateTime dataHora;

    ComandoExecutado(int id, Servidor servidor, ComandoRemoto comando, Gestor operador, String detalhe, LocalDateTime dataHora) {
        this.id = id;
        this.servidor = servidor;
        this.comando = comando;
        this.operador = operador;
        this.detalhe = detalhe;
        this.dataHora = dataHora;
    }

    @Override
    public String getDescricao() {
        String descricao = "COMANDO | " + comando + " por " + operador.getNome();
        if (detalhe != null) {
            descricao += " | " + detalhe;
        }
        return descricao;
    }

    @Override
    public Servidor getServidor() { return servidor; }

    @Override
    public LocalDateTime getDataHora() { return dataHora; }

    public int getId() { return id; }
    public ComandoRemoto getComando() { return comando; }
    public Gestor getOperador() { return operador; }
    public String getDetalhe() { return detalhe; }
}
