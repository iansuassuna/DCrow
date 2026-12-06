package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// Tabela só de leitura. Ao ser preenchida de novo (a cada ciclo do Timer),
// mantém a linha que estava selecionada. Também pinta os estados importantes.
public class Tabela extends JTable {
    private static final Color VERDE = new Color(30, 130, 60);
    private static final Color VERMELHO = new Color(200, 30, 30);
    private static final Color LARANJA = new Color(210, 110, 0);
    private static final Color CINZA = new Color(130, 130, 130);
    private static final Color LINHA_LISTRADA = new Color(242, 245, 248);

    private final DefaultTableModel modelo;
    private int linhaSelecionadaAntes;

    public Tabela(String... colunas) {
        modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        setModel(modelo);
        setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        setRowHeight(26);
        getTableHeader().setFont(getTableHeader().getFont().deriveFont(Font.BOLD));
        setDefaultRenderer(Object.class, new PintorDeCelula());
    }

    public void limpar() {
        linhaSelecionadaAntes = getSelectedRow();
        modelo.setRowCount(0);
    }

    public void adicionarLinha(Object... valores) {
        modelo.addRow(valores);
        int ultimaLinha = modelo.getRowCount() - 1;
        if (ultimaLinha == linhaSelecionadaAntes) {
            setRowSelectionInterval(ultimaLinha, ultimaLinha);
        }
    }

    // Cor do texto de acordo com o valor da célula (os nomes dos enums do sistema).
    private static Color corDoValor(Object valor) {
        switch (String.valueOf(valor)) {
            case "LIGADO":
            case "ATIVO":
                return VERDE;
            case "ERRO":
            case "CRITICO":
                return VERMELHO;
            case "MANUTENCAO":
            case "PENDENTE":
            case "AVISO":
            case "SIM":
                return LARANJA;
            case "DESLIGADO":
            case "ENCERRADO":
            case "CANCELADO":
                return CINZA;
            default:
                return Color.BLACK;
        }
    }

    // Desenha cada célula: linhas listradas, texto colorido e um pequeno espaço à esquerda.
    private static class PintorDeCelula extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionada,
                                                       boolean temFoco, int linha, int coluna) {
            super.getTableCellRendererComponent(tabela, valor, selecionada, temFoco, linha, coluna);
            setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
            if (selecionada) {
                return this; // a linha selecionada usa as cores padrão de seleção
            }
            if (linha % 2 == 0) {
                setBackground(Color.WHITE);
            } else {
                setBackground(LINHA_LISTRADA);
            }
            Color cor = corDoValor(valor);
            setForeground(cor);
            if (cor == Color.BLACK) {
                setFont(getFont().deriveFont(Font.PLAIN));
            } else {
                setFont(getFont().deriveFont(Font.BOLD));
            }
            return this;
        }
    }
}
