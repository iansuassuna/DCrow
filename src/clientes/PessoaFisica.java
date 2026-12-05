package clientes;
import clientes.Cliente;
import servidores.GerenciadorServidores;
import servidores.Servidor;

import java.util.List;

public class PessoaFisica extends Usuario implements Cliente{
    private String cpf;

    public PessoaFisica(String id, String nome, String email, String senha, String cpf){
        super(id, nome, email, senha);
        this.cpf = cpf;
    }

    public String getDocumentoFiscal() {
        return this.cpf;
    }

    public String getTipoDocumento() {
        return "CPF";
    }
}
