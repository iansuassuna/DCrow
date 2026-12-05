package usuarios;

public abstract class Cliente extends Usuario {

    protected Cliente(String id, String nome, String email, String senha) {
        super(id, nome, email, senha);
    }

    public abstract String getDocumentoFiscal(); // retorna CPF ou CNPJ
    public abstract String getTipoDocumento();   // "CPF" ou "CNPJ"
}
