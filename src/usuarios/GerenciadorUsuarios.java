package usuarios;

import arquivo.Campos;
import java.io.PrintWriter;
import java.util.Scanner;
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

    // Confere todos os usuários (clientes e gestores): ids repetidos quebrariam o equals e o arquivo de dados.
    private String gerarId() {
        while (buscarUsuarioPorId(String.valueOf(proximoId)) != null) {
            proximoId++;
        }
        return String.valueOf(proximoId++);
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

    public Usuario buscarUsuarioPorId(String id) {
        for (Usuario usuario : usuarios) {
            if (usuario.getId().equals(id)) {
                return usuario;
            }
        }
        return null;
    }

    // Arquivo usuarios.txt: PF/PJ;id;nome;email;senha;documento;saldo  ou  GESTOR;id;nome;email;senha;cargo
    public void salvar(PrintWriter saida) {
        for (Usuario usuario : usuarios) {
            String comum = Campos.texto(usuario.getId()) + ";" + Campos.texto(usuario.getNome()) + ";"
                    + Campos.texto(usuario.getEmail()) + ";" + Campos.texto(usuario.senha);
            if (usuario instanceof Gestor) {
                saida.println("GESTOR;" + comum + ";" + Campos.texto(((Gestor) usuario).getCargo()));
            } else {
                Cliente cliente = (Cliente) usuario;
                String tipo = "PF";
                if (cliente instanceof PessoaJuridica) {
                    tipo = "PJ";
                }
                saida.println(tipo + ";" + comum + ";" + Campos.texto(cliente.getDocumentoFiscal()) + ";"
                        + cliente.getSaldoConta());
            }
        }
    }

    public void carregarLinha(Scanner campos) {
        String tipo = campos.next();
        String id = Campos.lerTexto(campos);
        String nome = Campos.lerTexto(campos);
        String email = Campos.lerTexto(campos);
        String senha = Campos.lerTexto(campos);
        if (buscarUsuarioPorId(id) != null) {
            throw new IllegalArgumentException("Usuário " + id + " repetido.");
        }
        if (tipo.equals("GESTOR")) {
            usuarios.add(new Gestor(id, nome, email, senha, Campos.lerTexto(campos)));
            return;
        }
        String documento = Campos.lerTexto(campos);
        double saldo = campos.nextDouble();
        Cliente cliente;
        if (tipo.equals("PF")) {
            cliente = new PessoaFisica(id, nome, email, senha, documento);
        } else if (tipo.equals("PJ")) {
            cliente = new PessoaJuridica(id, nome, email, senha, documento);
        } else {
            throw new IllegalArgumentException("Tipo de usuário desconhecido: " + tipo + ".");
        }
        if (saldo > 0) {
            cliente.creditar(saldo);
        }
        usuarios.add(cliente);
    }
}
