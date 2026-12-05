import clientes.GerenciadorUsuarios;
import clientes.PessoaFisica;
import clientes.Usuario;
import servidores.*;

import java.util.Scanner;

public class Sistema {


    public boolean login(GerenciadorUsuarios gerenciadorUsuarios, String email, String senha) {
        if(gerenciadorUsuarios.autenticarUsuario(email, senha)) {
            System.out.println("Autenticação bem-sucedida!");
            return true;
        } else {
            System.out.println("Autenticação falhou!");
        }
        return false;
    }

    public static void main(String[] args) {
        boolean run = true;

        Sistema sistema = new Sistema();

        GerenciadorServidores gerenciadorServidores = new GerenciadorServidores();
        GerenciadorUsuarios gerenciadorUsuarios = new GerenciadorUsuarios();

        gerenciadorUsuarios.adicionarUsuario(new PessoaFisica("1", "João", "joao@exemplo.com", "123", "123.456.789-00"));
        gerenciadorServidores.criarServidorDedicado("Intel Xeon E5-2670", 50, 16, 20, 1000, 8, "Ativo", "Linux", 1000, 16);
        gerenciadorServidores.criarServidorGPU("AMD Ryzen 9 5900X", 100, 32, 30, 2000, 16, "Ativo", "Windows", 2000, 32, 2, "NVIDIA RTX 3090", 24, 10496, 350);
        gerenciadorServidores.criarServidorStorage("Intel Core i9-10900K", 200, 64, 40, 4000, 32, "Ativo", "Linux", 4000, 64, 4, "SSD", "RAID 10", 100000, 2000);

        Scanner sc = new Scanner(System.in);
        System.out.println("Digite e-mail: ");
        String email = sc.next();
        System.out.println("Digite senha: ");
        String senha = sc.next();

        Usuario usuario = null;

        if(!sistema.login(gerenciadorUsuarios, email, senha)) {
            System.out.println("Falha no login. Saindo...");
            return;
        }else{
            usuario = gerenciadorUsuarios.buscarUsuarioPorEmail(email);
            while(run) {
                System.out.print("1- Listar Servidores Fretados\n2- Listar Servidores Disponíveis\n3- Fretar Máquina\n4- Sair\nEscolha uma opção: ");
                int opcao = sc.nextInt();
                switch (opcao) {
                    case 1:
                        if(usuario.getServidoresFretados().isEmpty()) {
                            System.out.println("Nenhum servidor fretado.");
                            break;
                        } else {
                            System.out.println("Servidores fretados:");
                        }
                        for(Servidor servidor : usuario.getServidoresFretados()) {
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
                        run = false;
                        break;
                    default:
                        System.out.println("Opção inválida!");
                }
            }
        }
    }

}
