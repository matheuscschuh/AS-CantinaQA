package br.ulbra.cantina.servico;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CalculadoraPreco {
    public double calcularTotal(double subtotal) {
        if (!Double.isFinite(subtotal) || subtotal < 0) {
            throw new IllegalArgumentException("Subtotal deve ser um numero nao negativo.");
        }
        BigDecimal valor = BigDecimal.valueOf(subtotal);
        if (valor.compareTo(new BigDecimal("50.00")) >= 0) {
            valor = valor.multiply(new BigDecimal("0.90"));
        }
        return valor.setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
