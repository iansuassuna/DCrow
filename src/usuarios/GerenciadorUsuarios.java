package usuarios;

import java.util.ArrayList;
import java.util.List;

public class GerenciadorUsuarios {

    private List<Usuario> usuarios;
    private int proximoId = 1;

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


    public PessoaFisica cadastrarPessoaFisica(String nome, String email, String senha, String cpf)
            throws UsuarioException {
        validarDadosBasicos(nome, email, senha);
        String digitos = somenteDigitos(cpf);
        if (digitos.length() != 11) {
            throw new UsuarioException("CPF inválido: informe os 11 dígitos.");
        }
        validarDocumentoNovo(digitos, "CPF");
        PessoaFisica pf = new PessoaFisica(gerarId(), nome.trim(), email.trim().toLowerCase(), senha, digitos);

        usuarios.add(pf);

        return pf;
    }

    public PessoaJuridica cadastrarPessoaJuridica(String nome, String email, String senha, String cnpj)
            throws UsuarioException {
        validarDadosBasicos(nome, email, senha);
        String digitos = somenteDigitos(cnpj);
        if (digitos.length() != 14) {
            throw new UsuarioException("CNPJ inválido: informe os 14 dígitos.");
        }
        validarDocumentoNovo(digitos, "CNPJ");
        PessoaJuridica pj = new PessoaJuridica(gerarId(), nome.trim(), email.trim().toLowerCase(), senha, digitos);

        usuarios.add(pj);

        return pj;
    }

    public List<Cliente> listarClientes() {
        List<Cliente> clientes = new ArrayList<>();
        for (Usuario usuario : usuarios) {
            if (usuario instanceof Cliente) {
                clientes.add((Cliente) usuario);
            }
        }
        return clientes;
    }

    public Usuario buscarUsuarioPorEmail(String email) {
        if (email == null) {
            return null;
        }
        for (Usuario usuario : usuarios) {
            if (usuario.getEmail().equalsIgnoreCase(email.trim())) {
                return usuario;
            }
        }
        return null; // Retorna null se o usuário não for encontrado
    }

    public Cliente buscarPorId(String id) {
        if (id == null) {
            return null;
        }
        for (Cliente cliente : listarClientes()) {
            if (cliente.getId().equals(id.trim())) {
                return cliente;
            }
        }
        return null;
    }




    public boolean emailJaCadastrado(String email) {
        return buscarUsuarioPorEmail(email) != null;
    }

    // Métodos para facilitar os cadastros

    // Pula os ids já usados por qualquer usuário (clientes e gestores).
    private String gerarId() {
        while (existeId(String.valueOf(proximoId))) {
            proximoId++;
        }
        return String.valueOf(proximoId++);
    }

    private boolean existeId(String id) {
        for (Usuario usuario : usuarios) {
            if (usuario.getId().equals(id)) {
                return true;
            }
        }
        return false;
    }


    private void validarDadosBasicos(String nome, String email, String senha) throws UsuarioException {
        if (nome == null || nome.isEmpty()) {
            throw new UsuarioException("O nome é obrigatório.");
        }
        if (email == null) {
            throw new UsuarioException("E-mail inválido.");
        }
        if (emailJaCadastrado(email)) {
            throw new UsuarioException("Já existe um usuário com o e-mail " + email.trim() + ".");
        }
        // O login lê e-mail e senha com sc.next(), então espaços impediriam o acesso.
        if (senha == null || senha.isEmpty()) {
            throw new UsuarioException("Preencha sua senha!");
        }
    }


    private void validarDocumentoNovo(String digitos, String tipo) throws UsuarioException {
        for (Cliente cliente : listarClientes()) {
            if (somenteDigitos(cliente.getDocumentoFiscal()).equals(digitos)) {
                throw new UsuarioException("Já existe um cliente com este " + tipo + ".");
            }
        }
    }


    private String somenteDigitos(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replaceAll("\\D", "");
    }


}
