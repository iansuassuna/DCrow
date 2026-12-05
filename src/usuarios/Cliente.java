package usuarios;

public abstract class Cliente extends Usuario {
    private double saldoConta;

    protected Cliente(String id, String nome, String email, String senha) {
        super(id, nome, email, senha);
        this.saldoConta = 0;
    }

    public double getSaldoConta() {
        return saldoConta;
    }

    // O saldo só muda por operações com regra, nunca por um setter direto
    public void creditar(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor a creditar deve ser positivo.");
        }
        saldoConta += valor;
    }

    public void debitar(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor a debitar deve ser positivo.");
        }
        if (valor > saldoConta) {
            throw new IllegalStateException("Saldo insuficiente.");
        }
        saldoConta -= valor;
    }

    public boolean temSaldo(double valor) {
        return saldoConta >= valor;
    }

    public abstract String getDocumentoFiscal(); // retorna CPF ou CNPJ
    public abstract String getTipoDocumento();   // "CPF" ou "CNPJ"
}
