package br.ulbra.cantina;

import br.ulbra.cantina.modelo.Produto;
import br.ulbra.cantina.repositorio.RepositorioCantina;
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

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    RepositorioCantina repositorio;

    PedidoService service;

    @BeforeEach
    void setUp() {
        service = new PedidoService(repositorio);
    }

    @Test
    @DisplayName("U02 - Quantidade 0 lança exceção 400 e não chama o repositório")
    void quantidadeZeroLancaErro400() {
        //Act
        RegraException erro = assertThrows(RegraException.class, () -> service.criar(1, 0));

        //Assert
        assertEquals(400, erro.getStatus());

        //Verify
        verifyNoInteractions(repositorio);
    }

    @Test
    @DisplayName("U03 - Produto inexistente lança exceção 404 e não salva nem altera estoque")
    void produtoInexistenteLancaErro404() {
        //Arrange
        when(repositorio.buscarProduto(999L)).thenReturn(null);

        //Act
        RegraException erro = assertThrows(RegraException.class, () -> service.criar(999L, 5));

        //Assert
        assertEquals(404, erro.getStatus());

        //Verify
        verify(repositorio, never()).salvarPedido(anyLong(), anyInt(), anyDouble(), anyDouble(), anyDouble());
        verify(repositorio, never()).atualizarEstoque(anyLong(), anyInt());
    }

    @Test
    @DisplayName("U04 - Compra válida calcula desconto, salva o pedido e atualiza o estoque")
    void compraValidaCalculaSalvaEAtualizaEstoque() {
        //Arrange
        when(repositorio.buscarProduto(2L)).thenReturn(new Produto(2, "Sanduiche", 20.0, 5));

        //Act
        service.criar(2, 3);

        //Verify
        verify(repositorio, times(1)).salvarPedido(2, 3, 60.0, 6.0, 54.0);
        verify(repositorio, times(1)).atualizarEstoque(2, 2);
    }
}