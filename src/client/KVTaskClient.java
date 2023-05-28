package client;

import utils.Formatter;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import java.net.http.HttpClient;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class KVTaskClient {
    private static final Charset DEFAULT_CHARSET = StandardCharsets.UTF_8;
    public static final int PORT = 8078;
    private final String url;
    private String token;

    public KVTaskClient() {

        url = "http://localhost:" + PORT;
        token = registerApiToken(url);
        Formatter.createGson();

    }

    private String registerApiToken(String url) {

        HttpClient client = HttpClient.newHttpClient();
        URI uri = URI.create(url + "/register");
        HttpRequest request = HttpRequest.newBuilder()
                .GET()
                .uri(uri)
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            token = response.body();
        } catch (InterruptedException | IOException e) {
            System.out.println("Регистрация API токена закончилась неудачно. Причина:" + e.getMessage());
        }

        System.out.print("Получен следующий токен:" + token);
        return token;
    }

    public void save(String key, String value) {

        HttpClient client = HttpClient.newHttpClient();

        URI uri = URI.create(url + "/save/" + key + "?API_TOKEN=" + token);

        HttpRequest.BodyPublisher body = HttpRequest.BodyPublishers.ofString(value, DEFAULT_CHARSET);

        HttpRequest request = HttpRequest.newBuilder()
                .POST(body)
                .uri(uri)
                .build();

        try {
            client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException | IOException e) {
            System.out.println("Сохранение закончилось неудачно. Причина:" + e.getMessage());
        }
    }

    public String load(String key) {
        HttpClient client = HttpClient.newHttpClient();
        URI uri = URI.create(url + "/load/" + key + "?API_TOKEN=" + token);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .GET()
                .build();

        HttpResponse<String> response = null;

        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (InterruptedException | IOException e) {
            System.out.println("Загрузка закончилась неудачно. Причина:" + e.getMessage());
        }

        return response != null ? response.body() : "Unloading of objects is not required";
    }
}
