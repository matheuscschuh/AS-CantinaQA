package br.ulbra.cantina.modelo;

public class Pedido {
    private final long id;
    private final long produtoId;
    private final int quantidade;
    private final double subtotal;
    private final double desconto;
    private final double total;

    public Pedido(long id, long produtoId, int quantidade, double subtotal, double desconto, double total) {
        this.id = id; this.produtoId = produtoId; this.quantidade = quantidade;
        this.subtotal = subtotal; this.desconto = desconto; this.total = total;
    }
    public long getId() { return id; }
    public long getProdutoId() { return produtoId; }
    public int getQuantidade() { return quantidade; }
    public double getSubtotal() { return subtotal; }
    public double getDesconto() { return desconto; }
    public double getTotal() { return total; }
}
