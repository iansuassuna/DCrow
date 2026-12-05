package clientes;

public class ContratoFrete {
    private String id;
    private String descricao;
    private double valor;
    private String dataInicio;
    private String dataFim;

    public ContratoFrete(String id, String descricao, double valor, String dataInicio, String dataFim) {
        this.id = id;
        this.descricao = descricao;
        this.valor = valor;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
    }

    public String getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getValor() {
        return valor;
    }

    public String getDataInicio() {
        return dataInicio;
    }

    public String getDataFim() {
        return dataFim;
    }

}
