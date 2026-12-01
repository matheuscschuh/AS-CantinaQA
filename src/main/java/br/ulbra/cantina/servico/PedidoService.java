package br.ulbra.cantina.servico;

import br.ulbra.cantina.modelo.Pedido;
import br.ulbra.cantina.modelo.Produto;
import br.ulbra.cantina.repositorio.RepositorioCantina;
import java.math.BigDecimal;

public class PedidoService {
    private final RepositorioCantina repositorio;
    private final CalculadoraPreco calculadora = new CalculadoraPreco();

    public PedidoService(RepositorioCantina repositorio) { this.repositorio = repositorio; }

    public synchronized Pedido criar(long produtoId, int quantidade) {
        if (produtoId <= 0) throw new RegraException(400, "Produto deve ser um inteiro positivo.");
        if (quantidade < 1 || quantidade > 10) throw new RegraException(400, "Quantidade deve estar entre 1 e 10.");
        Produto produto = repositorio.buscarProduto(produtoId);
        if (produto == null) throw new RegraException(404, "Produto nao encontrado.");
        if (quantidade > produto.getEstoque()) throw new RegraException(409, "Estoque insuficiente.");

        double subtotal = BigDecimal.valueOf(produto.getPreco()).multiply(BigDecimal.valueOf(quantidade)).doubleValue();
        double total = calculadora.calcularTotal(subtotal);
        double desconto = BigDecimal.valueOf(subtotal).subtract(BigDecimal.valueOf(total)).doubleValue();
        Pedido pedido = repositorio.salvarPedido(produtoId, quantidade, subtotal, desconto, total);
        repositorio.atualizarEstoque(produtoId, produto.getEstoque() - quantidade);
        return pedido;
    }
}
