package relatorios;

import fretes.GerenciadorFretes;
import monitoramento.Alerta;
import monitoramento.ComparadorPorDataHora;
import monitoramento.GerenciadorAlertas;
import monitoramento.NivelAlerta;
import pagamentos.GerenciadorPagamentos;
import pagamentos.Pagamento;
import pagamentos.StatusPagamento;
import servidores.GerenciadorServidores;
import servidores.Servidor;
import servidores.StatusServidor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// RF06: só reúne os dados dos gerenciadores; quem imprime é a tela.
public class GeradorRelatorios {
    private final GerenciadorServidores gerenciadorServidores;
    private final GerenciadorFretes gerenciadorFretes;
    private final GerenciadorPagamentos gerenciadorPagamentos;
    private final GerenciadorAlertas gerenciadorAlertas;

    public GeradorRelatorios(GerenciadorServidores gerenciadorServidores, GerenciadorFretes gerenciadorFretes,
                             GerenciadorPagamentos gerenciadorPagamentos, GerenciadorAlertas gerenciadorAlertas) {
        this.gerenciadorServidores = gerenciadorServidores;
        this.gerenciadorFretes = gerenciadorFretes;
        this.gerenciadorPagamentos = gerenciadorPagamentos;
        this.gerenciadorAlertas = gerenciadorAlertas;
    }

    public RelatorioOcupacao gerarOcupacao() {
        List<Servidor> disponiveis = new ArrayList<>();
        List<Servidor> indisponiveis = new ArrayList<>();
        for (Servidor servidor : gerenciadorServidores.listarPorStatus(StatusServidor.LIVRE)) {
            if (servidor.estaDisponivel()) {
                disponiveis.add(servidor);
            } else {
                indisponiveis.add(servidor);
            }
        }
        return new RelatorioOcupacao(LocalDateTime.now(), gerenciadorFretes.listarContratosAtivos(),
                gerenciadorServidores.listarPorStatus(StatusServidor.RESERVADO), disponiveis, indisponiveis);
    }

    // Conta o dinheiro na data em que entrou (pagamento aprovado), não na data do contrato.
    public RelatorioFaturamento gerarFaturamento(LocalDate inicio, LocalDate fim) throws RelatorioException {
        if (inicio.isAfter(fim)) {
            throw new RelatorioException("A data inicial é depois da data final.");
        }
        List<Pagamento> noPeriodo = new ArrayList<>();
        for (Pagamento pagamento : gerenciadorPagamentos.getPagamentos()) {
            if (pagamento.getStatus() == StatusPagamento.APROVADO
                    && !pagamento.getDataPagamento().isBefore(inicio)
                    && !pagamento.getDataPagamento().isAfter(fim)) {
                noPeriodo.add(pagamento);
            }
        }
        return new RelatorioFaturamento(LocalDateTime.now(), inicio, fim, noPeriodo);
    }

    // Percorre os alertas, e não o inventário, para incluir servidores que já foram removidos.
    public RelatorioErrosCriticos gerarErrosCriticos() {
        List<Servidor> servidores = new ArrayList<>();
        List<Alerta> criticos = new ArrayList<>();
        for (Alerta alerta : gerenciadorAlertas.getAlertas()) {
            if (alerta.getNivel() == NivelAlerta.CRITICO) {
                criticos.add(alerta);
                if (!servidores.contains(alerta.getServidor())) {
                    servidores.add(alerta.getServidor());
                }
            }
        }
        Collections.sort(criticos, new ComparadorPorDataHora());
        return new RelatorioErrosCriticos(LocalDateTime.now(), servidores, criticos);
    }
}
