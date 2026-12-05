package servidores;

import java.util.ArrayList;
import java.util.List;

public class Rack {
    private final int id;
    private final String nome;
    private final String localizacao;
    private final int capacidade;
    private final List<Servidor> servidores;

    Rack(int id, String nome, String localizacao, int capacidade) {
        this.id = id;
        this.nome = nome;
        this.localizacao = localizacao;
        this.capacidade = capacidade;
        this.servidores = new ArrayList<>();
    }

    void adicionar(Servidor servidor) {
        if (estaCheio()) {
            throw new IllegalStateException("O rack " + nome + " está cheio.");
        }
        servidores.add(servidor);
    }

    void remover(Servidor servidor) {
        servidores.remove(servidor);
    }

    public boolean estaCheio() {
        return servidores.size() >= capacidade;
    }

    public boolean estaVazio() {
        return servidores.isEmpty();
    }

    public int getVagasLivres() {
        return capacidade - servidores.size();
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getLocalizacao() { return localizacao; }
    public int getCapacidade() { return capacidade; }
    public List<Servidor> getServidores() { return servidores; }
}
