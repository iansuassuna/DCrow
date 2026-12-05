package autenticacao;

import usuarios.GerenciadorUsuarios;
import usuarios.Usuario;

public class Autenticador {
    private final GerenciadorUsuarios gerenciadorUsuarios;
    private Usuario usuarioLogado;

    public Autenticador(GerenciadorUsuarios gerenciadorUsuarios) {
        this.gerenciadorUsuarios = gerenciadorUsuarios;
    }

    public Usuario login(String email, String senha) throws AutenticacaoException {
        Usuario usuario = gerenciadorUsuarios.buscarUsuarioPorEmail(email);
        if (usuario == null || !usuario.verificarSenha(senha)) {
            throw new AutenticacaoException("E-mail ou senha inválidos.");
        }
        this.usuarioLogado = usuario;
        return usuario;
    }

    public void logout() {
        this.usuarioLogado = null;
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public boolean estaLogado() {
        return usuarioLogado != null;
    }
}
