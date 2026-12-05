package fretes;

import servidores.Servidor;
import usuarios.Cliente;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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

    public ContratoFrete fretar(Cliente cliente, Servidor servidor, int dias) throws FreteException {
        ContratoFrete contrato = simular(cliente, servidor, dias); // valida tudo antes de mudar estado
        servidor.fretar(cliente);
        contrato.ativar(proximoId);
        proximoId++;
        contratos.add(contrato);
        return contrato;
    }

    public void encerrar(ContratoFrete contrato) throws FreteException {
        if (!contrato.estaAtivo()) {
            throw new FreteException("O contrato " + contrato.getId() + " não está ativo.");
        }
        contrato.encerrar();
        contrato.getServidor().liberar();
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

    public List<ContratoFrete> listarContratosAtivos() {
        List<ContratoFrete> resultado = new ArrayList<>();
        for (ContratoFrete contrato : contratos) {
            if (contrato.estaAtivo()) {
                resultado.add(contrato);
            }
        }
        return resultado;
    }

    // Soma de todos os contratos que chegaram a ser fechados (ativos e encerrados)
    public double calcularFaturamento() {
        double total = 0;
        for (ContratoFrete contrato : contratos) {
            total += contrato.getValorTotal();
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
            throw new FreteException("Servidor indisponível para frete (status: " + servidor.getStatus() + ").");
        }
    }
}
