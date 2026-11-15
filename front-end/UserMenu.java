import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class UserMenu {
    private static final String BASE_URL = "http://localhost:8080";
    private static final ObjectMapper JSON = new ObjectMapper();

    public static void followUsers(Scanner scanner){
        if (AuthService.getUserId() == null) {
            System.out.println("Please log in before following a user.");
            return;
        }

        System.out.println("Enter a user email to follow:");
        String email = scanner.nextLine().trim();
        if (email.isEmpty()) {
            System.out.println("Please enter an email address.");
            return;
        }

        String encodedEmail = URLEncoder.encode(email, StandardCharsets.UTF_8).replace("+", "%20");
        HttpRequest findUserRequest = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/user/email/" + encodedEmail))
                .GET()
                .build();

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> findUserResponse = client.send(
                    findUserRequest, HttpResponse.BodyHandlers.ofString());

            if (findUserResponse.statusCode() == 404
                    || findUserResponse.body().isBlank()
                    || findUserResponse.body().trim().equals("null")) {
                System.out.println("No user was found with that email.");
                return;
            }
            if (findUserResponse.statusCode() != 200) {
                System.out.println("Could not find user. HTTP " + findUserResponse.statusCode());
                return;
            }

            JsonNode user = JSON.readTree(findUserResponse.body());
            JsonNode followedIdNode = user.get("userId");
            if (followedIdNode == null || !followedIdNode.canConvertToLong()) {
                System.out.println("The server returned an invalid user.");
                return;
            }

            long followedId = followedIdNode.longValue();
            if (followedId == AuthService.getUserId()) {
                System.out.println("You cannot follow yourself.");
                return;
            }

            HttpRequest followRequest = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/user/user/add/" + followedId + "/" + AuthService.getUserId()))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();
            HttpResponse<String> followResponse = client.send(
                    followRequest, HttpResponse.BodyHandlers.ofString());

            if (followResponse.statusCode() == 200 || followResponse.statusCode() == 201) {
                String username = user.path("username").asString(email);
                System.out.println("You are now following " + username + ".");
            } else {
                System.out.println("Could not follow user. HTTP " + followResponse.statusCode());
            }
        } catch (JacksonException e) {
            System.out.println("Could not read the user response.");
        } catch (IOException e) {
            System.out.println("Follow user request failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
