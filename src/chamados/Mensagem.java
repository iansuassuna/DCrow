package chamados;

import usuarios.Cliente;
import usuarios.Usuario;

import java.time.LocalDateTime;

public class Mensagem {
    private final Usuario autor;
    private final String texto;
    private final LocalDateTime dataHora;

    Mensagem(Usuario autor, String texto, LocalDateTime dataHora) {
        this.autor = autor;
        this.texto = texto;
        this.dataHora = dataHora;
    }

    public boolean foiEnviadaPeloCliente() {
        return autor instanceof Cliente;
    }

    public Usuario getAutor() { return autor; }
    public String getTexto() { return texto; }
    public LocalDateTime getDataHora() { return dataHora; }
}
