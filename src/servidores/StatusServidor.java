package servidores;

public enum StatusServidor {
    LIVRE,
    RESERVADO,  // frete confirmado pelo cliente, aguardando pagamento
    FRETADO,    // frete pago
    OFFLINE,
    MANUTENCAO
}
