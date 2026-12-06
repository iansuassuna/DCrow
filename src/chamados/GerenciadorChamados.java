package chamados;

import arquivo.Campos;
import servidores.GerenciadorServidores;
import servidores.Servidor;
import usuarios.Cliente;
import usuarios.GerenciadorUsuarios;
import usuarios.Gestor;
import usuarios.Usuario;

import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GerenciadorChamados {
    private final List<Chamado> chamados;
    private int proximoId;

    public GerenciadorChamados() {
        this.chamados = new ArrayList<>();
        this.proximoId = 1;
    }

    // RF04: o chamado é sempre de uma máquina que o cliente fretou; a descrição vira a primeira mensagem.
    public Chamado abrir(Cliente cliente, Servidor servidor, TipoChamado tipo, String assunto, String descricao,
                         boolean autorizaManutencao) throws ChamadoException {
        if (!servidor.estaFretadoPor(cliente)) {
            throw new ChamadoException("O servidor #" + servidor.getId() + " não está fretado por você.");
        }
        validarTexto(assunto, "Informe o assunto do chamado.");
        validarTexto(descricao, "Descreva o problema.");
        Chamado chamado = new Chamado(proximoId, cliente, servidor, tipo, assunto.trim(), autorizaManutencao,
                LocalDateTime.now());
        proximoId++;
        chamado.adicionarMensagem(cliente, descricao.trim(), LocalDateTime.now());
        chamados.add(chamado);
        return chamado;
    }

    public void responder(Chamado chamado, Usuario autor, String texto) throws ChamadoException {
        if (!chamado.estaAberto()) {
            throw new ChamadoException("O chamado " + chamado.getId() + " já foi resolvido. Abra um novo chamado.");
        }
        if (!(autor instanceof Gestor) && !chamado.getCliente().equals(autor)) {
            throw new ChamadoException("Só o cliente do chamado ou um gestor podem responder.");
        }
        validarTexto(texto, "A mensagem está vazia.");
        chamado.adicionarMensagem(autor, texto.trim(), LocalDateTime.now());
        if (autor instanceof Gestor) {
            chamado.iniciarAtendimento();
        }
    }

    public void resolver(Chamado chamado, Gestor gestor, String mensagemFinal) throws ChamadoException {
        responder(chamado, gestor, mensagemFinal);
        chamado.resolver(LocalDateTime.now());
    }

    // O cliente pode dar ou retirar a autorização da RN02 enquanto o chamado está aberto.
    public void alterarAutorizacao(Chamado chamado, Cliente cliente, boolean autoriza) throws ChamadoException {
        if (!chamado.getCliente().equals(cliente)) {
            throw new ChamadoException("Só o cliente que abriu o chamado pode alterar a autorização.");
        }
        if (chamado.autorizaManutencao() == autoriza) {
            throw new ChamadoException("A autorização já está como pedido.");
        }
        String texto = "Autorização para formatar ou remover o servidor revogada.";
        if (autoriza) {
            texto = "Autorizo formatar ou remover o servidor, se necessário.";
        }
        responder(chamado, cliente, texto);
        chamado.definirAutorizacao(autoriza);
    }

    // RN02: o chamado precisa estar aberto e ser do cliente que freta o servidor agora.
    // Um chamado de um cliente anterior não autoriza mexer na máquina do cliente atual.
    public Chamado buscarChamadoAutorizando(Servidor servidor) {
        for (Chamado chamado : chamados) {
            if (chamado.estaAberto() && chamado.autorizaManutencao()
                    && chamado.getServidor().equals(servidor)
                    && chamado.getCliente().equals(servidor.getCliente())) {
                return chamado;
            }
        }
        return null;
    }

    public boolean temChamadoAutorizando(Servidor servidor) {
        return buscarChamadoAutorizando(servidor) != null;
    }

    public Chamado buscarPorId(int id) {
        for (Chamado chamado : chamados) {
            if (chamado.getId() == id) {
                return chamado;
            }
        }
        return null;
    }

    public List<Chamado> listarPor(Cliente cliente) {
        List<Chamado> resultado = new ArrayList<>();
        for (Chamado chamado : chamados) {
            if (chamado.getCliente().equals(cliente)) {
                resultado.add(chamado);
            }
        }
        return resultado;
    }

    public List<Chamado> listarAbertos() {
        List<Chamado> resultado = new ArrayList<>();
        for (Chamado chamado : chamados) {
            if (chamado.estaAberto()) {
                resultado.add(chamado);
            }
        }
        return resultado;
    }

    public int contarAguardandoGestor() {
        int total = 0;
        for (Chamado chamado : chamados) {
            if (chamado.estaAguardandoGestor()) {
                total++;
            }
        }
        return total;
    }

    public int contarAguardandoCliente(Cliente cliente) {
        int total = 0;
        for (Chamado chamado : chamados) {
            if (chamado.getCliente().equals(cliente) && chamado.estaAguardandoCliente()) {
                total++;
            }
        }
        return total;
    }

    public List<Chamado> getChamados() {
        return chamados;
    }

    private void validarTexto(String texto, String erro) throws ChamadoException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ChamadoException(erro);
        }
    }

    // Arquivo chamados.txt: id;idCliente;idServidor;tipo;status;autoriza;dataAbertura;dataResolucao;assunto
    public void salvarChamados(PrintWriter saida) {
        for (Chamado chamado : chamados) {
            saida.println(chamado.getId() + ";" + Campos.texto(chamado.getCliente().getId()) + ";"
                    + chamado.getServidor().getId() + ";" + chamado.getTipo() + ";" + chamado.getStatus() + ";"
                    + chamado.autorizaManutencao() + ";" + Campos.dataHora(chamado.getDataAbertura()) + ";"
                    + Campos.dataHora(chamado.getDataResolucao()) + ";" + Campos.texto(chamado.getAssunto()));
        }
    }

    // Arquivo mensagens.txt: idChamado;idAutor;dataHora;texto
    public void salvarMensagens(PrintWriter saida) {
        for (Chamado chamado : chamados) {
            for (Mensagem mensagem : chamado.getMensagens()) {
                saida.println(chamado.getId() + ";" + Campos.texto(mensagem.getAutor().getId()) + ";"
                        + Campos.dataHora(mensagem.getDataHora()) + ";" + Campos.texto(mensagem.getTexto()));
            }
        }
    }

    public void carregarChamado(Scanner campos, GerenciadorUsuarios gerenciadorUsuarios,
                                GerenciadorServidores gerenciadorServidores) {
        int id = campos.nextInt();
        String idCliente = Campos.lerTexto(campos);
        int idServidor = campos.nextInt();
        TipoChamado tipo = TipoChamado.valueOf(campos.next());
        StatusChamado status = StatusChamado.valueOf(campos.next());
        boolean autoriza = campos.nextBoolean();
        LocalDateTime dataAbertura = Campos.lerDataHora(campos);
        LocalDateTime dataResolucao = Campos.lerDataHora(campos);
        String assunto = Campos.lerTexto(campos);

        Usuario usuario = gerenciadorUsuarios.buscarUsuarioPorId(idCliente);
        if (!(usuario instanceof Cliente)) {
            throw new IllegalArgumentException("Cliente " + idCliente + " não encontrado.");
        }
        Servidor servidor = gerenciadorServidores.buscarPorIdIncluindoRemovidos(idServidor);
        if (servidor == null) {
            throw new IllegalArgumentException("Servidor " + idServidor + " não encontrado.");
        }
        if (buscarPorId(id) != null) {
            throw new IllegalArgumentException("Chamado " + id + " repetido.");
        }
        Chamado chamado = new Chamado(id, (Cliente) usuario, servidor, tipo, assunto, autoriza, dataAbertura);
        chamado.restaurarStatus(status, dataResolucao);
        chamados.add(chamado);
        proximoId = Math.max(proximoId, id + 1);
    }

    public void carregarMensagem(Scanner campos, GerenciadorUsuarios gerenciadorUsuarios) {
        int idChamado = campos.nextInt();
        String idAutor = Campos.lerTexto(campos);
        LocalDateTime dataHora = Campos.lerDataHora(campos);
        String texto = Campos.lerTexto(campos);

        Chamado chamado = buscarPorId(idChamado);
        if (chamado == null) {
            throw new IllegalArgumentException("Chamado " + idChamado + " não encontrado.");
        }
        Usuario autor = gerenciadorUsuarios.buscarUsuarioPorId(idAutor);
        if (autor == null) {
            throw new IllegalArgumentException("Usuário " + idAutor + " não encontrado.");
        }
        chamado.restaurarMensagem(autor, texto, dataHora);
    }
}
