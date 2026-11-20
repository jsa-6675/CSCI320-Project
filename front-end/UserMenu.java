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

    public static void users(Scanner scanner) {
        while (!Thread.currentThread().isInterrupted()) {
            System.out.println("\n=== Users ===");
            System.out.println("1. Search users by email");
            System.out.println("2. Follow a user");
            System.out.println("3. Unfollow a user");
            System.out.println("4. User profile");
            System.out.println("5. Back");

            switch (scanner.nextLine().trim()) {
                case "1":
                    searchUsersByEmail(scanner);
                    break;
                case "2":
                    followUsers(scanner);
                    break;
                case "3":
                    unfollowUser(scanner);
                    break;
                case "4":
                    viewUserProfile(scanner);
                    break;
                case "5":
                    return;
                default:
                    System.out.println("Please choose an option from the list.");
            }
        }
    }

    public static void searchUsersByEmail(Scanner scanner) {
        System.out.println("Enter user's email:");
        String email = scanner.nextLine().trim();
        if (email.isEmpty()) {
            System.out.println("Please enter an email address.");
            return;
        }

        String encodedEmail = URLEncoder.encode(email, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/user/search?name=" + encodedEmail))
                .GET()
                .build();

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.out.println("User search failed. HTTP " + response.statusCode());
                return;
            }

            JsonNode users = JSON.readTree(response.body());
            if (users == null || !users.isArray()) {
                System.out.println("The server did not return a list of users.");
                return;
            }
            if (users.isEmpty()) {
                System.out.println("No users matched that email.");
                return;
            }

            System.out.println("\n=== User search results ===");
            for (int i = 0; i < users.size(); i++) {
                JsonNode user = users.get(i);
                String firstName = user.path("firstName").asString();
                String lastName = user.path("lastName").asString();
                String fullName = (firstName + " " + lastName).trim();

                System.out.println((i + 1) + ". " + user.path("username").asString("Unknown user"));
                if (!fullName.isEmpty()) {
                    System.out.println("   Name: " + fullName);
                }
                System.out.println("   Email: " + user.path("email").asString("Unknown"));
            }
        } catch (JacksonException e) {
            System.out.println("Could not read the user search response.");
        } catch (IOException e) {
            System.out.println("User search request failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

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

    public static void unfollowUser(Scanner scanner) {
        if (AuthService.getUserId() == null) {
            System.out.println("Please log in before unfollowing a user.");
            return;
        }

        System.out.println("Enter the email of the user to unfollow:");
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
                System.out.println("You cannot unfollow yourself.");
                return;
            }

            HttpRequest unfollowRequest = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/user/user/delete/" + followedId + "/" + AuthService.getUserId()))
                    .DELETE()
                    .build();
            HttpResponse<String> unfollowResponse = client.send(
                    unfollowRequest, HttpResponse.BodyHandlers.ofString());

            if (unfollowResponse.statusCode() == 200 || unfollowResponse.statusCode() == 204) {
                String username = user.path("username").asString(email);
                System.out.println("You unfollowed " + username + ".");
            } else {
                System.out.println("Could not unfollow user. HTTP " + unfollowResponse.statusCode());
            }
        } catch (JacksonException e) {
            System.out.println("Could not read the user response.");
        } catch (IOException e) {
            System.out.println("Unfollow user request failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static int getNumberOfPlaylists(long userId){
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/user/playlist/" + userId))
                .GET()
                .build();

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.out.println("Could not retrieve playlists. HTTP " + response.statusCode());
                return -1;
            }

            JsonNode playlists = JSON.readTree(response.body());
            return playlists.size();
        } catch (JacksonException e) {
            System.out.println("Could not read the playlists response.");
        } catch (IOException e) {
            System.out.println("Get playlists request failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return -1;
    }

    public static int getNumberOfFollowers(long userId){
        HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/user/followers/" + userId))
                    .GET()
                    .build();

        try {
            HttpClient client =  HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if(response.statusCode() != 200){
                System.out.println("Could not retrieve followers. HTTP " + response.statusCode());
                return -1;
            } 
              JsonNode followers = JSON.readTree(response.body());
              return followers.intValue();
        } catch (JacksonException e) {
            System.out.println("Could not read the followers response.");
        } catch (IOException e) {
            System.out.println("Get followers request failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return -1;
    }

    public static int getNumberOfFollowing(long userId){
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/user/follows/" + userId))
                .GET()
                .build();
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if(response.statusCode() != 200){
                System.out.println("Could not retrieve following. HTTP " + response.statusCode());
                return -1;
            } 
            JsonNode following = JSON.readTree(response.body());
            return following.intValue();
        } catch (JacksonException e) {
            System.out.println("Could not read the following response.");
        } catch (IOException e) {
            System.out.println("Get following request failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return -1;
    }
    public static void viewUserProfile(Scanner scanner){
        if(AuthService.getUserId() == null) {
            System.out.println("Please log in to view your profile.");
            return;
        }
        System.out.println("=== User Profile ===");
        System.out.println("Number of Playlists: " + getNumberOfPlaylists(AuthService.getUserId()));
        System.out.println("Number of Followers: " + getNumberOfFollowers(AuthService.getUserId()));
        System.out.println("Number of Following: " + getNumberOfFollowing(AuthService.getUserId()));
    }
}
