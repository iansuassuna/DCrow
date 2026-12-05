import autenticacao.AutenticacaoException;
import autenticacao.Autenticador;
import fretes.ContratoFrete;
import fretes.FreteException;
import fretes.GerenciadorFretes;
import usuarios.Cliente;
import usuarios.Gestor;
import usuarios.GerenciadorUsuarios;
import usuarios.PessoaFisica;
import usuarios.Usuario;
import servidores.*;

import java.util.List;
import java.util.Scanner;

public class Sistema {

    private static void imprimirServidores(String titulo, List<Servidor> servidores) {
        if (servidores.isEmpty()) {
            System.out.println("Nenhum servidor encontrado.");
            return;
        }
        System.out.println(titulo);
        for (Servidor servidor : servidores) {
            System.out.println("- " + servidor.getClass().getSimpleName()
                    + " | CPU: " + servidor.getModeloCpu()
                    + " | RAM: " + servidor.getMemoriaRAMGB() + "GB"
                    + " | SO: " + servidor.getSistemaOperacional()
                    + " | Status: " + servidor.getStatus()
                    + " | Diária: R$ " + servidor.getValorDiaria());
        }
    }


    private static String formatarValor(double valor) {
        return String.format("R$ %.2f", valor);
    }

    // Lê um inteiro, insistindo até o usuário digitar um número válido
    private static int lerInteiro(Scanner sc, String mensagem) {
        System.out.print(mensagem);
        while (!sc.hasNextInt()) {
            sc.next(); // descarta a entrada inválida
            System.out.print("Digite um número válido: ");
        }
        return sc.nextInt();
    }

    private static void fretarMaquina(Scanner sc, Cliente cliente,
                                      GerenciadorServidores gerenciadorServidores,
                                      GerenciadorFretes gerenciadorFretes) {
        List<Servidor> disponiveis = gerenciadorServidores.listarDisponiveis();
        if (disponiveis.isEmpty()) {
            System.out.println("Nenhum servidor disponível para frete no momento.");
            return;
        }

        System.out.println("Servidores disponíveis:");
        for (int i = 0; i < disponiveis.size(); i++) {
            Servidor servidor = disponiveis.get(i);
            System.out.println((i + 1) + "- " + servidor.getClass().getSimpleName()
                    + " | CPU: " + servidor.getModeloCpu()
                    + " | RAM: " + servidor.getMemoriaRAMGB() + "GB"
                    + " | Diária: " + formatarValor(servidor.getValorDiaria()));
        }

        int escolha = lerInteiro(sc, "Escolha o servidor (0 para cancelar): ");
        if (escolha == 0) {
            System.out.println("Frete cancelado.");
            return;
        }
        if (escolha < 1 || escolha > disponiveis.size()) {
            System.out.println("Servidor inválido.");
            return;
        }
        Servidor servidor = disponiveis.get(escolha - 1);
        int dias = lerInteiro(sc, "Quantos dias de frete? ");

        try {
            ContratoFrete orcamento = gerenciadorFretes.simular(cliente, servidor, dias);
            System.out.println("Orçamento:");
            System.out.println("  Valor bruto: " + formatarValor(orcamento.getValorBruto()));
            if (orcamento.getDesconto() > 0) {
                System.out.println("  Desconto (" + ContratoFrete.DIAS_PARA_DESCONTO + "+ dias): -"
                        + formatarValor(orcamento.getDesconto()));
            }
            System.out.println("  Total: " + formatarValor(orcamento.getValorTotal()));
            System.out.println("  Período: " + orcamento.getDataInicio() + " até " + orcamento.getDataFim());

            System.out.print("Confirmar frete? (s/n): ");
            String confirmacao = sc.next();
            if (!confirmacao.equalsIgnoreCase("s")) {
                System.out.println("Frete cancelado.");
                return;
            }

            ContratoFrete contrato = gerenciadorFretes.fretar(cliente, servidor, dias);
            System.out.println("Frete confirmado! Contrato nº " + contrato.getId()
                    + " | Total: " + formatarValor(contrato.getValorTotal()));
        } catch (FreteException fe) {
            System.out.println("Não foi possível fretar: " + fe.getMessage());
        }
    }

    private static void gerenciarContratos(Scanner sc, Cliente cliente, GerenciadorFretes gerenciadorFretes) {
        List<ContratoFrete> contratos = gerenciadorFretes.listarContratosPor(cliente);
        if (contratos.isEmpty()) {
            System.out.println("Você ainda não tem contratos.");
            return;
        }

        System.out.println("Meus contratos:");
        for (int i = 0; i < contratos.size(); i++) {
            ContratoFrete contrato = contratos.get(i);
            System.out.println((i + 1) + "- Contrato nº " + contrato.getId()
                    + " | " + contrato.getServidor().getClass().getSimpleName()
                    + " (" + contrato.getServidor().getModeloCpu() + ")"
                    + " | " + contrato.getDataInicio() + " até " + contrato.getDataFim()
                    + " (" + contrato.getDias() + " dias)"
                    + " | Total: " + formatarValor(contrato.getValorTotal())
                    + " | " + contrato.getStatus());
        }

        int escolha = lerInteiro(sc, "Escolha um contrato para encerrar (0 para voltar): ");
        if (escolha == 0) {
            return;
        }
        if (escolha < 1 || escolha > contratos.size()) {
            System.out.println("Contrato inválido.");
            return;
        }
        ContratoFrete contrato = contratos.get(escolha - 1);
        if (!contrato.estaAtivo()) {
            System.out.println("O contrato nº " + contrato.getId() + " já está " + contrato.getStatus() + ".");
            return;
        }

        System.out.print("Encerrar o contrato nº " + contrato.getId() + " e liberar o servidor? (s/n): ");
        if (!sc.next().equalsIgnoreCase("s")) {
            System.out.println("Operação cancelada.");
            return;
        }

        try {
            gerenciadorFretes.encerrar(contrato);
            System.out.println("Contrato nº " + contrato.getId() + " encerrado. O servidor foi liberado.");
        } catch (FreteException fe) {
            System.out.println("Não foi possível encerrar: " + fe.getMessage());
        }
    }

    public static void main(String[] args) {
        boolean run = true;

        GerenciadorServidores gerenciadorServidores = new GerenciadorServidores();
        GerenciadorUsuarios gerenciadorUsuarios = new GerenciadorUsuarios();
        GerenciadorFretes gerenciadorFretes = new GerenciadorFretes();
        Autenticador autenticador = new Autenticador(gerenciadorUsuarios);

        gerenciadorUsuarios.adicionarUsuario(new PessoaFisica("1", "João", "joao@exemplo.com", "123", "123.456.789-00"));
        gerenciadorUsuarios.adicionarUsuario(new Gestor("2", "Maria", "maria@dcrow.com", "admin", "Administrador"));
        gerenciadorServidores.criarServidorDedicado("Intel Xeon E5-2670", 50, 16, 20, 1000, 8, StatusServidor.LIVRE, "Linux", 1000, 16).setValorDiaria(150);
        gerenciadorServidores.criarServidorGPU("AMD Ryzen 9 5900X", 100, 32, 30, 2000, 16, StatusServidor.LIVRE, "Windows", 2000, 32, 2, "NVIDIA RTX 3090", 24, 10496, 350).setValorDiaria(500);
        gerenciadorServidores.criarServidorStorage("Intel Core i9-10900K", 200, 64, 40, 4000, 32, StatusServidor.LIVRE, "Linux", 4000, 64, 4, "SSD", "RAID 10", 100000, 2000).setValorDiaria(200);

        Scanner sc = new Scanner(System.in);
        System.out.println("Digite e-mail: ");
        String email = sc.next();
        System.out.println("Digite senha: ");
        String senha = sc.next();

        Usuario usuario;
        try {
            usuario = autenticador.login(email, senha);
            System.out.println("Bem-vindo(a), " + usuario.getNome() + "!");
        } catch (AutenticacaoException ae) {
            System.out.println(ae.getMessage() + " Saindo...");
            return;
        }

        if (usuario instanceof Gestor) {
            // TODO: Dashboard do Gestor (RF02/RF06)
            autenticador.logout();
            return;
        }

        Cliente cliente = (Cliente) usuario;

        while(run) {
            System.out.print("1- Listar Servidores Fretados\n2- Listar Servidores Disponíveis\n3- Fretar Máquina\n4- Meus Contratos\n5- Sair\nEscolha uma opção: ");
            int opcao = lerInteiro(sc, "");
            switch (opcao) {
                case 1:
                    imprimirServidores("Servidores fretados:", gerenciadorServidores.listarFretadosPor(cliente));
                    break;
                case 2:
                    imprimirServidores("Servidores disponíveis:", gerenciadorServidores.listarDisponiveis());
                    break;
                case 3:
                    fretarMaquina(sc, cliente, gerenciadorServidores, gerenciadorFretes);
                    break;
                case 4:
                    gerenciarContratos(sc, cliente, gerenciadorFretes);
                    break;
                case 5:
                    autenticador.logout();
                    run = false;
                    break;
                default:
                    System.out.println("Opção inválida!");
            }
        }
    }

}
