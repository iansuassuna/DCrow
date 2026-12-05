package ui;

import servidores.Servidor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

public class Console {
    public static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    public static int lerInteiro(Scanner sc, String mensagem) {
        System.out.print(mensagem);
        while (!sc.hasNextInt()) {
            sc.next();
            System.out.print("Digite um número válido: ");
        }
        return sc.nextInt();
    }

    // Aceita vírgula ou ponto como separador decimal.
    public static double lerDecimal(Scanner sc, String mensagem) {
        System.out.print(mensagem);
        while (true) {
            String texto = sc.next().replace(',', '.');
            try {
                return Double.parseDouble(texto);
            } catch (NumberFormatException nfe) {
                System.out.print("Digite um número válido: ");
            }
        }
    }

    // Lê uma linha inteira (aceita espaços), ignorando o que sobrou da leitura anterior.
    public static LocalDate lerData(Scanner sc, String mensagem) {
        System.out.print(mensagem);
        while (true) {
            String texto = sc.next();
            try {
                return LocalDate.parse(texto, FORMATO_DATA);
            } catch (DateTimeParseException dtpe) {
                System.out.print("Data inválida, use dd/mm/aaaa: ");
            }
        }
    }

    public static String lerTexto(Scanner sc, String mensagem) {
        System.out.print(mensagem);
        String texto = sc.nextLine().trim();
        while (texto.isEmpty()) {
            texto = sc.nextLine().trim();
        }
        return texto;
    }

    public static boolean confirmar(Scanner sc, String pergunta) {
        System.out.print(pergunta + " (s/n): ");
        return sc.next().equalsIgnoreCase("s");
    }

    public static String formatarValor(double valor) {
        return String.format("R$ %.2f", valor);
    }

    public static String descreverTelemetria(Servidor servidor) {
        return String.format("CPU %5.1f%% | RAM %5.1f%% | Disco %5.1f%% | %5.1f °C",
                servidor.getUsoCpu(), servidor.getPercentualMemoriaRAM(),
                servidor.getPercentualArmazenamento(), servidor.getTemperatura());
    }

    public static String descreverServidor(Servidor servidor) {
        return "#" + servidor.getId() + " " + servidor.getClass().getSimpleName()
                + " | CPU: " + servidor.getModeloCpu()
                + " | RAM: " + servidor.getMemoriaRAMGB() + "GB"
                + " | SO: " + servidor.getSistemaOperacional()
                + " | Diária: " + formatarValor(servidor.getValorDiaria());
    }
}
