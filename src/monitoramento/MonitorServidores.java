package monitoramento;

import servidores.GerenciadorServidores;
import servidores.Servidor;

import java.util.Random;

public class MonitorServidores {
    // RN03
    public static final double TEMPERATURA_CRITICA = 85;
    public static final double TEMPERATURA_DESLIGAMENTO = 95;
    public static final double LIMITE_SOBRECARGA = 90;

    private final GerenciadorServidores gerenciadorServidores;
    private final GerenciadorAlertas gerenciadorAlertas;
    private final Random random;

    public MonitorServidores(GerenciadorServidores gerenciadorServidores, GerenciadorAlertas gerenciadorAlertas) {
        this.gerenciadorServidores = gerenciadorServidores;
        this.gerenciadorAlertas = gerenciadorAlertas;
        this.random = new Random();
    }

    // Gera uma nova leitura para cada servidor e aplica as regras. Devolve quantos alertas novos surgiram.
    public int executarCiclo() {
        int alertasAntes = gerenciadorAlertas.getAlertas().size();
        for (Servidor servidor : gerenciadorServidores.getServidores()) {
            simularLeitura(servidor);
            avaliar(servidor);
        }
        return gerenciadorAlertas.getAlertas().size() - alertasAntes;
    }

    // Para demonstrar a RN03: força uma temperatura e aplica as regras na hora.
    public void simularTemperatura(Servidor servidor, double temperatura) {
        servidor.registrarLeitura(servidor.getUsoCpu(), servidor.getUsoMemoriaRAM(), temperatura);
        avaliar(servidor);
    }
    public void simularFalha(Servidor servidor) {
        servidor.registrarFalha();
        String mensagem = "Falha crítica detectada no hardware do servidor #" + servidor.getId() + ".";
        if (servidor.getCliente() != null) {
            mensagem += " Cliente afetado: " + servidor.getCliente().getNome() + ".";
        }
        gerenciadorAlertas.registrar(servidor, TipoAlerta.DESLIGAMENTO_EMERGENCIA, NivelAlerta.CRITICO, mensagem);
    }
    public void avaliar(Servidor servidor) {
        if (!servidor.estaLigado()) {
            return;
        }
        if (servidor.getPercentualArmazenamento() > LIMITE_SOBRECARGA) {
            registrarSeNovo(servidor, TipoAlerta.DISCO_CHEIO, NivelAlerta.AVISO,
                    "Uso de disco em " + formatar(servidor.getPercentualArmazenamento()) + "%.");
        }
        if (servidor.getTemperatura() >= TEMPERATURA_DESLIGAMENTO) {
            servidor.desligarEmergencia();
            String mensagem = "Temperatura de " + formatar(servidor.getTemperatura())
                    + " °C. Desligamento automático de emergência.";
            if (servidor.getCliente() != null) {
                mensagem += " Cliente afetado: " + servidor.getCliente().getNome() + ".";
            }
            gerenciadorAlertas.registrar(servidor, TipoAlerta.DESLIGAMENTO_EMERGENCIA, NivelAlerta.CRITICO, mensagem);
            return;
        }

        if (servidor.getTemperatura() > TEMPERATURA_CRITICA) {
            registrarSeNovo(servidor, TipoAlerta.SUPERAQUECIMENTO, NivelAlerta.CRITICO,
                    "Temperatura de " + formatar(servidor.getTemperatura()) + " °C, acima de "
                            + formatar(TEMPERATURA_CRITICA) + " °C.");
        }
        if (servidor.getUsoCpu() > LIMITE_SOBRECARGA) {
            registrarSeNovo(servidor, TipoAlerta.SOBRECARGA_CPU, NivelAlerta.AVISO,
                    "Uso de CPU em " + formatar(servidor.getUsoCpu()) + "%.");
        }
        if (servidor.getPercentualMemoriaRAM() > LIMITE_SOBRECARGA) {
            registrarSeNovo(servidor, TipoAlerta.SOBRECARGA_RAM, NivelAlerta.AVISO,
                    "Uso de RAM em " + formatar(servidor.getPercentualMemoriaRAM()) + "%.");
        }
    }

    // Evita repetir o mesmo alerta a cada ciclo enquanto o gestor não o leu.
    private void registrarSeNovo(Servidor servidor, TipoAlerta tipo, NivelAlerta nivel, String mensagem) {
        if (!gerenciadorAlertas.temAlertaNaoLido(servidor, tipo)) {
            gerenciadorAlertas.registrar(servidor, tipo, nivel, mensagem);
        }
    }

    private void simularLeitura(Servidor servidor) {
        if (!servidor.estaLigado()) {
            double temperatura = Math.max(Servidor.TEMPERATURA_AMBIENTE, servidor.getTemperatura() - 10);
            servidor.registrarLeitura(0, 0, temperatura);
            return;
        }

        double cpu = limitar(servidor.getUsoCpu() + variacao(15), 0, 100);
        double ram = limitar(servidor.getUsoMemoriaRAM() + variacao(servidor.getMemoriaRAMGB() * 0.1),
                0, servidor.getMemoriaRAMGB());
        double temperatura = servidor.getTemperaturaBase() + cpu * 0.5 + variacao(4);
        servidor.registrarLeitura(cpu, ram, temperatura);
        // Disco sobe entre 0% e 2% da capacidade total a cada ciclo (sem passar do limite)
        double acrescimoDisco = random.nextDouble() * (servidor.getArmazenamentoTotalGB() * 0.02);
        double novoDisco = limitar(servidor.getUsoArmazenamentoGB() + acrescimoDisco,
                0, servidor.getArmazenamentoTotalGB());
        servidor.setUsoArmazenamentoGB(novoDisco);
    }

    // Número aleatório entre -maximo e +maximo
    private double variacao(double maximo) {
        return (random.nextDouble() * 2 - 1) * maximo;
    }

    private double limitar(double valor, double minimo, double maximo) {
        return Math.max(minimo, Math.min(maximo, valor));
    }

    private String formatar(double valor) {
        return String.format("%.1f", valor);
    }
}
