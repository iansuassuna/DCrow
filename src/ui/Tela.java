package ui;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Base das janelas: faz na interface gráfica o que o Console faz no terminal
// (ler texto, ler número, confirmar, mostrar mensagens).
public abstract class Tela extends JFrame {
    protected static final Color COR_TOPO = new Color(33, 47, 61);        // azul-escuro da faixa de cima
    protected static final Color COR_TEXTO_TOPO = new Color(200, 210, 220); // cinza-claro do resumo
    protected static final Color COR_ALERTA_TOPO = new Color(255, 120, 120);

    public Tela(String titulo, int largura, int altura) {
        super(titulo);
        setSize(largura, altura);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    protected void mostrar(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem);
    }

    protected void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    // Mostra um texto longo (histórico, conversa de chamado) numa caixa com rolagem.
    protected void mostrarTexto(String titulo, String texto) {
        JTextArea area = new JTextArea(texto, 15, 60);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), titulo, JOptionPane.PLAIN_MESSAGE);
    }

    protected boolean confirmar(String pergunta) {
        int resposta = JOptionPane.showConfirmDialog(this, pergunta, "Confirmar", JOptionPane.YES_NO_OPTION);
        return resposta == JOptionPane.YES_OPTION;
    }

    // Devolve null se a pessoa cancelar. Assim como no Console, ';' não é aceito (é o separador dos arquivos).
    protected String lerTexto(String mensagem) {
        String texto = JOptionPane.showInputDialog(this, mensagem);
        while (texto != null && (texto.trim().isEmpty() || texto.contains(";"))) {
            texto = JOptionPane.showInputDialog(this, "Texto vazio ou com ; não é permitido.\n" + mensagem);
        }
        if (texto == null) {
            return null;
        }
        return texto.trim();
    }

    // Devolve null se a pessoa cancelar.
    protected Integer lerInteiro(String mensagem) {
        String texto = lerTexto(mensagem);
        while (texto != null) {
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException nfe) {
                texto = lerTexto("Digite um número válido.\n" + mensagem);
            }
        }
        return null;
    }

    // Assim como o Console.lerDecimal, aceita vírgula ou ponto. Lança NumberFormatException se não for número.
    protected double converterDecimal(String texto) {
        return Double.parseDouble(texto.replace(',', '.'));
    }

    // Devolve null se a pessoa cancelar.
    protected LocalDate lerData(String mensagem) {
        String texto = lerTexto(mensagem);
        while (texto != null) {
            try {
                return LocalDate.parse(texto, Console.FORMATO_DATA);
            } catch (DateTimeParseException dtpe) {
                texto = lerTexto("Data inválida, use dd/mm/aaaa.\n" + mensagem);
            }
        }
        return null;
    }

    // Vários campos numa caixa só (ex.: cadastro de servidor).
    // Devolve o que foi digitado, na mesma ordem dos rótulos, ou null se a pessoa cancelar.
    protected String[] lerFormulario(String titulo, String[] rotulos) {
        return lerFormulario(titulo, rotulos, null);
    }

    // Mesma coisa, mas os campos já vêm preenchidos (usado para editar).
    protected String[] lerFormulario(String titulo, String[] rotulos, String[] valoresIniciais) {
        JPanel painel = new JPanel(new GridLayout(rotulos.length, 2, 5, 5));
        JTextField[] campos = new JTextField[rotulos.length];
        for (int i = 0; i < rotulos.length; i++) {
            campos[i] = new JTextField(18);
            if (valoresIniciais != null) {
                campos[i].setText(valoresIniciais[i]);
            }
            painel.add(new JLabel(rotulos[i]));
            painel.add(campos[i]);
        }

        while (true) {
            int resposta = JOptionPane.showConfirmDialog(this, painel, titulo,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (resposta != JOptionPane.OK_OPTION) {
                return null;
            }
            String[] valores = new String[rotulos.length];
            boolean preenchido = true;
            for (int i = 0; i < rotulos.length; i++) {
                valores[i] = campos[i].getText().trim();
                if (valores[i].isEmpty() || valores[i].contains(";")) {
                    preenchido = false;
                }
            }
            if (preenchido) {
                return valores;
            }
            mostrarErro("Preencha todos os campos (o caractere ; não é permitido).");
        }
    }

    // Campo que esconde o que é digitado. Devolve null se a pessoa cancelar.
    protected String lerSenha(String mensagem) {
        JPasswordField campo = new JPasswordField();
        int resposta = JOptionPane.showConfirmDialog(this, campo, mensagem, JOptionPane.OK_CANCEL_OPTION);
        if (resposta != JOptionPane.OK_OPTION) {
            return null;
        }
        return new String(campo.getPassword());
    }

    // Mostra uma lista para escolher. Devolve a posição escolhida, ou -1 se cancelar.
    protected int escolher(String mensagem, Object[] opcoes) {
        Object escolhida = JOptionPane.showInputDialog(this, mensagem, getTitle(),
                JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);
        for (int i = 0; i < opcoes.length; i++) {
            if (opcoes[i] == escolhida) {
                return i;
            }
        }
        return -1;
    }

    protected JButton criarBotao(String texto, Runnable acao) {
        JButton botao = new JButton(texto);
        botao.addActionListener(e -> acao.run());
        return botao;
    }

    // Faixa azul de cima: título grande, uma linha de resumo embaixo e os botões à direita.
    protected JPanel criarTopo(String titulo, JLabel resumo, JButton... botoes) {
        JLabel rotuloTitulo = new JLabel(titulo);
        rotuloTitulo.setFont(rotuloTitulo.getFont().deriveFont(Font.BOLD, 20f));
        rotuloTitulo.setForeground(Color.WHITE);
        resumo.setForeground(COR_TEXTO_TOPO);

        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false); // deixa aparecer o azul do fundo
        textos.add(rotuloTitulo);
        textos.add(resumo);

        JPanel areaBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        areaBotoes.setOpaque(false);
        for (JButton botao : botoes) {
            areaBotoes.add(botao);
        }

        JPanel topo = new JPanel(new BorderLayout());
        topo.setBackground(COR_TOPO);
        topo.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        topo.add(textos, BorderLayout.CENTER);
        topo.add(areaBotoes, BorderLayout.EAST);
        return topo;
    }

    // Uma aba: o conteúdo (uma tabela ou um texto) no meio e os botões embaixo.
    protected JPanel criarAba(JComponent conteudo, JButton... botoes) {
        JPanel aba = new JPanel(new BorderLayout());
        aba.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        aba.add(new JScrollPane(conteudo), BorderLayout.CENTER);
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (JButton botao : botoes) {
            barra.add(botao);
        }
        aba.add(barra, BorderLayout.SOUTH);
        return aba;
    }
}
