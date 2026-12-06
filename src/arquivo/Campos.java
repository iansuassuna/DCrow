package arquivo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Scanner;

// Ajuda a gravar e ler as linhas dos arquivos .txt: um registro por linha, campos separados por ';'.
public class Campos {
    public static final String SEPARADOR = ";";
    public static final String VAZIO = "-";

    // Locale.ROOT faz o nextDouble aceitar ponto decimal (150.5) em qualquer computador.
    public static Scanner abrir(String linha) {
        Scanner campos = new Scanner(linha);
        campos.useDelimiter(SEPARADOR);
        campos.useLocale(Locale.ROOT);
        return campos;
    }

    // O ';' separaria o campo em dois, então é trocado por ','. O Console já não deixa digitá-lo.
    public static String texto(String valor) {
        if (valor == null || valor.isEmpty()) {
            return VAZIO;
        }
        return valor.replace(SEPARADOR, ",").replace("\n", " ");
    }

    public static String data(LocalDate data) {
        if (data == null) {
            return VAZIO;
        }
        return data.toString();
    }

    public static String dataHora(LocalDateTime dataHora) {
        if (dataHora == null) {
            return VAZIO;
        }
        return dataHora.toString();
    }

    public static String lerTexto(Scanner campos) {
        String valor = campos.next();
        if (valor.equals(VAZIO)) {
            return null;
        }
        return valor;
    }

    public static LocalDate lerData(Scanner campos) {
        String valor = lerTexto(campos);
        if (valor == null) {
            return null;
        }
        return LocalDate.parse(valor);
    }

    public static LocalDateTime lerDataHora(Scanner campos) {
        String valor = lerTexto(campos);
        if (valor == null) {
            return null;
        }
        return LocalDateTime.parse(valor);
    }
}
