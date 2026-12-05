package pagamentos;

public class Pix implements MetodoPagamento {

    @Override
    public void processar(Pagamento pagamento) {
        // Simulação: PIX é aprovado na hora
    }

    @Override
    public String getDescricao() {
        return "PIX";
    }
}
