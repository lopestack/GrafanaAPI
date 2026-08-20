package net.lopestack.grafana;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public final class MetricsServer {

    private final GrafanaAPI plugin;
    private final MetricsCollector collector;
    private final String host;
    private final int port;
    private final String path;
    private final String bearerToken;

    private HttpServer server;

    public MetricsServer(
            GrafanaAPI plugin,
            MetricsCollector collector,
            String host,
            int port,
            String path,
            String bearerToken
    ) {
        this.plugin = plugin;
        this.collector = collector;
        this.host = host;
        this.port = port;
        this.path = path.startsWith("/") ? path : "/" + path;
        this.bearerToken = bearerToken == null ? "" : bearerToken.trim();
    }

    public void start() {
        try {
            server = HttpServer.create(new InetSocketAddress(host, port), 0);
            server.createContext(path, this::handleMetrics);
            server.createContext("/health", this::handleHealth);
            server.setExecutor(null);
            server.start();

            plugin.getLogger().info("Metrics endpoint: http://" + host + ":" + port + path);
        } catch (IOException exception) {
            plugin.getLogger().severe("Could not start HTTP metrics server: " + exception.getMessage());
        }
    }

    private void handleMetrics(HttpExchange exchange) throws IOException {
        if (!authorized(exchange)) {
            exchange.getResponseHeaders().set("WWW-Authenticate", "Bearer");
            send(exchange, 401, "Unauthorized\n");
            return;
        }

        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 405, "Method Not Allowed\n");
            return;
        }

        String body = PrometheusFormatter.format(
                plugin.getConfig().getString("server.name", "spigot"),
                collector.getSnapshot()
        );

        exchange.getResponseHeaders().set("Content-Type", "text/plain; version=0.0.4; charset=utf-8");
        send(exchange, 200, body);
    }

    private void handleHealth(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 405, "Method Not Allowed\n");
            return;
        }

        send(exchange, 200, "UP\n");
    }

    private boolean authorized(HttpExchange exchange) {
        if (bearerToken.isEmpty()) {
            return true;
        }

        String authorization = exchange.getRequestHeaders().getFirst("Authorization");
        return authorization != null
                && authorization.equals("Bearer " + bearerToken);
    }

    private void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }
}
