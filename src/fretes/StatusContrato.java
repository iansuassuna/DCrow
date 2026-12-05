package fretes;

public enum StatusContrato {
    ORCAMENTO,  // simulado, ainda não confirmado pelo cliente
    PENDENTE,   // confirmado pelo cliente, aguardando pagamento (servidor reservado)
    ATIVO,      // pago: o servidor está fretado
    ENCERRADO,  // finalizado: o servidor foi liberado
    CANCELADO   // não foi pago (cancelado ou vencido): o servidor foi liberado
}
