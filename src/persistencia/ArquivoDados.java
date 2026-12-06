package persistencia;

import arquivo.Campos;
import chamados.GerenciadorChamados;
import controle.ControleRemoto;
import fretes.GerenciadorFretes;
import monitoramento.GerenciadorAlertas;
import pagamentos.GerenciadorPagamentos;
import servidores.GerenciadorServidores;
import usuarios.GerenciadorUsuarios;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

// RF05: grava e lê todo o estado do data center em arquivos .txt, um por tipo de objeto.
// Cada gerenciador sabe gravar e ler os próprios objetos; esta classe só cuida dos arquivos e da ordem.
public class ArquivoDados {
    private static final String USUARIOS = "usuarios.txt";
    private static final String RACKS = "racks.txt";
    private static final String SERVIDORES = "servidores.txt";
    private static final String CONTRATOS = "contratos.txt";
    private static final String PAGAMENTOS = "pagamentos.txt";
    private static final String ALERTAS = "alertas.txt";
    private static final String COMANDOS = "comandos.txt";
    private static final String CHAMADOS = "chamados.txt";
    private static final String MENSAGENS = "mensagens.txt";

    // Quem é referenciado vem antes de quem referencia (ex.: o contrato precisa do cliente e do servidor).
    private static final String[] ORDEM = {
            USUARIOS, RACKS, SERVIDORES, CONTRATOS, PAGAMENTOS, ALERTAS, COMANDOS, CHAMADOS, MENSAGENS
    };

    private final File pasta;
    private final GerenciadorUsuarios gerenciadorUsuarios;
    private final GerenciadorServidores gerenciadorServidores;
    private final GerenciadorFretes gerenciadorFretes;
    private final GerenciadorPagamentos gerenciadorPagamentos;
    private final GerenciadorAlertas gerenciadorAlertas;
    private final ControleRemoto controleRemoto;
    private final GerenciadorChamados gerenciadorChamados;

    public ArquivoDados(String pasta, GerenciadorUsuarios gerenciadorUsuarios,
                        GerenciadorServidores gerenciadorServidores, GerenciadorFretes gerenciadorFretes,
                        GerenciadorPagamentos gerenciadorPagamentos, GerenciadorAlertas gerenciadorAlertas,
                        ControleRemoto controleRemoto, GerenciadorChamados gerenciadorChamados) {
        this.pasta = new File(pasta);
        this.gerenciadorUsuarios = gerenciadorUsuarios;
        this.gerenciadorServidores = gerenciadorServidores;
        this.gerenciadorFretes = gerenciadorFretes;
        this.gerenciadorPagamentos = gerenciadorPagamentos;
        this.gerenciadorAlertas = gerenciadorAlertas;
        this.controleRemoto = controleRemoto;
        this.gerenciadorChamados = gerenciadorChamados;
    }

    public boolean existemDados() {
        return new File(pasta, USUARIOS).exists();
    }

    public void carregar() throws PersistenciaException {
        for (String nome : ORDEM) {
            carregarArquivo(nome);
        }
    }

    public void salvar() throws PersistenciaException {
        if (!pasta.exists() && !pasta.mkdirs()) {
            throw new PersistenciaException("Não foi possível criar a pasta " + pasta.getPath() + ".");
        }
        for (String nome : ORDEM) {
            salvarArquivo(nome);
        }
    }

    private void carregarArquivo(String nome) throws PersistenciaException {
        List<String> linhas = lerLinhas(nome);
        for (int i = 0; i < linhas.size(); i++) {
            String linha = linhas.get(i);
            if (linha.trim().isEmpty()) {
                continue;
            }
            Scanner campos = Campos.abrir(linha);
            try {
                carregarLinha(nome, campos);
            } catch (NoSuchElementException nsee) {
                throw new PersistenciaException(nome + ", linha " + (i + 1)
                        + ": faltam campos ou há um campo em formato inválido.");
            } catch (RuntimeException re) {
                throw new PersistenciaException(nome + ", linha " + (i + 1) + ": " + re.getMessage());
            } finally {
                campos.close();
            }
        }
    }

    private void carregarLinha(String nome, Scanner campos) {
        switch (nome) {
            case USUARIOS:
                gerenciadorUsuarios.carregarLinha(campos);
                break;
            case RACKS:
                gerenciadorServidores.carregarRack(campos);
                break;
            case SERVIDORES:
                gerenciadorServidores.carregarServidor(campos, gerenciadorUsuarios);
                break;
            case CONTRATOS:
                gerenciadorFretes.carregarLinha(campos, gerenciadorUsuarios, gerenciadorServidores);
                break;
            case PAGAMENTOS:
                gerenciadorPagamentos.carregarLinha(campos);
                break;
            case ALERTAS:
                gerenciadorAlertas.carregarLinha(campos, gerenciadorServidores);
                break;
            case COMANDOS:
                controleRemoto.carregarLinha(campos, gerenciadorUsuarios);
                break;
            case CHAMADOS:
                gerenciadorChamados.carregarChamado(campos, gerenciadorUsuarios, gerenciadorServidores);
                break;
            case MENSAGENS:
                gerenciadorChamados.carregarMensagem(campos, gerenciadorUsuarios);
                break;
            default:
                throw new IllegalStateException("Arquivo desconhecido: " + nome);
        }
    }

    // Um arquivo que ainda não existe é tratado como vazio.
    private List<String> lerLinhas(String nome) throws PersistenciaException {
        List<String> linhas = new ArrayList<>();
        File arquivo = new File(pasta, nome);
        if (!arquivo.exists()) {
            return linhas;
        }
        try (Scanner leitor = new Scanner(arquivo, "UTF-8")) {
            while (leitor.hasNextLine()) {
                linhas.add(leitor.nextLine());
            }
        } catch (FileNotFoundException fnfe) {
            throw new PersistenciaException("Não foi possível abrir " + nome + ".");
        }
        return linhas;
    }

    private void salvarArquivo(String nome) throws PersistenciaException {
        try (PrintWriter saida = new PrintWriter(new File(pasta, nome), "UTF-8")) {
            salvarConteudo(nome, saida);
            if (saida.checkError()) {
                throw new PersistenciaException("Erro ao gravar " + nome + ".");
            }
        } catch (IOException ioe) {
            throw new PersistenciaException("Não foi possível gravar " + nome + ": " + ioe.getMessage());
        }
    }

    private void salvarConteudo(String nome, PrintWriter saida) {
        switch (nome) {
            case USUARIOS:
                gerenciadorUsuarios.salvar(saida);
                break;
            case RACKS:
                gerenciadorServidores.salvarRacks(saida);
                break;
            case SERVIDORES:
                gerenciadorServidores.salvarServidores(saida);
                break;
            case CONTRATOS:
                gerenciadorFretes.salvar(saida);
                break;
            case PAGAMENTOS:
                gerenciadorPagamentos.salvar(saida);
                break;
            case ALERTAS:
                gerenciadorAlertas.salvar(saida);
                break;
            case COMANDOS:
                controleRemoto.salvar(saida);
                break;
            case CHAMADOS:
                gerenciadorChamados.salvarChamados(saida);
                break;
            case MENSAGENS:
                gerenciadorChamados.salvarMensagens(saida);
                break;
            default:
                throw new IllegalStateException("Arquivo desconhecido: " + nome);
        }
    }
}
