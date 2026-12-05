package controle;

import monitoramento.MonitorServidores;
import servidores.EstadoOperacional;
import servidores.GerenciadorServidores;
import servidores.Servidor;
import servidores.StatusServidor;
import usuarios.Gestor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ControleRemoto {
    private final GerenciadorServidores gerenciadorServidores;
    private final List<ComandoExecutado> comandos;
    private int proximoId;

    public ControleRemoto(GerenciadorServidores gerenciadorServidores) {
        this.gerenciadorServidores = gerenciadorServidores;
        this.comandos = new ArrayList<>();
        this.proximoId = 1;
    }

    public void ligar(Servidor servidor, Gestor operador) throws ControleRemotoException {
        if (servidor.estaLigado()) {
            throw new ControleRemotoException("O servidor #" + servidor.getId() + " já está ligado.");
        }
        if (servidor.getEstado() == EstadoOperacional.MANUTENCAO) {
            throw new ControleRemotoException("O servidor está em manutenção. Retire-o da manutenção para ligá-lo.");
        }
        if (servidor.getTemperatura() > MonitorServidores.TEMPERATURA_CRITICA) {
            throw new ControleRemotoException("Temperatura ainda em " + String.format("%.1f", servidor.getTemperatura())
                    + " °C. Aguarde o servidor esfriar para ligá-lo.");
        }
        servidor.ligar();
        registrar(servidor, ComandoRemoto.LIGAR, operador, null);
    }

    public void desligar(Servidor servidor, Gestor operador) throws ControleRemotoException {
        if (servidor.getEstado() == EstadoOperacional.DESLIGADO) {
            throw new ControleRemotoException("O servidor #" + servidor.getId() + " já está desligado.");
        }
        if (servidor.getEstado() == EstadoOperacional.MANUTENCAO) {
            throw new ControleRemotoException("O servidor está em manutenção. Retire-o da manutenção antes.");
        }
        servidor.desligar();
        registrar(servidor, ComandoRemoto.DESLIGAR, operador, null);
    }

    public void reiniciar(Servidor servidor, Gestor operador) throws ControleRemotoException {
        if (!servidor.estaLigado()) {
            throw new ControleRemotoException("Só um servidor ligado pode ser reiniciado (estado: " + servidor.getEstado() + ").");
        }
        servidor.reiniciar();
        registrar(servidor, ComandoRemoto.REINICIAR, operador, null);
    }

    public void verificarSePodeFormatar(Servidor servidor) throws ControleRemotoException {
        if (precisaDeAutorizacaoDoCliente(servidor)) {
            throw new ControleRemotoException("RN02: o servidor está fretado para " + servidor.getCliente().getNome()
                    + " e não há chamado do cliente autorizando a formatação.");
        }
        if (servidor.getEstado() == EstadoOperacional.DESLIGADO) {
            throw new ControleRemotoException("Ligue o servidor ou coloque-o em manutenção para formatar.");
        }
    }

    public void formatar(Servidor servidor, String novoSistemaOperacional, Gestor operador) throws ControleRemotoException {
        verificarSePodeFormatar(servidor);
        if (novoSistemaOperacional == null || novoSistemaOperacional.trim().isEmpty()) {
            throw new ControleRemotoException("Informe o sistema operacional a instalar.");
        }
        String anterior = servidor.getSistemaOperacional();
        servidor.formatar(novoSistemaOperacional.trim());
        registrar(servidor, ComandoRemoto.FORMATAR, operador, anterior + " -> " + servidor.getSistemaOperacional());
    }

    public void colocarEmManutencao(Servidor servidor, Gestor operador) throws ControleRemotoException {
        if (servidor.getEstado() == EstadoOperacional.MANUTENCAO) {
            throw new ControleRemotoException("O servidor #" + servidor.getId() + " já está em manutenção.");
        }
        servidor.entrarEmManutencao();
        registrar(servidor, ComandoRemoto.ENTRAR_EM_MANUTENCAO, operador, null);
    }

    public void retirarDaManutencao(Servidor servidor, Gestor operador) throws ControleRemotoException {
        if (servidor.getEstado() != EstadoOperacional.MANUTENCAO) {
            throw new ControleRemotoException("O servidor #" + servidor.getId() + " não está em manutenção.");
        }
        servidor.sairDaManutencao();
        registrar(servidor, ComandoRemoto.SAIR_DA_MANUTENCAO, operador, null);
    }

    public void removerServidor(Servidor servidor, Gestor operador) throws ControleRemotoException {
        if (precisaDeAutorizacaoDoCliente(servidor)) {
            throw new ControleRemotoException("RN02: o servidor está fretado para " + servidor.getCliente().getNome()
                    + " e não há chamado do cliente autorizando a remoção.");
        }
        if (servidor.estaLigado()) {
            throw new ControleRemotoException("Desligue o servidor ou coloque-o em manutenção antes de removê-lo.");
        }
        String detalhe = "sem rack";
        if (servidor.getRack() != null) {
            detalhe = "estava no rack " + servidor.getRack().getNome();
        }
        gerenciadorServidores.removerServidor(servidor);
        registrar(servidor, ComandoRemoto.REMOVER, operador, detalhe);
    }

    // RN02: remover ou formatar um servidor do cliente exige um chamado autorizando.
    public boolean precisaDeAutorizacaoDoCliente(Servidor servidor) {
        return servidor.getStatus() != StatusServidor.LIVRE && !temChamadoAutorizando(servidor);
    }

    // Os chamados (RF04) ainda não existem; até lá, nenhum servidor fretado tem autorização.
    private boolean temChamadoAutorizando(Servidor servidor) {
        return false;
    }

    public List<ComandoExecutado> listarPor(Servidor servidor) {
        List<ComandoExecutado> resultado = new ArrayList<>();
        for (ComandoExecutado comando : comandos) {
            if (comando.getServidor().equals(servidor)) {
                resultado.add(comando);
            }
        }
        return resultado;
    }

    public List<ComandoExecutado> getComandos() {
        return comandos;
    }

    private void registrar(Servidor servidor, ComandoRemoto comando, Gestor operador, String detalhe) {
        comandos.add(new ComandoExecutado(proximoId, servidor, comando, operador, detalhe, LocalDateTime.now()));
        proximoId++;
    }
}
