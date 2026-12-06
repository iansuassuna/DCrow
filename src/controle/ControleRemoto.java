package controle;

import arquivo.Campos;
import chamados.Chamado;
import chamados.ChamadoException;
import chamados.GerenciadorChamados;
import fretes.ContratoFrete;
import fretes.FreteException;
import fretes.GerenciadorFretes;
import pagamentos.GerenciadorPagamentos;
import monitoramento.MonitorServidores;
import servidores.EstadoOperacional;
import servidores.GerenciadorServidores;
import servidores.Servidor;
import servidores.StatusServidor;
import usuarios.GerenciadorUsuarios;
import usuarios.Gestor;
import usuarios.Usuario;

import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ControleRemoto {
    private final GerenciadorServidores gerenciadorServidores;
    private final GerenciadorFretes gerenciadorFretes;
    private final GerenciadorChamados gerenciadorChamados;
    private final GerenciadorPagamentos gerenciadorPagamentos;
    private final List<ComandoExecutado> comandos;
    private int proximoId;

    public ControleRemoto(GerenciadorServidores gerenciadorServidores, GerenciadorFretes gerenciadorFretes,
                          GerenciadorChamados gerenciadorChamados, GerenciadorPagamentos gerenciadorPagamentos) {
        this.gerenciadorServidores = gerenciadorServidores;
        this.gerenciadorFretes = gerenciadorFretes;
        this.gerenciadorChamados = gerenciadorChamados;
        this.gerenciadorPagamentos = gerenciadorPagamentos;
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
        verificarRN02(servidor, "a formatação");
        if (servidor.getEstado() == EstadoOperacional.DESLIGADO) {
            throw new ControleRemotoException("Ligue o servidor ou coloque-o em manutenção para formatar.");
        }
    }

    public void formatar(Servidor servidor, String novoSistemaOperacional, Gestor operador) throws ControleRemotoException {
        verificarSePodeFormatar(servidor);
        if (novoSistemaOperacional == null || novoSistemaOperacional.trim().isEmpty()) {
            throw new ControleRemotoException("Informe o sistema operacional a instalar.");
        }
        Chamado chamado = gerenciadorChamados.buscarChamadoAutorizando(servidor);
        String anterior = servidor.getSistemaOperacional();
        servidor.formatar(novoSistemaOperacional.trim());
        String detalhe = anterior + " -> " + servidor.getSistemaOperacional();
        if (chamado != null) {
            detalhe += " | autorizado pelo chamado " + chamado.getId();
            avisarNoChamado(chamado, operador, "Servidor formatado pelo controle remoto (" + anterior + " -> "
                    + servidor.getSistemaOperacional() + ").");
        }
        registrar(servidor, ComandoRemoto.FORMATAR, operador, detalhe);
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

    // Com a autorização do cliente (RN02), o contrato da máquina removida é encerrado.
    public void removerServidor(Servidor servidor, Gestor operador) throws ControleRemotoException {
        verificarRN02(servidor, "a remoção");
        if (servidor.estaLigado()) {
            throw new ControleRemotoException("Desligue o servidor ou coloque-o em manutenção antes de removê-lo.");
        }
        String detalhe = "sem rack";
        if (servidor.getRack() != null) {
            detalhe = "estava no rack " + servidor.getRack().getNome();
        }
        Chamado chamado = gerenciadorChamados.buscarChamadoAutorizando(servidor);
        if (chamado != null) {
            ContratoFrete contrato = gerenciadorFretes.buscarContratoAtivo(servidor);
            double estorno = contrato.calcularEstorno();
            try {
                gerenciadorFretes.encerrar(contrato);
            } catch (FreteException fe) {
                throw new IllegalStateException("Servidor fretado sem contrato ativo.", fe);
            }
            gerenciadorPagamentos.estornar(contrato, estorno);
            String valorFormatado = String.format("R$ %.2f", estorno);
            detalhe += " | autorizado pelo chamado " + chamado.getId()
                    + " | contrato " + contrato.getId() + " encerrado | estorno: " + valorFormatado;
            avisarNoChamado(chamado, operador, "Servidor removido do data center. O contrato " + contrato.getId()
                    + " foi encerrado e " + valorFormatado + " foram devolvidos ao seu saldo.");
        }
        gerenciadorServidores.removerServidor(servidor);
        registrar(servidor, ComandoRemoto.REMOVER, operador, detalhe);
    }

    // RN02: remover ou formatar um servidor do cliente exige um chamado aberto por ele autorizando.
    public boolean precisaDeAutorizacaoDoCliente(Servidor servidor) {
        return servidor.getStatus() != StatusServidor.LIVRE && !gerenciadorChamados.temChamadoAutorizando(servidor);
    }

    private void verificarRN02(Servidor servidor, String acao) throws ControleRemotoException {
        if (!precisaDeAutorizacaoDoCliente(servidor)) {
            return;
        }
        if (servidor.getStatus() == StatusServidor.RESERVADO) {
            throw new ControleRemotoException("RN02: o servidor está reservado para " + servidor.getCliente().getNome()
                    + ", aguardando pagamento. Espere o pagamento ou o cancelamento do contrato.");
        }
        throw new ControleRemotoException("RN02: o servidor está fretado para " + servidor.getCliente().getNome()
                + " e não há chamado aberto pelo cliente autorizando " + acao + ".");
    }

    private void avisarNoChamado(Chamado chamado, Gestor operador, String texto) {
        try {
            gerenciadorChamados.responder(chamado, operador, texto);
        } catch (ChamadoException ce) {
            throw new IllegalStateException("O chamado que autorizou a ação deveria estar aberto.", ce);
        }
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

    // Arquivo comandos.txt: id;idServidor;comando;idGestor;dataHora;detalhe
    public void salvar(PrintWriter saida) {
        for (ComandoExecutado comando : comandos) {
            saida.println(comando.getId() + ";" + comando.getServidor().getId() + ";" + comando.getComando() + ";"
                    + Campos.texto(comando.getOperador().getId()) + ";" + Campos.dataHora(comando.getDataHora()) + ";"
                    + Campos.texto(comando.getDetalhe()));
        }
    }

    public void carregarLinha(Scanner campos, GerenciadorUsuarios gerenciadorUsuarios) {
        int id = campos.nextInt();
        int idServidor = campos.nextInt();
        ComandoRemoto comando = ComandoRemoto.valueOf(campos.next());
        String idGestor = Campos.lerTexto(campos);
        LocalDateTime dataHora = Campos.lerDataHora(campos);
        String detalhe = Campos.lerTexto(campos);

        Servidor servidor = gerenciadorServidores.buscarPorIdIncluindoRemovidos(idServidor);
        if (servidor == null) {
            throw new IllegalArgumentException("Servidor " + idServidor + " não encontrado.");
        }
        Usuario usuario = gerenciadorUsuarios.buscarUsuarioPorId(idGestor);
        if (!(usuario instanceof Gestor)) {
            throw new IllegalArgumentException("Gestor " + idGestor + " não encontrado.");
        }
        comandos.add(new ComandoExecutado(id, servidor, comando, (Gestor) usuario, detalhe, dataHora));
        proximoId = Math.max(proximoId, id + 1);
    }
}
