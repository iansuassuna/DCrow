package clientes;

import clientes.Cliente;

public class PessoaJuridica extends Usuario implements Cliente {
    protected String cnpj;

    public PessoaJuridica(String id, String nome, String email, String senha, String cnpj){
        super(id, nome, email, senha);
        this.cnpj = cnpj;
    }

    @Override
    public String getDocumentoFiscal() {
        return this.cnpj;
    }

    @Override
    public String getTipoDocumento() {
        return "CNPJ";
    }
}
