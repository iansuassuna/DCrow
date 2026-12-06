package fretes;

import arquivo.Campos;
import servidores.GerenciadorServidores;
import servidores.Servidor;
import usuarios.Cliente;
import usuarios.GerenciadorUsuarios;
import usuarios.Usuario;

import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GerenciadorFretes {
    private final List<ContratoFrete> contratos;
    private int proximoId;

    public GerenciadorFretes() {
        this.contratos = new ArrayList<>();
        this.proximoId = 1;
    }

    // Monta um orçamento sem alterar nada: nem o servidor, nem a lista de contratos.
    public ContratoFrete simular(Cliente cliente, Servidor servidor, int dias) throws FreteException {
        validar(cliente, servidor, dias);
        return new ContratoFrete(cliente, servidor, LocalDate.now(), dias);
    }

    // Cria o contrato PENDENTE e já reserva o servidor, para ninguém fretá-lo enquanto o cliente paga.
    // O contrato só fica ATIVO quando o pagamento for confirmado.
    public ContratoFrete fretar(Cliente cliente, Servidor servidor, int dias) throws FreteException {
        ContratoFrete contrato = simular(cliente, servidor, dias); // valida tudo antes de mudar estado
        servidor.reservar(cliente);
        contrato.registrar(proximoId);
        proximoId++;
        contratos.add(contrato);
        return contrato;
    }

    public void confirmarPagamento(ContratoFrete contrato) throws FreteException {
        if (!contrato.estaPendente()) {
            throw new FreteException("O contrato " + contrato.getId() + " não está aguardando pagamento.");
        }
        contrato.ativar();
        contrato.getServidor().confirmarFrete();
    }

    public void cancelar(ContratoFrete contrato) throws FreteException {
        if (!contrato.estaPendente()) {
            throw new FreteException("Só é possível cancelar um contrato aguardando pagamento.");
        }
        contrato.cancelar();
        contrato.getServidor().liberar();
    }

    public void encerrar(ContratoFrete contrato) throws FreteException {
        if (!contrato.estaAtivo()) {
            throw new FreteException("O contrato " + contrato.getId() + " não está ativo.");
        }
        contrato.encerrar();
        contrato.getServidor().liberar();
    }
    public int encerrarVencidos() {
        int encerrados = 0;
        for (ContratoFrete contrato : contratos) {
            if (contrato.estaVencido()) {
                contrato.encerrar();
                contrato.getServidor().liberar();
                encerrados++;
            }
        }
        return encerrados;
    }

    public List<ContratoFrete> listarContratosPor(Cliente cliente) {
        List<ContratoFrete> resultado = new ArrayList<>();
        for (ContratoFrete contrato : contratos) {
            if (contrato.getCliente().equals(cliente)) {
                resultado.add(contrato);
            }
        }
        return resultado;
    }

    public ContratoFrete buscarContratoAtivo(Servidor servidor) {
        for (ContratoFrete contrato : contratos) {
            if (contrato.estaAtivo() && contrato.getServidor().equals(servidor)) {
                return contrato;
            }
        }
        return null;
    }

    public List<ContratoFrete> listarContratosAtivos() {
        List<ContratoFrete> resultado = new ArrayList<>();
        for (ContratoFrete contrato : contratos) {
            if (contrato.estaAtivo()) {
                resultado.add(contrato);
            }
        }
        return resultado;
    }

    // Soma dos contratos pagos (ativos e encerrados); pendentes e cancelados não entram
    public double calcularFaturamento() {
        double total = 0;
        for (ContratoFrete contrato : contratos) {
            if (contrato.foiPago()) {
                total += contrato.getValorTotal();
            }
        }
        return total;
    }

    public List<ContratoFrete> getContratos() {
        return contratos;
    }

    private void validar(Cliente cliente, Servidor servidor, int dias) throws FreteException {
        if (cliente == null) {
            throw new FreteException("Cliente não informado.");
        }
        if (servidor == null) {
            throw new FreteException("Servidor não informado.");
        }
        if (dias <= 0) {
            throw new FreteException("O período do frete deve ser de pelo menos 1 dia.");
        }
        // RN01
        if (!servidor.estaDisponivel()) {
            throw new FreteException("Servidor indisponível para frete (status: " + servidor.getStatus()
                    + ", estado: " + servidor.getEstado() + ").");
        }
    }

    public List<ContratoFrete> listarPorCliente(Cliente cliente) {
        List<ContratoFrete> resultado = new ArrayList<>();
        for (ContratoFrete contrato : contratos) {
            if (contrato.getCliente().equals(cliente)) {
                resultado.add(contrato);
            }
        }
        return resultado;
    }

    public ContratoFrete buscarPorId(int id) {
        for (ContratoFrete contrato : contratos) {
            if (contrato.getId() == id) {
                return contrato;
            }
        }
        return null;
    }

    // Arquivo contratos.txt: id;idCliente;idServidor;dataInicio;dias;valorDiaria;status
    public void salvar(PrintWriter saida) {
        for (ContratoFrete contrato : contratos) {
            saida.println(contrato.getId() + ";" + Campos.texto(contrato.getCliente().getId()) + ";"
                    + contrato.getServidor().getId() + ";" + Campos.data(contrato.getDataInicio()) + ";"
                    + contrato.getDias() + ";" + contrato.getValorDiaria() + ";" + contrato.getStatus());
        }
    }

    public void carregarLinha(Scanner campos, GerenciadorUsuarios gerenciadorUsuarios,
                              GerenciadorServidores gerenciadorServidores) {
        int id = campos.nextInt();
        String idCliente = Campos.lerTexto(campos);
        int idServidor = campos.nextInt();
        LocalDate dataInicio = Campos.lerData(campos);
        int dias = campos.nextInt();
        double valorDiaria = campos.nextDouble();
        StatusContrato status = StatusContrato.valueOf(campos.next());

        Usuario usuario = gerenciadorUsuarios.buscarUsuarioPorId(idCliente);
        if (!(usuario instanceof Cliente)) {
            throw new IllegalArgumentException("Cliente " + idCliente + " não encontrado.");
        }
        Servidor servidor = gerenciadorServidores.buscarPorIdIncluindoRemovidos(idServidor);
        if (servidor == null) {
            throw new IllegalArgumentException("Servidor " + idServidor + " não encontrado.");
        }
        if (buscarPorId(id) != null) {
            throw new IllegalArgumentException("Contrato " + id + " repetido.");
        }
        contratos.add(new ContratoFrete(id, (Cliente) usuario, servidor, dataInicio, dias, valorDiaria, status));
        proximoId = Math.max(proximoId, id + 1);
    }
}
