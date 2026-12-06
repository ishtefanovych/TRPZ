package com.lab.text_editor.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lab.text_editor.dto.*;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

public class ApiClient {
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final ObjectMapper mapper = new ObjectMapper()
            .findAndRegisterModules()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    private final String baseUrl;

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }


    public List<DocumentDto> listDocuments() {
        return read(exchange("GET", "/api/documents", null), new TypeReference<>() {});
    }

    public DocumentDto createDocument(String name, String filePath) {
        return read(exchange("POST", "/api/documents", new DocumentCreateRequest(name, filePath)),
                new TypeReference<>() {});
    }

    public DocumentDto getDocument(long id) {
        return read(exchange("GET", "/api/documents/" + id, null), new TypeReference<>() {});
    }

    public DocumentDto saveContent(long id, String content) {
        return read(exchange("PUT", "/api/documents/" + id + "/content", new DocumentContentRequest(content)),
                new TypeReference<>() {});
    }

    public ReplaceResponse replaceAll(long id, String find, String replacement) {
        return read(exchange("POST", "/api/documents/" + id + "/replace", new ReplaceRequest(find, replacement)),
                new TypeReference<>() {});
    }

    public void deleteDocument(long id) {
        exchange("DELETE", "/api/documents/" + id, null);
    }


    public List<BookmarkDto> listBookmarks(long documentId) {
        return read(exchange("GET", "/api/documents/" + documentId + "/bookmarks", null),
                new TypeReference<>() {});
    }

    public BookmarkDto addBookmark(long documentId, int lineNumber, String label) {
        return read(exchange("POST", "/api/documents/" + documentId + "/bookmarks",
                new BookmarkCreateRequest(lineNumber, label)), new TypeReference<>() {});
    }

    public void deleteBookmark(long id) {
        exchange("DELETE", "/api/bookmarks/" + id, null);
    }


    private HttpResponse<String> exchange(String method, String path, Object body) {
        HttpRequest.BodyPublisher publisher;
        try {
            publisher = body == null
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body), StandardCharsets.UTF_8);
        } catch (JsonProcessingException e) {
            throw new ApiException("Не вдалося сформувати запит: " + e.getOriginalMessage());
        }

        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .header("Content-Type", "application/json; charset=UTF-8")
                .method(method, publisher)
                .build();
        try {
            HttpResponse<String> response = http.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() >= 400) {
                throw new ApiException(errorMessage(response));
            }
            return response;
        } catch (IOException e) {
            throw new ApiException("Сервер недоступний (" + baseUrl + "). Запущено TextEditorApplication?");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("Запит перервано");
        }
    }

    private <T> T read(HttpResponse<String> response, TypeReference<T> type) {
        try {
            return mapper.readValue(response.body(), type);
        } catch (JsonProcessingException e) {
            throw new ApiException("Некоректна відповідь сервера");
        }
    }

    private String errorMessage(HttpResponse<String> response) {
        try {
            JsonNode node = mapper.readTree(response.body());
            if (node != null && node.hasNonNull("message") && !node.get("message").asText().isBlank()) {
                return node.get("message").asText();
            }
        } catch (IOException ignored) {
            // тіло не є JSON — повертаємо загальне повідомлення
        }
        return "Помилка сервера (HTTP " + response.statusCode() + ")";
    }
}
