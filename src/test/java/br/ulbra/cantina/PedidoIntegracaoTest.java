package br.ulbra.cantina;

import br.ulbra.cantina.modelo.Pedido;
import br.ulbra.cantina.modelo.Produto;
import br.ulbra.cantina.repositorio.RepositorioCantina;
import br.ulbra.cantina.repositorio.RepositorioEmMemoria;
import br.ulbra.cantina.servico.PedidoService;
import br.ulbra.cantina.servico.RegraException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class PedidoIntegracaoTest {
    @Test
    @DisplayName("I01 - Compra válida salva o pedido e reduz o estoque no repositório real")
    void compraValidaSalvaPedidoEReduzEstoque() {
        //Arrange
        RepositorioEmMemoria repositorio = new RepositorioEmMemoria();
        PedidoService service = new PedidoService(repositorio);

        //Act
        Pedido pedido = service.criar(1, 2);

        //Assert
        assertEquals(20.0, pedido.getTotal(), 0.001);
        assertEquals(8, repositorio.buscarProduto(1).getEstoque());
        assertEquals(1, repositorio.contarPedidos());
        Pedido buscado = repositorio.buscarPedido(pedido.getId());
        assertEquals(pedido.getId(), buscado.getId());
    }

    @Test
    @DisplayName("I02 - Estoque insuficiente lança 409 sem salvar pedido nem alterar estoque")
    void estoqueInsuficienteLancaErro409() {
        //Arrange
        RepositorioEmMemoria repositorio = new RepositorioEmMemoria();
        PedidoService service = new PedidoService(repositorio);

        //Act
        RegraException erro = assertThrows(RegraException.class, () -> service.criar(3, 3));

        //Assert
        assertEquals(409, erro.getStatus());
        assertEquals(2, repositorio.buscarProduto(3).getEstoque());
        assertEquals(0, repositorio.contarPedidos());
    }
}
