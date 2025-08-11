package com.alura.literalura.service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class ConsumoAPI {

    public String obtenerDatos(String url) {
        try {
            System.out.println("🌐 URL original: " + url);

            // Separar la URL base del query parameter para codificar correctamente
            String urlLimpia;
            if (url.contains("?search=")) {
                String[] partes = url.split("\\?search=", 2);
                String base = partes[0];
                String busqueda = partes[1];

                // Codificar solo el término de búsqueda
                String busquedaCodificada = URLEncoder.encode(busqueda.replace("+", " "), StandardCharsets.UTF_8);
                urlLimpia = base + "?search=" + busquedaCodificada;
            } else {
                urlLimpia = url;
            }

            System.out.println("🔗 URL codificada: " + urlLimpia);

            // Crear URI de forma segura
            URI uri;
            try {
                uri = URI.create(urlLimpia);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Error al construir URI: " + urlLimpia + " - " + e.getMessage());
            }

            // Crear cliente HTTP con configuración robusta
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(30))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .timeout(Duration.ofMinutes(2))
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .header("Accept", "application/json, text/plain, */*")
                    .header("Accept-Language", "en-US,en;q=0.5")
                    // Removido "Connection" porque es un header restringido en Java
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("📡 Código de respuesta HTTP: " + response.statusCode());

            if (response.statusCode() == 200) {
                System.out.println("✅ Respuesta recibida correctamente");
                String json = response.body();

                if (json == null || json.trim().isEmpty()) {
                    throw new RuntimeException("La API devolvió una respuesta vacía");
                }

                System.out.println("📄 Longitud de respuesta: " + json.length() + " caracteres");

                // Mostrar primeros caracteres para debugging
                String preview = json.length() > 100 ? json.substring(0, 100) + "..." : json;
                System.out.println("📋 Preview JSON: " + preview);

                return json;

            } else {
                throw new RuntimeException("Error HTTP " + response.statusCode() + ": " + response.body());
            }

        } catch (java.net.ConnectException e) {
            throw new RuntimeException("No se puede conectar al servidor. Verifica tu conexión a internet o firewall.");
        } catch (java.net.UnknownHostException e) {
            throw new RuntimeException("No se puede resolver gutendx.com. Verifica tu DNS o conexión a internet.");
        } catch (java.net.SocketTimeoutException e) {
            throw new RuntimeException("Tiempo de espera agotado. La conexión es muy lenta o el servidor no responde.");
        } catch (IOException e) {
            String mensaje = e.getMessage() != null ? e.getMessage() : "Error de conexión desconocido";
            throw new RuntimeException("Error de conexión a internet: " + mensaje + ". Tipo: " + e.getClass().getSimpleName());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Conexión interrumpida");
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Error en la URL: " + url + " - Detalle: " + e.getMessage());
        } catch (Exception e) {
            String mensaje = e.getMessage() != null ? e.getMessage() : "Error desconocido";
            throw new RuntimeException("Error inesperado: " + mensaje + " (" + e.getClass().getSimpleName() + ")");
        }
    }
}