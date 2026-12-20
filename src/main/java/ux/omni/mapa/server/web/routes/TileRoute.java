package ux.omni.mapa.server.web.routes;

import com.sun.net.httpserver.HttpServer;
import ux.omni.mapa.core.MPPaths;
import ux.omni.mapa.core.util.LogUtil;

import java.nio.file.Files;
import java.nio.file.Path;

public class TileRoute {

    public static void register(HttpServer server) {
        server.createContext("/tiles", exchange -> {
            String path = exchange.getRequestURI().getPath();

            try {
                String[] parts = path.split("/");



                if (parts.length != 6) {
                    exchange.sendResponseHeaders(400, -1);
                    return;
                }

                if (!parts[2].matches("-?\\d+") ||
                        !parts[3].matches("\\d+") ||
                        !parts[4].matches("-?\\d+") ||
                        !parts[5].matches("-?\\d+\\.png")) {
                    exchange.sendResponseHeaders(400, -1);
                    return;
                }

                int dim = Integer.parseInt(parts[2]);
                int layerId = Integer.parseInt(parts[3]);
                int rx = Integer.parseInt(parts[4]);
                int rz = Integer.parseInt(parts[5].replace(".png", ""));


                if(dim != 0) {
                    exchange.sendResponseHeaders(404, -1);
                    return;
                }


                Path basePath = MPPaths.getWorldMapStoragePath(layerId, dim, true)
                        .toAbsolutePath()
                        .normalize();
                Path tilePath = basePath
                        .resolve("region_" + rx + "_" + rz + ".png")
                        .normalize()
                        .toAbsolutePath();

                if (!tilePath.startsWith(basePath)) {
                    LogUtil.error("Tile path attempted escape: {}", tilePath);
                    exchange.sendResponseHeaders(403, -1);
                    return;
                }

                if (!Files.exists(tilePath)) {
                    exchange.sendResponseHeaders(404, -1);
                    return;
                }

                byte[] bytes = Files.readAllBytes(tilePath);
                exchange.getResponseHeaders().add("Content-Type", "image/png");
                exchange.getResponseHeaders().add("Cache-Control", "public, max-age=86400");
                exchange.sendResponseHeaders(200, bytes.length);
                exchange.getResponseBody().write(bytes);

            } catch (Exception e) {
                exchange.sendResponseHeaders(500, -1);
            } finally {
                exchange.close();
            }
        });
    }
}

