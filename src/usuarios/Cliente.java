package usuarios;

import servidores.Servidor;

import java.util.ArrayList;
import java.util.List;

public abstract class Cliente extends Usuario {
    protected List<Servidor> servidoresFretados;

    protected Cliente(String id, String nome, String email, String senha) {
        super(id, nome, email, senha);
        this.servidoresFretados = new ArrayList<>();
    }

    public List<Servidor> getServidoresFretados() {
        return servidoresFretados;
    }

    public abstract String getDocumentoFiscal(); // retorna CPF ou CNPJ
    public abstract String getTipoDocumento();   // "CPF" ou "CNPJ"
}
