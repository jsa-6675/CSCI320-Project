import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class AuthService {
    private static final String BASE_URL = "http://localhost:8080";
    private static final ObjectMapper JSON = new ObjectMapper();
    private static Long userId;

    public static Long getUserId() {
        return userId;
    }

    public static boolean login(HttpClient client, String username, String password)
            throws IOException, InterruptedException {
        userId = null;
        String formData = "username=" + URLEncoder.encode(username, StandardCharsets.UTF_8)
                + "&password=" + URLEncoder.encode(password, StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/user/login"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .PUT(HttpRequest.BodyPublishers.ofString(formData))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 401) {
            return false;
        }
        if (response.statusCode() != 200) {
            throw new IOException("Server returned HTTP " + response.statusCode());
        }

        String body = response.body().trim();
        if (body.isEmpty() || body.equals("null")) {
            return false;
        }

        try {
            JsonNode user = JSON.readTree(body);
            JsonNode id = user.get("userId");
            if (id == null || !id.isIntegralNumber() || !id.canConvertToLong()) {
                throw new IOException("Login response did not contain a valid userId");
            }
            userId = id.longValue();
        } catch (JacksonException e) {
            throw new IOException("Login response contained invalid JSON", e);
        }
        return true;
    }

    public static void createUser(HttpClient client, String firstName, String lastName, String username, String email,
            String password) {
        String today = LocalDate.now().toString();
        String json = """
                {
                  "firstName": "%s",
                  "lastName": "%s",
                  "username": "%s",
                  "email": "%s",
                  "userPassword": "%s",
                  "createDate": "%s",
                  "lastAccessDate": "%s"
                }
                """.formatted(firstName, lastName, username, email, password, today, today);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/user"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200 || response.statusCode() == 201) {
                System.out.println("Account created successfully!");
            } else {
                System.out.println(
                        "Could not create account. HTTP " + response.statusCode());
            }
        } catch (IOException e) {
            System.out.println("Request failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
    }
}
