package usuarios;

import java.util.Objects;

public abstract class Usuario {
    protected String id;
    protected String nome;
    protected String email;
    protected String senha;

    protected Usuario(String id, String nome, String email, String senha){
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.senha = senha;
    }
    public String getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public void setSenha(String senha) { this.senha = senha; }
    public boolean verificarSenha(String senha) {
        return this.senha != null && this.senha.equals(senha);
    }

    // Dois usuários são o mesmo se tiverem o mesmo id,
    // mesmo que sejam objetos diferentes na memória (ex.: carregados de arquivo).
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Usuario)) {
            return false;
        }
        Usuario outro = (Usuario) o;
        return Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
