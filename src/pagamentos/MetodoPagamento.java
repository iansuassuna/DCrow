package pagamentos;

// Cada forma de pagamento sabe processar a cobrança do seu jeito (polimorfismo).
// Para adicionar uma nova (ex.: boleto), basta criar outra classe que implemente esta interface.
public interface MetodoPagamento {

    // Executa o pagamento. Lança PagamentoException se não for possível pagar.
    void processar(Pagamento pagamento) throws PagamentoException;

    String getDescricao();

    // Quanto o cliente realmente paga. Por padrão, o valor da cobrança;
    // implementações com juros ou taxas sobrescrevem.
    default double calcularValorFinal(double valor) {
        return valor;
    }
}
