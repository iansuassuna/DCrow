package pagamentos;

// Cada forma de pagamento sabe processar a cobrança do seu jeito (polimorfismo).
// Para adicionar uma nova (ex.: boleto), basta criar outra subclasse.
public abstract class MetodoPagamento {

    // Executa o pagamento. Lança PagamentoException se não for possível pagar.
    public abstract void processar(Pagamento pagamento) throws PagamentoException;

    public abstract String getDescricao();

    // Quanto o cliente realmente paga. Por padrão, o valor da cobrança;
    // subclasses com juros ou taxas sobrescrevem.
    public double calcularValorFinal(double valor) {
        return valor;
    }
}
