package monitoramento;

import servidores.Servidor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GerenciadorAlertas {
    private final List<Alerta> alertas;
    private int proximoId;

    public GerenciadorAlertas() {
        this.alertas = new ArrayList<>();
        this.proximoId = 1;
    }

    public Alerta registrar(Servidor servidor, TipoAlerta tipo, NivelAlerta nivel, String mensagem) {
        Alerta alerta = new Alerta(proximoId, servidor, tipo, nivel, mensagem, LocalDateTime.now());
        proximoId++;
        alertas.add(alerta);
        return alerta;
    }

    public boolean temAlertaNaoLido(Servidor servidor, TipoAlerta tipo) {
        for (Alerta alerta : alertas) {
            if (!alerta.foiLido() && alerta.getTipo() == tipo && alerta.getServidor().equals(servidor)) {
                return true;
            }
        }
        return false;
    }

    public List<Alerta> listarNaoLidos() {
        List<Alerta> resultado = new ArrayList<>();
        for (Alerta alerta : alertas) {
            if (!alerta.foiLido()) {
                resultado.add(alerta);
            }
        }
        return resultado;
    }

    public int contarCriticosNaoLidos() {
        int total = 0;
        for (Alerta alerta : alertas) {
            if (!alerta.foiLido() && alerta.getNivel() == NivelAlerta.CRITICO) {
                total++;
            }
        }
        return total;
    }

    public List<Alerta> listarPor(Servidor servidor) {
        List<Alerta> resultado = new ArrayList<>();
        for (Alerta alerta : alertas) {
            if (alerta.getServidor().equals(servidor)) {
                resultado.add(alerta);
            }
        }
        return resultado;
    }

    public List<Alerta> listarCriticosPor(Servidor servidor) {
        List<Alerta> resultado = new ArrayList<>();
        for (Alerta alerta : alertas) {
            if (alerta.getNivel() == NivelAlerta.CRITICO && alerta.getServidor().equals(servidor)) {
                resultado.add(alerta);
            }
        }
        return resultado;
    }

    public void marcarTodosComoLidos() {
        for (Alerta alerta : alertas) {
            alerta.marcarComoLido();
        }
    }

    public List<Alerta> getAlertas() {
        return alertas;
    }
}
