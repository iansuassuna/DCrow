package ui;

import servidores.Servidor;

import java.util.Scanner;

public class Console {

    public static int lerInteiro(Scanner sc, String mensagem) {
        System.out.print(mensagem);
        while (!sc.hasNextInt()) {
            sc.next();
            System.out.print("Digite um número válido: ");
        }
        return sc.nextInt();
    }

    public static boolean confirmar(Scanner sc, String pergunta) {
        System.out.print(pergunta + " (s/n): ");
        return sc.next().equalsIgnoreCase("s");
    }

    public static String formatarValor(double valor) {
        return String.format("R$ %.2f", valor);
    }

    public static String descreverServidor(Servidor servidor) {
        return "#" + servidor.getId() + " " + servidor.getClass().getSimpleName()
                + " | CPU: " + servidor.getModeloCpu()
                + " | RAM: " + servidor.getMemoriaRAMGB() + "GB"
                + " | SO: " + servidor.getSistemaOperacional()
                + " | Diária: " + formatarValor(servidor.getValorDiaria());
    }
}
