package pagamentos;

import usuarios.Cliente;

public class SaldoConta implements MetodoPagamento {

    @Override
    public void processar(Pagamento pagamento) throws PagamentoException {
        Cliente cliente = pagamento.getCliente();
        double valor = calcularValorFinal(pagamento.getValor());
        if (!cliente.temSaldo(valor)) {
            throw new PagamentoException("Saldo insuficiente. Saldo atual: R$ "
                    + String.format("%.2f", cliente.getSaldoConta()) + ".");
        }
        cliente.debitar(valor);
    }

    @Override
    public String getDescricao() {
        return "Saldo em conta";
    }
}
