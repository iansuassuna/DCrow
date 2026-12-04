package clientes;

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

    public boolean autenticar(String senhaInformada){
        return this.senha != null && this.senha.equals(senhaInformada);
    }
}
