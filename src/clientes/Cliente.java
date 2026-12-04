package clientes;

public interface Cliente{
        String getId();
        String getNome();
        String getEmail();
        String getDocumentoFiscal(); // retorna CPF ou CNPJ
        String getTipoDocumento();   // "CPF" ou "CNPJ"
    }


