package br.ulbra.cantina;

import br.ulbra.cantina.apoio.BaseUiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import static org.junit.jupiter.api.Assertions.*;

class PedidoSeleniumTest extends BaseUiTest {

    @Test
    @DisplayName("S01 - Pedido válido exibe subtotal, desconto, total e estoque atualizado")
    void pedidoValidoExibeResultadoNaTela() {
        // Arrange
        espera.until(ExpectedConditions.elementToBeClickable(By.id("btn-pedir")));
        new Select(navegador.findElement(By.id("produto"))).selectByValue("2");

        WebElement quantidade = navegador.findElement(By.id("quantidade"));
        quantidade.clear();
        quantidade.sendKeys("3");
        // Act

        navegador.findElement(By.id("btn-pedir")).click();

        // Assert
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("mensagem-sucesso")));
        assertEquals("60,00", navegador.findElement(By.id("subtotal")).getText());
        assertEquals("6,00", navegador.findElement(By.id("desconto")).getText());
        assertEquals("54,00", navegador.findElement(By.id("total")).getText());
        espera.until(ExpectedConditions.textToBe(By.id("estoque"), "2"));
        assertEquals("2", navegador.findElement(By.id("estoque")).getText());
    }

    @Test
    @DisplayName("S02 - Estoque insuficiente exibe erro e mantém o resultado oculto")
    void estoqueInsuficienteExibeErroNaTela() {
        // Arrange
        espera.until(ExpectedConditions.elementToBeClickable(By.id("btn-pedir")));
        new Select(navegador.findElement(By.id("produto"))).selectByValue("3");

        WebElement quantidade = navegador.findElement(By.id("quantidade"));
        quantidade.clear();
        quantidade.sendKeys("3");
        // Act

        navegador.findElement(By.id("btn-pedir")).click();

        //Assert
        espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("erro")));
        assertEquals("Estoque insuficiente.", navegador.findElement(By.id("erro")).getText());
        assertFalse(navegador.findElement(By.id("resultado")).isDisplayed());
        assertEquals("2", navegador.findElement(By.id("estoque")).getText());
    }
}