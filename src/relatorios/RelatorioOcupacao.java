package relatorios;

import fretes.ContratoFrete;
import servidores.Servidor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Fotografia do inventário no momento em que o relatório foi gerado.
public class RelatorioOcupacao {
    private final LocalDateTime dataGeracao;
    private final List<ContratoFrete> contratosAtivos;
    private final List<Servidor> reservados;
    private final List<Servidor> disponiveis;
    private final List<Servidor> indisponiveis;

    RelatorioOcupacao(LocalDateTime dataGeracao, List<ContratoFrete> contratosAtivos, List<Servidor> reservados,
                      List<Servidor> disponiveis, List<Servidor> indisponiveis) {
        this.dataGeracao = dataGeracao;
        this.contratosAtivos = new ArrayList<>(contratosAtivos);
        this.reservados = new ArrayList<>(reservados);
        this.disponiveis = new ArrayList<>(disponiveis);
        this.indisponiveis = new ArrayList<>(indisponiveis);
    }

    public int getTotalServidores() {
        return contratosAtivos.size() + reservados.size() + disponiveis.size() + indisponiveis.size();
    }

    public double getTaxaOcupacao() {
        int total = getTotalServidores();
        if (total == 0) {
            return 0;
        }
        return contratosAtivos.size() * 100.0 / total;
    }

    public LocalDateTime getDataGeracao() { return dataGeracao; }
    public List<ContratoFrete> getContratosAtivos() { return contratosAtivos; }
    public List<Servidor> getReservados() { return reservados; }
    public List<Servidor> getDisponiveis() { return disponiveis; }
    public List<Servidor> getIndisponiveis() { return indisponiveis; }
}
