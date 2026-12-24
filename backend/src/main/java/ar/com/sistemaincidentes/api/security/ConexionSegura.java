package ar.com.sistemaincidentes.api.security;

public final class ConexionSegura {
    private ConexionSegura() {}

    public static String validar(String url) {
        if (url == null || !url.startsWith("jdbc:postgresql://")) throw invalida();
        java.net.URI uri;
        try { uri = java.net.URI.create(url.substring(5)); }
        catch (IllegalArgumentException e) { throw invalida(); }
        String host = uri.getHost();
        if (host == null || uri.getUserInfo() != null || uri.getFragment() != null) throw invalida();
        boolean local = "localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host) || "[::1]".equals(host);
        boolean seguro = false;
        var opciones = new java.util.HashSet<String>();
        if (uri.getRawQuery() != null) for (String par : uri.getRawQuery().split("&")) {
            String[] partes = par.split("=", 2);
            if (partes.length != 2 || !opciones.add(partes[0])) throw invalida();
            switch (partes[0]) {
                case "sslmode" -> {
                    seguro = "verify-full".equals(partes[1]);
                    if (!seguro && !local) throw invalida();
                }
                case "ssl" -> {
                    if (!"true".equals(partes[1])) throw invalida();
                    seguro = true;
                }
                case "sslrootcert", "ApplicationName", "connectTimeout", "socketTimeout", "currentSchema", "tcpKeepAlive" -> {}
                default -> throw invalida();
            }
        }
        if (!local && !seguro) throw invalida();
        return url;
    }
    private static IllegalArgumentException invalida() {
        return new IllegalArgumentException("Revisá la URL JDBC y sslmode=verify-full para conexiones remotas.");
    }
}
