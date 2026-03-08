import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

public class WorldClock {

    static Map<Integer, String> cities = new HashMap<>();

    public static void main(String[] args) throws IOException {

        cities.put(1, "Africa/Johannesburg");
        cities.put(2, "Africa/Cairo");
        cities.put(3, "America/Toronto");
        cities.put(4, "America/Havana");
        cities.put(5, "Europe/Paris");
        cities.put(6, "Europe/Rome");
        cities.put(7, "Asia/Shanghai");
        cities.put(8, "Asia/Tokyo");
        cities.put(9, "Europe/Moscow");
        cities.put(10, "America/Santiago");

        HttpServer server = HttpServer.create(new InetSocketAddress(55555), 0);
        server.createContext("/", new CityHandler());
        server.setExecutor(null);

        System.out.println("Server running at http://localhost:55555");
        server.start();
    }

    static class CityHandler implements HttpHandler {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        @Override
        public void handle(HttpExchange exchange) throws IOException {

            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            String clientIP = exchange.getRemoteAddress().getAddress().toString();
            String version = exchange.getProtocol(); 
            String userAgent = exchange.getRequestHeaders()
                           .getFirst("User-Agent");
            int statusCode = 200;

            StringBuilder html = new StringBuilder();
            html.append("""
                    <!DOCTYPE html>
                    <html>
                    <head>
                    <meta http-equiv="refresh" content="1">
                    <style>
                        body{
                            font-family: Arial;
                            background:#0f172a;
                            color:white;
                            text-align:center;
                            padding:40px;
                        }
                        a{
                            display:block;
                            margin:8px;
                            padding:10px;
                            width:200px;
                            margin-left:auto;
                            margin-right:auto;
                            background:#1e40af;
                            color:white;
                            text-decoration:none;
                            border-radius:6px;
                        }
                        a:hover{ background:#3b82f6; }
                        .card{
                            background:#1e293b;
                            padding:20px;
                            border-radius:10px;
                            width:350px;
                            margin:auto;
                        }
                        .time{
                            font-size:28px;
                            margin:10px;
                            color:#60a5fa;
                        }
                    </style>
                    </head>
                    <body>
                    """);

            if (path.equals("/")) {
                html.append("<div class='card'>");
                html.append("<h2>Select a City</h2>");

                for (Map.Entry<Integer, String> entry : cities.entrySet()) {
                    String cityName = entry.getValue().split("/")[1];
                    html.append("<a href='/" + entry.getKey() + "'>" + cityName + "</a>");
                }

                html.append("</div>");
            } else {
                try {
                    int id = Integer.parseInt(path.substring(1));
                    if (!cities.containsKey(id)) {
                        statusCode = 404;
                        html.append("<h2>404 - City Not Found</h2>");
                    } else {
                        String zone = cities.get(id);
                        String cityName = zone.split("/")[1];

                        html.append("<div class='card'>");
                        html.append("<h2>" + cityName + "</h2>");
                        html.append("<div class='time'>" + getTime(zone) + "</div>");

                        html.append("<h3>South Africa</h3>");
                        html.append("<div class='time'>" + getTime("Africa/Johannesburg") + "</div>");

                        html.append("<br><h3>Other Cities</h3>");
                        for (Map.Entry<Integer, String> entry : cities.entrySet()) {
                            if (entry.getKey() != id) {
                                String name = entry.getValue().split("/")[1];
                                html.append("<a href='/" + entry.getKey() + "'>" + name + "</a>");
                            }
                        }

                        html.append("<br><a href='/'>Back</a>");
                        html.append("</div>");
                    }
                } catch (NumberFormatException e) {
                    statusCode = 404;
                    html.append("<h2>404 - Invalid Path</h2>");
                }
            }

            html.append("<footer><p>&copy; 2026 Zelamene_Tafadzwa</p></footer>");
            html.append("</body></html>");

            byte[] response = html.toString().getBytes();
            exchange.getResponseHeaders().add("Content-Type", "text/html");
            exchange.sendResponseHeaders(statusCode, response.length);

            OutputStream os = exchange.getResponseBody();
            os.write(response);
            os.close();

            logRequest(method, path, statusCode, clientIP,version,userAgent);
        }

        private String getTime(String zone) {
            ZonedDateTime time = ZonedDateTime.now(ZoneId.of(zone));
            return time.format(formatter);
        }
    }

    static private void logRequest(String method, String path, int status, String ip,String version,String userAgent) {
        try (FileWriter log = new FileWriter("server.log", true)) {
            log.write(LocalDateTime.now() + " | " +
          ip + " | " + method + " " + path + " | " +
          version + " | " + status + " | " +
          userAgent + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}