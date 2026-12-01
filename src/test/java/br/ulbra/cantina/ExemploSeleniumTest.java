package br.ulbra.cantina;

import br.ulbra.cantina.apoio.BaseUiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Exemplo de abertura da tela. Nao conta entre os cenarios solicitados. */
class ExemploSeleniumTest extends BaseUiTest {
    @Test
    @DisplayName("Exemplo de ambiente: tela apresenta o titulo CantinaQA")
    void abrirTela() {
        String titulo = espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("titulo"))).getText();
        assertEquals("CantinaQA", titulo);
    }
}
