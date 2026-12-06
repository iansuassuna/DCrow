package ui;

import autenticacao.AutenticacaoException;
import autenticacao.Autenticador;
import chamados.GerenciadorChamados;
import controle.ControleRemoto;
import fretes.GerenciadorFretes;
import monitoramento.GerenciadorAlertas;
import monitoramento.MonitorServidores;
import pagamentos.GerenciadorPagamentos;
import relatorios.GeradorRelatorios;
import persistencia.ArquivoDados;
import persistencia.PersistenciaException;
import servidores.GerenciadorServidores;
import usuarios.Cliente;
import usuarios.GerenciadorUsuarios;
import usuarios.Gestor;
import usuarios.Usuario;
import usuarios.UsuarioException;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

// Tela inicial: Entrar / Criar conta. Abre o Painel do Gestor ou o Portal do Cliente
// e volta a aparecer quando a pessoa sai.
public class TelaLogin extends Tela {
    private final GerenciadorServidores gerenciadorServidores;
    private final GerenciadorUsuarios gerenciadorUsuarios;
    private final GerenciadorFretes gerenciadorFretes;
    private final GerenciadorPagamentos gerenciadorPagamentos;
    private final GerenciadorAlertas gerenciadorAlertas;
    private final MonitorServidores monitor;
    private final ControleRemoto controleRemoto;
    private final GerenciadorChamados gerenciadorChamados;
    private final GeradorRelatorios geradorRelatorios;
    private final ArquivoDados arquivoDados;
    private final Autenticador autenticador;

    private final JTextField campoEmail = new JTextField();
    private final JPasswordField campoSenha = new JPasswordField();

    public TelaLogin(GerenciadorServidores gerenciadorServidores, GerenciadorUsuarios gerenciadorUsuarios,
                     GerenciadorFretes gerenciadorFretes, GerenciadorPagamentos gerenciadorPagamentos,
                     GerenciadorAlertas gerenciadorAlertas, MonitorServidores monitor, ControleRemoto controleRemoto,
                     GeradorRelatorios geradorRelatorios, GerenciadorChamados gerenciadorChamados,
                     ArquivoDados arquivoDados, Autenticador autenticador) {
        super("DCrow", 400, 260);
        this.gerenciadorServidores = gerenciadorServidores;
        this.gerenciadorUsuarios = gerenciadorUsuarios;
        this.gerenciadorFretes = gerenciadorFretes;
        this.gerenciadorPagamentos = gerenciadorPagamentos;
        this.gerenciadorAlertas = gerenciadorAlertas;
        this.monitor = monitor;
        this.controleRemoto = controleRemoto;
        this.gerenciadorChamados = gerenciadorChamados;
        this.geradorRelatorios = geradorRelatorios;
        this.arquivoDados = arquivoDados;
        this.autenticador = autenticador;
        setDefaultCloseOperation(EXIT_ON_CLOSE); // fechar o login fecha o programa

        JPanel formulario = new JPanel(new GridLayout(3, 2, 8, 8));
        formulario.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        formulario.add(new JLabel("E-mail:"));
        formulario.add(campoEmail);
        formulario.add(new JLabel("Senha:"));
        formulario.add(campoSenha);
        JButton botaoEntrar = criarBotao("Entrar", this::entrar);
        formulario.add(criarBotao("Criar conta", this::criarConta));
        formulario.add(botaoEntrar);
        add(criarTopo("DCrow", new JLabel("Fretamento de servidores do data center")), BorderLayout.NORTH);
        add(formulario, BorderLayout.CENTER);
        getRootPane().setDefaultButton(botaoEntrar); // Enter = Entrar
    }

    private void entrar() {
        try {
            Usuario usuario = autenticador.login(campoEmail.getText().trim(), new String(campoSenha.getPassword()));
            campoSenha.setText("");

            Tela tela;
            if (usuario instanceof Gestor) {
                tela = new TelaGestor((Gestor) usuario, gerenciadorServidores, gerenciadorUsuarios, gerenciadorFretes,
                        gerenciadorPagamentos, gerenciadorAlertas, monitor, controleRemoto, geradorRelatorios,
                        gerenciadorChamados, arquivoDados, autenticador);
            } else {
                tela = new TelaCliente((Cliente) usuario, gerenciadorServidores, gerenciadorFretes,
                        gerenciadorPagamentos, gerenciadorChamados, monitor, arquivoDados, autenticador);
            }
            // Quando o painel fechar (logout), o login aparece de novo.
            tela.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    setVisible(true);
                }
            });
            setVisible(false);
            tela.setVisible(true);
        } catch (AutenticacaoException ae) {
            mostrarErro("Erro ao entrar: " + ae.getMessage());
        }
    }

    // RF03.1: mesmo cadastro da opção "Cadastrar-se como cliente" do console.
    private void criarConta() {
        int tipo = escolher("Tipo de conta:", new String[]{"Pessoa Física", "Pessoa Jurídica"});
        if (tipo < 0) {
            return;
        }
        boolean pessoaFisica = tipo == 0;

        String rotuloNome = "Razão Social:";
        String rotuloDocumento = "CNPJ:";
        if (pessoaFisica) {
            rotuloNome = "Nome:";
            rotuloDocumento = "CPF:";
        }

        // Cada leitura devolve null se a pessoa cancelar; aí o cadastro para.
        String nome = lerTexto(rotuloNome);
        if (nome == null) {
            return;
        }
        String documento = lerTexto(rotuloDocumento);
        if (documento == null) {
            return;
        }
        String email = lerTexto("E-mail:");
        if (email == null) {
            return;
        }
        String senha = lerSenha("Senha");
        if (senha == null) {
            return;
        }
        try {
            Cliente novoCliente;
            if (pessoaFisica) {
                novoCliente = gerenciadorUsuarios.cadastrarPessoaFisica(nome, email, senha, documento);
            } else {
                novoCliente = gerenciadorUsuarios.cadastrarPessoaJuridica(nome, email, senha, documento);
            }
            arquivoDados.salvar();
            mostrar("Cadastro realizado! ID: " + novoCliente.getId() + ". Agora você já pode entrar.");
            campoEmail.setText(email);
        } catch (UsuarioException ue) {
            mostrarErro("Erro no cadastro: " + ue.getMessage());
        } catch (PersistenciaException pe) {
            mostrarErro("Não foi possível salvar os dados: " + pe.getMessage());
        }
    }
}
