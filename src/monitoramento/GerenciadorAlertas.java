package monitoramento;

import arquivo.Campos;
import servidores.GerenciadorServidores;
import servidores.Servidor;

import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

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

    // Arquivo alertas.txt: id;idServidor;tipo;nivel;dataHora;lido;mensagem
    public void salvar(PrintWriter saida) {
        for (Alerta alerta : alertas) {
            saida.println(alerta.getId() + ";" + alerta.getServidor().getId() + ";" + alerta.getTipo() + ";"
                    + alerta.getNivel() + ";" + Campos.dataHora(alerta.getDataHora()) + ";" + alerta.foiLido() + ";"
                    + Campos.texto(alerta.getMensagem()));
        }
    }

    public void carregarLinha(Scanner campos, GerenciadorServidores gerenciadorServidores) {
        int id = campos.nextInt();
        int idServidor = campos.nextInt();
        TipoAlerta tipo = TipoAlerta.valueOf(campos.next());
        NivelAlerta nivel = NivelAlerta.valueOf(campos.next());
        LocalDateTime dataHora = Campos.lerDataHora(campos);
        boolean lido = campos.nextBoolean();
        String mensagem = Campos.lerTexto(campos);

        Servidor servidor = gerenciadorServidores.buscarPorIdIncluindoRemovidos(idServidor);
        if (servidor == null) {
            throw new IllegalArgumentException("Servidor " + idServidor + " não encontrado.");
        }
        Alerta alerta = new Alerta(id, servidor, tipo, nivel, mensagem, dataHora);
        if (lido) {
            alerta.marcarComoLido();
        }
        alertas.add(alerta);
        proximoId = Math.max(proximoId, id + 1);
    }
}
