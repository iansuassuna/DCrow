import autenticacao.AutenticacaoException;
import autenticacao.Autenticador;
import chamados.GerenciadorChamados;
import controle.ControleRemoto;
import fretes.GerenciadorFretes;
import monitoramento.GerenciadorAlertas;
import monitoramento.MonitorServidores;
import pagamentos.GerenciadorPagamentos;
import persistencia.ArquivoDados;
import persistencia.PersistenciaException;
import relatorios.GeradorRelatorios;
import servidores.EstadoOperacional;
import servidores.GerenciadorServidores;
import servidores.InventarioException;
import servidores.Rack;
import servidores.Servidor;
import ui.PainelGestor;
import ui.PortalCliente;
import usuarios.*;

import java.util.Scanner;

public class Sistema {
    private static final String PASTA_DADOS = "dados";

    public static void main(String[] args) {
        GerenciadorServidores gerenciadorServidores = new GerenciadorServidores();
        GerenciadorUsuarios gerenciadorUsuarios = new GerenciadorUsuarios();
        GerenciadorFretes gerenciadorFretes = new GerenciadorFretes();
        GerenciadorPagamentos gerenciadorPagamentos = new GerenciadorPagamentos(gerenciadorFretes);
        GerenciadorAlertas gerenciadorAlertas = new GerenciadorAlertas();
        MonitorServidores monitor = new MonitorServidores(gerenciadorServidores, gerenciadorAlertas);
        GerenciadorChamados gerenciadorChamados = new GerenciadorChamados();
        ControleRemoto controleRemoto = new ControleRemoto(gerenciadorServidores, gerenciadorFretes, gerenciadorChamados,
                gerenciadorPagamentos);
        Autenticador autenticador = new Autenticador(gerenciadorUsuarios);
        GeradorRelatorios geradorRelatorios = new GeradorRelatorios(gerenciadorServidores, gerenciadorFretes,
                gerenciadorPagamentos, gerenciadorAlertas);

        ArquivoDados arquivoDados = new ArquivoDados(PASTA_DADOS, gerenciadorUsuarios, gerenciadorServidores,
                gerenciadorFretes, gerenciadorPagamentos, gerenciadorAlertas, controleRemoto, gerenciadorChamados);
        // RF05: carrega o que foi salvo; na primeira execução, cria os dados de exemplo.
        // Se a carga falhar, o programa para, para não sobrescrever os arquivos com dados vazios.
        if (arquivoDados.existemDados()) {
            try {
                arquivoDados.carregar();
                System.out.println("Dados carregados da pasta " + PASTA_DADOS + ".");
            } catch (PersistenciaException pe) {
                System.out.println("Erro ao carregar os dados (" + pe.getMessage() + ").");
                System.out.println("Corrija ou remova a pasta " + PASTA_DADOS + " e abra o programa de novo.");
                return;
            }
        } else {
            criarDadosDeExemplo(gerenciadorUsuarios, gerenciadorServidores);
        }

        Scanner sc = new Scanner(System.in);
        boolean sistemaAtivo = true;

        while (sistemaAtivo) {
            gerenciadorFretes.encerrarVencidos();
            gerenciadorPagamentos.expirarVencidos();
            salvarDados(arquivoDados);

            System.out.println("\n=== DCROW ===");
            System.out.println("1- Entrar");
            System.out.println("2- Cadastrar-se como cliente");
            System.out.println("0- Sair");
            int opcao = ui.Console.lerInteiro(sc, "Escolha uma opção: ");

            if (opcao == 0) {
                System.out.println("Encerrando o sistema...");
                sistemaAtivo = false;
            } else if (opcao == 1) {
                String email = ui.Console.lerTexto(sc, "Digite e-mail: ");
                String senha = ui.Console.lerTexto(sc, "Digite senha: ");

                try {
                    Usuario usuario = autenticador.login(email, senha);
                    System.out.println("Bem-vindo(a), " + usuario.getNome() + "!");

                    if (usuario instanceof Gestor) {
                        PainelGestor painel = new PainelGestor(sc, (Gestor) usuario, gerenciadorServidores, gerenciadorUsuarios,
                                gerenciadorFretes, gerenciadorPagamentos, gerenciadorAlertas, monitor, controleRemoto, geradorRelatorios,
                                gerenciadorChamados, arquivoDados, autenticador);
                        painel.executar();
                    } else {
                        PortalCliente portal = new PortalCliente(sc, (Cliente) usuario, gerenciadorServidores,
                                gerenciadorFretes, gerenciadorPagamentos, gerenciadorChamados, monitor, arquivoDados, autenticador);
                        portal.executar();
                    }
                } catch (AutenticacaoException ae) {
                    System.out.println("Erro ao entrar: " + ae.getMessage());
                }
            } else if (opcao == 2) {
                int tipo = ui.Console.lerInteiro(sc, "Tipo de conta (1- Pessoa Física  2- Pessoa Jurídica): ");
                if (tipo != 1 && tipo != 2) {
                    System.out.println("Tipo inválido.");
                    continue;
                }
                String nome;
                if (tipo == 1){
                    nome = ui.Console.lerTexto(sc, "Nome: ");
                }
                else{
                    nome = ui.Console.lerTexto(sc, "Razão Social: ");
                }
                String email = ui.Console.lerTexto(sc, "E-mail: ");
                String senha = ui.Console.lerTexto(sc, "Senha: ");
                try {
                    Cliente novoCliente;
                    if (tipo == 1) {
                        String cpf = ui.Console.lerTexto(sc, "CPF: ");
                        novoCliente = gerenciadorUsuarios.cadastrarPessoaFisica(nome, email, senha, cpf);
                    } else {
                        String cnpj = ui.Console.lerTexto(sc, "CNPJ: ");
                        novoCliente = gerenciadorUsuarios.cadastrarPessoaJuridica(nome, email, senha, cnpj);
                    }
                    System.out.println("Cadastro realizado com sucesso! ID: " + novoCliente.getId()
                            + ". Agora você já pode entrar no sistema.");
                } catch (UsuarioException ue) {
                    System.out.println("Erro no cadastro: " + ue.getMessage());
                }
            } else {
                System.out.println("Opção inválida!");
            }
        }
        salvarDados(arquivoDados);
    }

    private static void salvarDados(ArquivoDados arquivoDados) {
        try {
            arquivoDados.salvar();
        } catch (PersistenciaException pe) {
            System.out.println("[!] Não foi possível salvar os dados: " + pe.getMessage());
        }
    }

    private static void criarDadosDeExemplo(GerenciadorUsuarios gerenciadorUsuarios,
                                            GerenciadorServidores gerenciadorServidores) {
        PessoaFisica joao = new PessoaFisica("1", "João", "joao@exemplo.com", "123", "123.456.789-00");
        joao.creditar(2000);
        gerenciadorUsuarios.adicionarUsuario(joao);
        gerenciadorUsuarios.adicionarUsuario(new Gestor("2", "Maria", "maria@dcrow.com", "admin", "Administrador"));
        Servidor dedicado = gerenciadorServidores.criarServidorDedicado("Intel Xeon E5-2670", 50, 20, 1000, 8, EstadoOperacional.LIGADO, "Linux", 16);
        Servidor gpu = gerenciadorServidores.criarServidorGPU("AMD Ryzen 9 5900X", 100, 30, 2000, 16, EstadoOperacional.LIGADO, "Windows", 32, 2, "NVIDIA RTX 3090", 24, 10496, 350);
        Servidor storage = gerenciadorServidores.criarServidorStorage("Intel Core i9-10900K", 200, 40, 4000, 32, EstadoOperacional.LIGADO, "Linux", 64, 4, "SSD", "RAID 10", 100000, 2000);
        dedicado.setValorDiaria(150);
        gpu.setValorDiaria(500);
        storage.setValorDiaria(200);
        try {
            Rack rackA1 = gerenciadorServidores.criarRack("A1", "Sala 1", 4);
            Rack rackB1 = gerenciadorServidores.criarRack("B1", "Sala 2", 2);
            gerenciadorServidores.moverParaRack(dedicado, rackA1);
            gerenciadorServidores.moverParaRack(gpu, rackA1);
            gerenciadorServidores.moverParaRack(storage, rackB1);
        } catch (InventarioException ie) {
            System.out.println("Erro nos dados de exemplo: " + ie.getMessage());
        }
    }
}
