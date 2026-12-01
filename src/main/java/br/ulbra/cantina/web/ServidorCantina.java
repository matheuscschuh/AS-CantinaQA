package br.ulbra.cantina.web;

import br.ulbra.cantina.modelo.Pedido;
import br.ulbra.cantina.repositorio.RepositorioEmMemoria;
import br.ulbra.cantina.servico.PedidoService;
import br.ulbra.cantina.servico.RegraException;
import com.google.gson.*;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Infraestrutura pronta. Na AS, os alunos escrevem os testes, nao o servidor. */
public class ServidorCantina implements AutoCloseable {
    private final Gson gson = new Gson();
    private final RepositorioEmMemoria repositorio = new RepositorioEmMemoria();
    private final PedidoService servico = new PedidoService(repositorio);
    private final HttpServer servidor;
    private final ExecutorService executor = Executors.newCachedThreadPool();

    public ServidorCantina(int porta) throws IOException {
        servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", porta), 0);
        servidor.createContext("/", this::atender);
        servidor.setExecutor(executor);
    }
    public void iniciar() { servidor.start(); }
    public int getPorta() { return servidor.getAddress().getPort(); }
    public void close() { servidor.stop(0); executor.shutdownNow(); }

    private void atender(HttpExchange req) throws IOException {
        try {
            String caminho = req.getRequestURI().getPath();
            String metodo = req.getRequestMethod();
            if (caminho.equals("/api/health") && metodo.equals("GET")) {
                json(req, 200, Map.of("status", "UP"));
            } else if (caminho.equals("/api/produtos") && metodo.equals("GET")) {
                json(req, 200, repositorio.listarProdutos());
            } else if (caminho.equals("/api/reset") && metodo.equals("POST")) {
                synchronized (servico) { repositorio.reiniciar(); }
                json(req, 200, Map.of("mensagem", "Dados reiniciados."));
            } else if (caminho.equals("/api/pedidos") && metodo.equals("POST")) {
                JsonElement corpo;
                try { corpo = JsonParser.parseString(new String(req.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)); }
                catch (JsonParseException e) { throw new RegraException(400, "JSON invalido."); }
                if (!corpo.isJsonObject()) throw new RegraException(400, "Envie um objeto JSON.");
                long produtoId = inteiro(corpo.getAsJsonObject(), "produtoId");
                long quantidade = inteiro(corpo.getAsJsonObject(), "quantidade");
                if (quantidade < 1 || quantidade > 10) throw new RegraException(400, "Quantidade deve estar entre 1 e 10.");
                Pedido pedido = servico.criar(produtoId, (int) quantidade);
                req.getResponseHeaders().set("Location", "/api/pedidos/" + pedido.getId());
                json(req, 201, pedido);
            } else if (caminho.matches("/api/pedidos/[0-9]+") && metodo.equals("GET")) {
                long id;
                try { id = Long.parseLong(caminho.substring("/api/pedidos/".length())); }
                catch (NumberFormatException e) { throw new RegraException(404, "Pedido nao encontrado."); }
                Pedido pedido = repositorio.buscarPedido(id);
                if (pedido == null) throw new RegraException(404, "Pedido nao encontrado.");
                json(req, 200, pedido);
            } else if (caminho.startsWith("/api/")) {
                json(req, 404, Map.of("mensagem", "Rota nao encontrada."));
            } else if (metodo.equals("GET") && caminho.equals("/")) {
                recurso(req, "/web/index.html", "text/html; charset=utf-8");
            } else if (metodo.equals("GET") && caminho.equals("/app.js")) {
                recurso(req, "/web/app.js", "application/javascript; charset=utf-8");
            } else if (metodo.equals("GET") && caminho.equals("/style.css")) {
                recurso(req, "/web/style.css", "text/css; charset=utf-8");
            } else {
                json(req, 404, Map.of("mensagem", "Pagina nao encontrada."));
            }
        } catch (RegraException e) {
            json(req, e.getStatus(), Map.of("mensagem", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            json(req, 500, Map.of("mensagem", "Erro interno."));
        } finally { req.close(); }
    }

    private long inteiro(JsonObject objeto, String campo) {
        JsonElement valor = objeto.get(campo);
        if (valor == null || !valor.isJsonPrimitive() || !valor.getAsJsonPrimitive().isNumber()) {
            throw new RegraException(400, "Campo " + campo + " deve ser um numero inteiro.");
        }
        try { return valor.getAsBigDecimal().longValueExact(); }
        catch (ArithmeticException | NumberFormatException e) {
            throw new RegraException(400, "Campo " + campo + " deve ser um numero inteiro.");
        }
    }
    private void json(HttpExchange req, int status, Object corpo) throws IOException {
        enviar(req, status, "application/json; charset=utf-8", gson.toJson(corpo).getBytes(StandardCharsets.UTF_8));
    }
    private void recurso(HttpExchange req, String arquivo, String tipo) throws IOException {
        try (InputStream recurso = getClass().getResourceAsStream(arquivo)) {
            if (recurso == null) { json(req, 404, Map.of("mensagem", "Arquivo nao encontrado.")); return; }
            enviar(req, 200, tipo, recurso.readAllBytes());
        }
    }
    private void enviar(HttpExchange req, int status, String tipo, byte[] corpo) throws IOException {
        req.getResponseHeaders().set("Content-Type", tipo);
        req.getResponseHeaders().set("Cache-Control", "no-store");
        req.sendResponseHeaders(status, corpo.length);
        req.getResponseBody().write(corpo);
    }
}
