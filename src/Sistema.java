import autenticacao.AutenticacaoException;
import autenticacao.Autenticador;
import controle.ControleRemoto;
import fretes.GerenciadorFretes;
import monitoramento.GerenciadorAlertas;
import monitoramento.MonitorServidores;
import pagamentos.GerenciadorPagamentos;
import servidores.EstadoOperacional;
import servidores.GerenciadorServidores;
import ui.PainelGestor;
import ui.PortalCliente;
import usuarios.Cliente;
import usuarios.GerenciadorUsuarios;
import usuarios.Gestor;
import usuarios.PessoaFisica;
import usuarios.Usuario;

import java.util.Scanner;

public class Sistema {

    public static void main(String[] args) {
        GerenciadorServidores gerenciadorServidores = new GerenciadorServidores();
        GerenciadorUsuarios gerenciadorUsuarios = new GerenciadorUsuarios();
        GerenciadorFretes gerenciadorFretes = new GerenciadorFretes();
        GerenciadorPagamentos gerenciadorPagamentos = new GerenciadorPagamentos(gerenciadorFretes);
        GerenciadorAlertas gerenciadorAlertas = new GerenciadorAlertas();
        MonitorServidores monitor = new MonitorServidores(gerenciadorServidores, gerenciadorAlertas);
        ControleRemoto controleRemoto = new ControleRemoto();
        Autenticador autenticador = new Autenticador(gerenciadorUsuarios);

        PessoaFisica joao = new PessoaFisica("1", "João", "joao@exemplo.com", "123", "123.456.789-00");
        joao.creditar(2000);
        gerenciadorUsuarios.adicionarUsuario(joao);
        gerenciadorUsuarios.adicionarUsuario(new Gestor("2", "Maria", "maria@dcrow.com", "admin", "Administrador"));
        gerenciadorServidores.criarServidorDedicado("Intel Xeon E5-2670", 50, 16, 20, 1000, 8, EstadoOperacional.LIGADO, "Linux", 1000, 16).setValorDiaria(150);
        gerenciadorServidores.criarServidorGPU("AMD Ryzen 9 5900X", 100, 32, 30, 2000, 16, EstadoOperacional.LIGADO, "Windows", 2000, 32, 2, "NVIDIA RTX 3090", 24, 10496, 350).setValorDiaria(500);
        gerenciadorServidores.criarServidorStorage("Intel Core i9-10900K", 200, 64, 40, 4000, 32, EstadoOperacional.LIGADO, "Linux", 4000, 64, 4, "SSD", "RAID 10", 100000, 2000).setValorDiaria(200);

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
            PainelGestor painel = new PainelGestor(sc, (Gestor) usuario, gerenciadorServidores, gerenciadorUsuarios,
                    gerenciadorFretes, gerenciadorPagamentos, gerenciadorAlertas, monitor, controleRemoto, autenticador);
            painel.executar();
        } else {
            PortalCliente portal = new PortalCliente(sc, (Cliente) usuario, gerenciadorServidores,
                    gerenciadorFretes, gerenciadorPagamentos, monitor, autenticador);
            portal.executar();
        }
    }
}
