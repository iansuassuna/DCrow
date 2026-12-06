package ui;

import chamados.Chamado;
import chamados.Mensagem;
import servidores.Servidor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

public class Console {
    public static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    public static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");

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

    // Os arquivos de dados separam os campos com ';', então ele não pode aparecer nos textos.
    public static String lerTexto(Scanner sc, String mensagem) {
        System.out.print(mensagem);
        String texto = sc.nextLine().trim();
        while (texto.isEmpty() || texto.contains(";")) {
            if (texto.contains(";")) {
                System.out.print("O caractere ; não é permitido. Digite novamente: ");
            }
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

    public static String descreverChamado(Chamado chamado) {
        String linha = "Chamado " + chamado.getId() + " | " + chamado.getStatus() + " | " + chamado.getTipo()
                + " | Servidor #" + chamado.getServidor().getId() + " | " + chamado.getAssunto();
        if (chamado.autorizaManutencao()) {
            linha += " | autoriza formatar/remover";
        }
        return linha;
    }

    public static void imprimirConversa(Chamado chamado) {
        System.out.println(descreverConversa(chamado));
    }

    // Usado pelo console e pela interface gráfica.
    public static String descreverConversa(Chamado chamado) {
        String texto = descreverChamado(chamado) + "\n";
        texto += "Aberto por " + chamado.getCliente().getNome() + " em "
                + chamado.getDataAbertura().format(FORMATO_DATA_HORA) + "\n";
        for (Mensagem mensagem : chamado.getMensagens()) {
            String papel = "Gestor";
            if (mensagem.foiEnviadaPeloCliente()) {
                papel = "Cliente";
            }
            texto += "  [" + mensagem.getDataHora().format(FORMATO_DATA_HORA) + "] "
                    + mensagem.getAutor().getNome() + " (" + papel + "): " + mensagem.getTexto() + "\n";
        }
        if (!chamado.estaAberto()) {
            texto += "Resolvido em " + chamado.getDataResolucao().format(FORMATO_DATA_HORA) + ".";
        }
        return texto;
    }

    public static String descreverServidor(Servidor servidor) {
        return "#" + servidor.getId() + " " + servidor.getClass().getSimpleName()
                + " | CPU: " + servidor.getModeloCpu()
                + " | RAM: " + servidor.getMemoriaRAMGB() + "GB"
                + " | SO: " + servidor.getSistemaOperacional()
                + " | Diária: " + formatarValor(servidor.getValorDiaria());
    }
}
