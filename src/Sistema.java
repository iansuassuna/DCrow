import autenticacao.AutenticacaoException;
import autenticacao.Autenticador;
import usuarios.Cliente;
import usuarios.Gestor;
import usuarios.GerenciadorUsuarios;
import usuarios.PessoaFisica;
import usuarios.Usuario;
import servidores.*;

import java.util.Scanner;

public class Sistema {


    public static void main(String[] args) {
        boolean run = true;

        GerenciadorServidores gerenciadorServidores = new GerenciadorServidores();
        GerenciadorUsuarios gerenciadorUsuarios = new GerenciadorUsuarios();
        Autenticador autenticador = new Autenticador(gerenciadorUsuarios);

        gerenciadorUsuarios.adicionarUsuario(new PessoaFisica("1", "João", "joao@exemplo.com", "123", "123.456.789-00"));
        gerenciadorUsuarios.adicionarUsuario(new Gestor("2", "Maria", "maria@dcrow.com", "admin", "Administrador"));
        gerenciadorServidores.criarServidorDedicado("Intel Xeon E5-2670", 50, 16, 20, 1000, 8, "Ativo", "Linux", 1000, 16);
        gerenciadorServidores.criarServidorGPU("AMD Ryzen 9 5900X", 100, 32, 30, 2000, 16, "Ativo", "Windows", 2000, 32, 2, "NVIDIA RTX 3090", 24, 10496, 350);
        gerenciadorServidores.criarServidorStorage("Intel Core i9-10900K", 200, 64, 40, 4000, 32, "Ativo", "Linux", 4000, 64, 4, "SSD", "RAID 10", 100000, 2000);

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
            System.out.print("1- Listar Servidores Fretados\n2- Listar Servidores Disponíveis\n3- Fretar Máquina\n4- Sair\nEscolha uma opção: ");
            int opcao = sc.nextInt();
            switch (opcao) {
                case 1:
                    if(cliente.getServidoresFretados().isEmpty()) {
                        System.out.println("Nenhum servidor fretado.");
                        break;
                    } else {
                        System.out.println("Servidores fretados:");
                    }
                    for(Servidor servidor : cliente.getServidoresFretados()) {
                        System.out.println("Modelo CPU: " + servidor.getModeloCpu() + ", Memória RAM: " + servidor.getMemoriaRAMGB() + "GB, Sistema Operacional: " + servidor.getSistemaOperacional());
                    }
                    break;
                case 2:
                    // Listar servidores disponíveis
                    break;
                case 3:
                    // Fretar Máquina
                    break;
                case 4:
                    autenticador.logout();
                    run = false;
                    break;
                default:
                    System.out.println("Opção inválida!");
            }
        }
    }

}
