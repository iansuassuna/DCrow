package pagamentos;

public class CartaoCredito implements MetodoPagamento {
    public static final int MAX_PARCELAS = 12;
    public static final int PARCELAS_SEM_JUROS = 3;
    public static final double JUROS_POR_PARCELA = 0.02; // 2% por parcela acima de 3x

    private final int parcelas;

    public CartaoCredito(int parcelas) {
        if (parcelas < 1 || parcelas > MAX_PARCELAS) {
            throw new IllegalArgumentException("Parcelas devem estar entre 1 e " + MAX_PARCELAS + ".");
        }
        this.parcelas = parcelas;
    }

    @Override
    public void processar(Pagamento pagamento) {
        // Simulação: cartão sempre aprovado
    }

    @Override
    public double calcularValorFinal(double valor) {
        if (parcelas <= PARCELAS_SEM_JUROS) {
            return valor;
        }
        return valor * (1 + JUROS_POR_PARCELA * (parcelas - PARCELAS_SEM_JUROS));
    }

    public double calcularValorParcela(double valor) {
        return calcularValorFinal(valor) / parcelas;
    }

    public int getParcelas() {
        return parcelas;
    }

    @Override
    public String getDescricao() {
        if (parcelas == 1) {
            return "Cartão de crédito (à vista)";
        }
        return "Cartão de crédito (" + parcelas + "x)";
    }
}
