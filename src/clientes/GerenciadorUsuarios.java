package clientes;

import servidores.GerenciadorServidores;

import java.util.ArrayList;
import java.util.List;

public class GerenciadorUsuarios {

    private GerenciadorServidores servidoresFretados;

    private List<Usuario> usuarios;

    public GerenciadorUsuarios() {
        this.usuarios = new ArrayList<>();
    }

    public void adicionarUsuario(Usuario usuario) {
        this.usuarios.add(usuario);
    }

    public void removerUsuario(Usuario usuario) {
        this.usuarios.remove(usuario);
    }

    public List<Usuario> getUsuarios() {
        return this.usuarios;
    }

    public Usuario buscarUsuarioPorEmail(String email) {
        for (Usuario usuario : usuarios) {
            if (usuario.getEmail().equals(email)) {
                return usuario;
            }
        }
        return null; // Retorna null se o usuário não for encontrado
    }

    public boolean autenticarUsuario(String email, String senha) {
        Usuario usuario = buscarUsuarioPorEmail(email);
        return usuario != null && usuario.getSenha().equals(senha);
    }

}
