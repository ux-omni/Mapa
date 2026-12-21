package ux.omni.mapa.core;

public final class ServerIdentity {
    private ServerIdentity() {
    }

    public static String format(String host, int port) {
        if (host == null) {
            return null;
        }

        String trimmed = host.trim();
        if (trimmed.isEmpty() || port <= 0) {
            return null;
        }

        return String.format("%s-%d", trimmed, port);
    }

    public static boolean isUsable(String identity) {
        return identity != null && !identity.isEmpty();
    }
}
