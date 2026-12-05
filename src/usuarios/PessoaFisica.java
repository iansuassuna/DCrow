package usuarios;

public class PessoaFisica extends Cliente {
    private String cpf;

    public PessoaFisica(String id, String nome, String email, String senha, String cpf){
        super(id, nome, email, senha);
        this.cpf = cpf;
    }

    @Override
    public String getDocumentoFiscal() {
        return this.cpf;
    }

    @Override
    public String getTipoDocumento() {
        return "CPF";
    }
}
