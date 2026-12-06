package usuarios;

import java.util.ArrayList;
import java.util.List;

public class GerenciadorUsuarios {

    private List<Usuario> usuarios;
    private int proximoId;

    public GerenciadorUsuarios() {
        this.usuarios = new ArrayList<>();
        this.proximoId = 1;
    }

    public void adicionarUsuario(Usuario usuario) {
        this.usuarios.add(usuario);
        try {
            int idNum = Integer.parseInt(usuario.getId());
            if (idNum >= proximoId) {
                proximoId = idNum + 1;
            }
        } catch (NumberFormatException ignored) {
        }
    }

    public Cliente cadastrarPessoaFisica(String nome, String email, String senha, String cpf) {
        validarNovoCliente(nome, email, senha, cpf);
        String novoId = String.valueOf(proximoId++);
        PessoaFisica pf = new PessoaFisica(novoId, nome.trim(), email.trim(), senha, cpf.trim());
        this.usuarios.add(pf);
        return pf;
    }

    public Cliente cadastrarPessoaJuridica(String nome, String email, String senha, String cnpj) {
        validarNovoCliente(nome, email, senha, cnpj);
        String novoId = String.valueOf(proximoId++);
        PessoaJuridica pj = new PessoaJuridica(novoId, nome.trim(), email.trim(), senha, cnpj.trim());
        this.usuarios.add(pj);
        return pj;
    }

    private void validarNovoCliente(String nome, String email, String senha, String documento) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome não pode ficar em branco.");
        }
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            throw new IllegalArgumentException("Informe um e-mail válido.");
        }
        if (senha == null || senha.trim().isEmpty()) {
            throw new IllegalArgumentException("A senha não pode ficar em branco.");
        }
        if (documento == null || documento.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o CPF ou CNPJ.");
        }
        if (buscarUsuarioPorEmail(email.trim()) != null) {
            throw new IllegalArgumentException("Já existe um usuário cadastrado com este e-mail.");
        }
        for (Cliente c : listarClientes()) {
            if (c.getDocumentoFiscal().equals(documento.trim())) {
                throw new IllegalArgumentException("Já existe um cliente cadastrado com este " + c.getTipoDocumento() + ".");
            }
        }
    }

    public void removerUsuario(Usuario usuario) {
        this.usuarios.remove(usuario);
    }

    public List<Usuario> getUsuarios() {
        return this.usuarios;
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
        for (Usuario usuario : usuarios) {
            if (usuario.getEmail().equalsIgnoreCase(email)) {
                return usuario;
            }
        }
        return null;
    }

    public Cliente buscarClientePorId(String id) {
        for (Cliente cliente : listarClientes()) {
            if (cliente.getId().equals(id)) {
                return cliente;
            }
        }
        return null;
    }
}
