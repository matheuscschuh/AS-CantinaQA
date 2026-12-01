package br.ulbra.cantina.modelo;

public class Produto {
    private final long id;
    private final String nome;
    private final double preco;
    private final int estoque;

    public Produto(long id, String nome, double preco, int estoque) {
        this.id = id; this.nome = nome; this.preco = preco; this.estoque = estoque;
    }
    public long getId() { return id; }
    public String getNome() { return nome; }
    public double getPreco() { return preco; }
    public int getEstoque() { return estoque; }
}
