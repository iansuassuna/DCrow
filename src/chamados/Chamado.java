package chamados;

import servidores.Servidor;
import usuarios.Cliente;
import usuarios.Usuario;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Chamado {
    private final int id;
    private final Cliente cliente;
    private final Servidor servidor;
    private final TipoChamado tipo;
    private final String assunto;
    private final LocalDateTime dataAbertura;
    private final List<Mensagem> mensagens;
    private StatusChamado status;
    private boolean autorizaManutencao;
    private LocalDateTime dataResolucao;

    // Só o GerenciadorChamados (mesmo pacote) cria e altera chamados
    Chamado(int id, Cliente cliente, Servidor servidor, TipoChamado tipo, String assunto,
            boolean autorizaManutencao, LocalDateTime dataAbertura) {
        this.id = id;
        this.cliente = cliente;
        this.servidor = servidor;
        this.tipo = tipo;
        this.assunto = assunto;
        this.autorizaManutencao = autorizaManutencao;
        this.dataAbertura = dataAbertura;
        this.mensagens = new ArrayList<>();
        this.status = StatusChamado.ABERTO;
    }

    void adicionarMensagem(Usuario autor, String texto, LocalDateTime dataHora) {
        if (!estaAberto()) {
            throw new IllegalStateException("O chamado " + id + " já foi resolvido.");
        }
        mensagens.add(new Mensagem(autor, texto, dataHora));
    }

    // Usados só ao carregar do arquivo: as mensagens e o status voltam como foram salvos.
    void restaurarMensagem(Usuario autor, String texto, LocalDateTime dataHora) {
        mensagens.add(new Mensagem(autor, texto, dataHora));
    }

    void restaurarStatus(StatusChamado status, LocalDateTime dataResolucao) {
        this.status = status;
        this.dataResolucao = dataResolucao;
    }

    void iniciarAtendimento() {
        if (status == StatusChamado.ABERTO) {
            status = StatusChamado.EM_ANDAMENTO;
        }
    }

    void resolver(LocalDateTime data) {
        if (!estaAberto()) {
            throw new IllegalStateException("O chamado " + id + " já foi resolvido.");
        }
        status = StatusChamado.RESOLVIDO;
        dataResolucao = data;
    }

    void definirAutorizacao(boolean autoriza) {
        this.autorizaManutencao = autoriza;
    }

    public boolean estaAberto() {
        return status != StatusChamado.RESOLVIDO;
    }

    // Aberto e a última mensagem é do cliente: o gestor precisa responder
    public boolean estaAguardandoGestor() {
        return estaAberto() && !mensagens.isEmpty() && getUltimaMensagem().foiEnviadaPeloCliente();
    }

    // Aberto e a última mensagem é do gestor: o cliente tem resposta para ler
    public boolean estaAguardandoCliente() {
        return estaAberto() && !mensagens.isEmpty() && !getUltimaMensagem().foiEnviadaPeloCliente();
    }

    public Mensagem getUltimaMensagem() {
        return mensagens.get(mensagens.size() - 1);
    }

    public int getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public Servidor getServidor() { return servidor; }
    public TipoChamado getTipo() { return tipo; }
    public String getAssunto() { return assunto; }
    public LocalDateTime getDataAbertura() { return dataAbertura; }
    public LocalDateTime getDataResolucao() { return dataResolucao; }
    public List<Mensagem> getMensagens() { return mensagens; }
    public StatusChamado getStatus() { return status; }
    public boolean autorizaManutencao() { return autorizaManutencao; }
}
