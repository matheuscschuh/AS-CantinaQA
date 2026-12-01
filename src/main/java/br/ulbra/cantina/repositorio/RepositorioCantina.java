package br.ulbra.cantina.repositorio;

import br.ulbra.cantina.modelo.Pedido;
import br.ulbra.cantina.modelo.Produto;
import java.util.List;

public interface RepositorioCantina {
    Produto buscarProduto(long id);
    List<Produto> listarProdutos();
    void atualizarEstoque(long produtoId, int novoEstoque);
    Pedido salvarPedido(long produtoId, int quantidade, double subtotal, double desconto, double total);
    Pedido buscarPedido(long id);
    int contarPedidos();
}
