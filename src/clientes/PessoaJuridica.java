package clientes;

public class PessoaJuridica extends Usuario implements Cliente {
    protected String cnpj;

    public PessoaJuridica(String id, String nome, String email, String senha, String cnpj){
        super(id, nome, email, senha);
        this.cnpj = cnpj;
    }
}
