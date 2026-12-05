package monitoramento;

import java.util.Comparator;

public class ComparadorPorDataHora implements Comparator<RegistroHistorico> {

    @Override
    public int compare(RegistroHistorico a, RegistroHistorico b) {
        return a.getDataHora().compareTo(b.getDataHora());
    }
}
