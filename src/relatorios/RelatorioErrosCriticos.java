package relatorios;

import monitoramento.Alerta;
import servidores.Servidor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RelatorioErrosCriticos {
    private final LocalDateTime dataGeracao;
    private final List<Servidor> servidores;
    private final List<Alerta> alertas;

    RelatorioErrosCriticos(LocalDateTime dataGeracao, List<Servidor> servidores, List<Alerta> alertas) {
        this.dataGeracao = dataGeracao;
        this.servidores = new ArrayList<>(servidores);
        this.alertas = new ArrayList<>(alertas);
    }

    public List<Alerta> listarAlertasDe(Servidor servidor) {
        List<Alerta> resultado = new ArrayList<>();
        for (Alerta alerta : alertas) {
            if (alerta.getServidor().equals(servidor)) {
                resultado.add(alerta);
            }
        }
        return resultado;
    }

    public LocalDateTime getDataGeracao() { return dataGeracao; }
    public List<Servidor> getServidores() { return servidores; }
    public List<Alerta> getAlertas() { return alertas; }
}
