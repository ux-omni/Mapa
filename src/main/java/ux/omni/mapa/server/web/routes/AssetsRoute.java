package ux.omni.mapa.server.web.routes;

import com.sun.net.httpserver.HttpServer;
import ux.omni.mapa.server.web.IOUtil;

import java.io.InputStream;

public class AssetsRoute {


    public static void register(HttpServer server) {
        registerStaticFile(server, "/map.css", "text/css", "/assets/mapa/www/map.css");
        registerStaticFile(server, "/map.js", "application/javascript", "/assets/mapa/www/map.js");
    }


    private static void registerStaticFile(HttpServer server, String route, String contentType, String resourcePath) {
        server.createContext(route, exchange -> {
            try {
                byte[] bytes;
                try (InputStream stream = AssetsRoute.class.getResourceAsStream(resourcePath)) {
                    if (stream == null) {
                        exchange.sendResponseHeaders(404, -1);
                        return;
                    }
                    bytes = IOUtil.readAll(stream);
                }

                exchange.getResponseHeaders().add("Content-Type", contentType);
                exchange.sendResponseHeaders(200, bytes.length);
                exchange.getResponseBody().write(bytes);
            } catch (Exception e) {
                try { exchange.sendResponseHeaders(500, -1); } catch (Exception ignored) {}
            } finally {
                exchange.close();
            }
        });
    }

}
