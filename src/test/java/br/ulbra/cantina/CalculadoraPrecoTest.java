package br.ulbra.cantina;

import br.ulbra.cantina.servico.CalculadoraPreco;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CalculadoraPrecoTest {
    @ParameterizedTest
    @CsvSource({
            "49.99, 49.99",
            "50, 45",
            "50.01, 45.01",
            "100, 90"
    })
    @DisplayName("U01 - Calcula o total aplicando 10% de desconto a partir de R$ 50,00")
    void calcularTotalComDescontoAPartirDe50(double subtotal, double totalEsperado) {
        // Arrange
        CalculadoraPreco calculadora = new CalculadoraPreco();

        // Act
        double total = calculadora.calcularTotal(subtotal);

        // Assert
        assertEquals(totalEsperado, total, 0.001);
    }
}
