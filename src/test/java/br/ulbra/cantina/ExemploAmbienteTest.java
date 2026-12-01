package br.ulbra.cantina;

import br.ulbra.cantina.servico.CalculadoraPreco;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Exemplo de configuracao. Nao conta entre os testes da entrega. */
class ExemploAmbienteTest {
    @Test
    @DisplayName("Exemplo de ambiente: subtotal zero resulta em total zero")
    void subtotalZero() {
        CalculadoraPreco calculadora = new CalculadoraPreco();
        double total = calculadora.calcularTotal(0);
        assertEquals(0.00, total, 0.001);
    }
}
