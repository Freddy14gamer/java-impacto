package dev.freddy.cita;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.concurrent.Executors;
import java.io.IOException;

public class Cita {
    static HttpServer server(Index index,int port) throws IOException {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1",port),16);
        server.createContext("/evidence", exchange -> {
            try (exchange) {
                if (!exchange.getRequestURI().getPath().equals("/evidence")) {
                    exchange.sendResponseHeaders(404,-1);
                    return;
                }
                if (!exchange.getRequestMethod().equals("POST")) {
                    exchange.getResponseHeaders().set("Allow","POST");
                    exchange.sendResponseHeaders(405,-1);
                    return;
                }
                byte[] request = exchange.getRequestBody().readNBytes(8193);
                if (request.length > 8192) { exchange.sendResponseHeaders(413,-1); return; }
                var query = new String(request,StandardCharsets.UTF_8);
                if (query.isBlank()) { exchange.sendResponseHeaders(400,-1); return; }
                byte[] response = index.report(query).getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type","text/plain; charset=utf-8");
                exchange.getResponseHeaders().set("Cache-Control","no-store");
                exchange.sendResponseHeaders(200,response.length);
                exchange.getResponseBody().write(response);
            }
        });
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.start();
        return server;
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) throw new IllegalArgumentException("manual.tsv \"afirmación\" o --server");
        var index = new Index(Files.readAllLines(Path.of(args[0])));
        if (args[1].equals("--server")) {
            server(index,8094);
            System.out.println("POST http://127.0.0.1:8094/evidence");
        } else System.out.println(index.report(args[1]));
    }
}
