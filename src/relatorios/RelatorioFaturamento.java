package relatorios;

import pagamentos.Pagamento;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RelatorioFaturamento {
    private final LocalDateTime dataGeracao;
    private final LocalDate inicio;
    private final LocalDate fim;
    private final List<Pagamento> pagamentos;

    RelatorioFaturamento(LocalDateTime dataGeracao, LocalDate inicio, LocalDate fim, List<Pagamento> pagamentos) {
        this.dataGeracao = dataGeracao;
        this.inicio = inicio;
        this.fim = fim;
        this.pagamentos = new ArrayList<>(pagamentos);
    }

    public double getTotalRecebido() {
        double total = 0;
        for (Pagamento pagamento : pagamentos) {
            total += pagamento.getValorLiquido();
        }
        return total;
    }

    // RN04: quanto deixou de ser cobrado pelos descontos de 30+ dias
    public double getTotalDescontos() {
        double total = 0;
        for (Pagamento pagamento : pagamentos) {
            total += pagamento.getContrato().getDesconto();
        }
        return total;
    }

    // Juros do parcelamento no cartão (valor pago acima do valor da cobrança)
    public double getTotalAcrescimos() {
        double total = 0;
        for (Pagamento pagamento : pagamentos) {
            total += pagamento.getValorPago() - pagamento.getValor();
        }
        return total;
    }

    public double getTicketMedio() {
        if (pagamentos.isEmpty()) {
            return 0;
        }
        return getTotalRecebido() / pagamentos.size();
    }

    public LocalDateTime getDataGeracao() { return dataGeracao; }
    public LocalDate getInicio() { return inicio; }
    public LocalDate getFim() { return fim; }
    public List<Pagamento> getPagamentos() { return pagamentos; }
}
