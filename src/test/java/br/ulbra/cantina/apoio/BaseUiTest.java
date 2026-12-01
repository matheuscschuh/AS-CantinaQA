package br.ulbra.cantina.apoio;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Apoio pronto para isolar os dados e fechar o navegador em cada teste. */
@Tag("ui")
public abstract class BaseUiTest {
    protected WebDriver navegador;
    protected WebDriverWait espera;
    protected String baseUrl;

    @BeforeEach
    void prepararNavegador() throws Exception {
        baseUrl = System.getProperty("base.url", "http://127.0.0.1:8080");
        HttpRequest reset = HttpRequest.newBuilder(URI.create(baseUrl + "/api/reset"))
                .timeout(Duration.ofSeconds(10)).POST(HttpRequest.BodyPublishers.noBody()).build();
        HttpResponse<String> resposta = HttpClient.newHttpClient().send(reset, HttpResponse.BodyHandlers.ofString());
        if (resposta.statusCode() != 200) throw new IllegalStateException("Nao foi possivel reiniciar a API.");
        ChromeOptions opcoes = new ChromeOptions();
        if (Boolean.parseBoolean(System.getProperty("headless", "true"))) opcoes.addArguments("--headless=new");
        opcoes.addArguments("--window-size=1280,900");
        navegador = new ChromeDriver(opcoes);
        espera = new WebDriverWait(navegador, Duration.ofSeconds(10));
        navegador.get(baseUrl + "/");
    }
    @AfterEach
    void fecharNavegador() {
        if (navegador != null) navegador.quit();
    }
}
