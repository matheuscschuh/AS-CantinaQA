package br.ulbra.cantina.repositorio;

import br.ulbra.cantina.modelo.Pedido;
import br.ulbra.cantina.modelo.Produto;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RepositorioEmMemoria implements RepositorioCantina {
    private final Map<Long, Produto> produtos = new LinkedHashMap<>();
    private final Map<Long, Pedido> pedidos = new LinkedHashMap<>();
    private long proximoId;

    public RepositorioEmMemoria() { reiniciar(); }

    public synchronized void reiniciar() {
        produtos.clear(); pedidos.clear(); proximoId = 1;
        produtos.put(1L, new Produto(1, "Suco", 10.00, 10));
        produtos.put(2L, new Produto(2, "Sanduiche", 20.00, 5));
        produtos.put(3L, new Produto(3, "Combo", 25.00, 2));
        produtos.put(4L, new Produto(4, "Agua", 5.00, 20));
    }
    public synchronized Produto buscarProduto(long id) { return produtos.get(id); }
    public synchronized List<Produto> listarProdutos() { return List.copyOf(produtos.values()); }
    public synchronized void atualizarEstoque(long id, int estoque) {
        Produto p = produtos.get(id);
        produtos.put(id, new Produto(id, p.getNome(), p.getPreco(), estoque));
    }
    public synchronized Pedido salvarPedido(long produtoId, int quantidade, double subtotal, double desconto, double total) {
        Pedido pedido = new Pedido(proximoId++, produtoId, quantidade, subtotal, desconto, total);
        pedidos.put(pedido.getId(), pedido);
        return pedido;
    }
    public synchronized Pedido buscarPedido(long id) { return pedidos.get(id); }
    public synchronized int contarPedidos() { return pedidos.size(); }
}
