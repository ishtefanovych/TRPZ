package com.lab.text_editor.client;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lab.text_editor.dto.BookmarkDto;
import com.lab.text_editor.dto.CreateBookmarkRequest;
import com.lab.text_editor.dto.CreateDocumentRequest;
import com.lab.text_editor.dto.DocumentDto;
import com.lab.text_editor.dto.UpdateContentRequest;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** REST-клієнт: відправляє HTTP-запити на сервер Spring Boot і перетворює JSON у DTO. */
public class ApiClient {
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
    private final String baseUrl;

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    // ---------- документи ----------

    public List<DocumentDto> listDocuments() throws IOException, InterruptedException {
        HttpResponse<String> resp = send(request("/api/documents").GET().build());
        return mapper.readValue(resp.body(), new TypeReference<List<DocumentDto>>() { });
    }

    public DocumentDto getDocument(long id) throws IOException, InterruptedException {
        HttpResponse<String> resp = send(request("/api/documents/" + id).GET().build());
        return mapper.readValue(resp.body(), DocumentDto.class);
    }

    public DocumentDto createDocument(CreateDocumentRequest body) throws IOException, InterruptedException {
        HttpResponse<String> resp = send(request("/api/documents")
                .header("Content-Type", "application/json")
                .POST(json(body)).build());
        return mapper.readValue(resp.body(), DocumentDto.class);
    }

    public DocumentDto updateContent(long id, String content) throws IOException, InterruptedException {
        HttpResponse<String> resp = send(request("/api/documents/" + id + "/content")
                .header("Content-Type", "application/json")
                .PUT(json(new UpdateContentRequest(content))).build());
        return mapper.readValue(resp.body(), DocumentDto.class);
    }

    public void deleteDocument(long id) throws IOException, InterruptedException {
        send(request("/api/documents/" + id).DELETE().build());
    }

    // ---------- закладки ----------

    public List<BookmarkDto> listBookmarks(long documentId) throws IOException, InterruptedException {
        HttpResponse<String> resp = send(request("/api/bookmarks?documentId=" + documentId).GET().build());
        return mapper.readValue(resp.body(), new TypeReference<List<BookmarkDto>>() { });
    }

    public BookmarkDto addBookmark(CreateBookmarkRequest body) throws IOException, InterruptedException {
        HttpResponse<String> resp = send(request("/api/bookmarks")
                .header("Content-Type", "application/json")
                .POST(json(body)).build());
        return mapper.readValue(resp.body(), BookmarkDto.class);
    }

    public void deleteBookmark(long id) throws IOException, InterruptedException {
        send(request("/api/bookmarks/" + id).DELETE().build());
    }

    // ---------- допоміжні методи ----------

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(baseUrl + path)).header("Accept", "application/json");
    }

    private HttpRequest.BodyPublisher json(Object body) throws JsonProcessingException {
        return HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body), StandardCharsets.UTF_8);
    }

    private HttpResponse<String> send(HttpRequest request) throws IOException, InterruptedException {
        HttpResponse<String> resp = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() >= 400) {
            throw new ApiException(resp.statusCode(), errorMessage(resp));
        }
        return resp;
    }

    private String errorMessage(HttpResponse<String> resp) {
        try {
            JsonNode node = mapper.readTree(resp.body());
            if (node.hasNonNull("message")) {
                return node.get("message").asText();
            }
        } catch (Exception ignored) {
            // тіло відповіді не є JSON - використовуємо типове повідомлення
        }
        return "Помилка сервера (HTTP " + resp.statusCode() + ")";
    }
}
