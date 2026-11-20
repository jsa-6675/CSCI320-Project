import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class RecMenu {
    
    private static final String BASE_URL = "http://localhost:8080";
    private static final ObjectMapper JSON = new ObjectMapper();

    public static void recMenu(Scanner scanner){
        System.out.println("\n=== Recommendations Menu ===");
        System.out.println("1. Get Your Top 10 Artists");
        System.out.println("2. Get Top 50 most popular songs");
        System.out.println("3. Get Top 50 Songs from people you follow");
        System.out.println("4. Top 5 Genres of the month");
        System.out.println("5. Personalized Song Recommendations");
        System.out.println("0. Back");

        String choice = scanner.nextLine();
        switch (choice) {
            case "1":
                getTopArtists();
                break;
            case "2":
                getTopSongs();
                break;
            case "3":
                getTop50SongsOfFollowers();
                break;
            case "4":
                getTopGenres();
                break;
            case "5":
                getSongRecommendations();
                break;
            case "0":
                return;
            default:
                System.out.println("Please choose an option from the list.");
        }
    }

    public static void getTopArtists() {
        Long userId = AuthService.getUserId();
        if (userId == null) {
            System.out.println("Please log in to view your top artists.");
            return;
        }
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/user/top-artists/" + userId))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.out.println("Error: Server returned HTTP " + response.statusCode());
                return;
            }

            String body = response.body().trim();
            if (body.isEmpty() || body.equals("null")) {
                System.out.println("No top artists found.");
                return;
            }

            JsonNode artists = JSON.readTree(body);
            if (artists == null || !artists.isArray()) {
                System.out.println("The server did not return a list of artists.");
                return;
            }
            if (artists.isEmpty()) {
                System.out.println("No top artists found.");
                return;
            }
            System.out.println("\nTop 10 Artists:");
            int i = 1;
            for (JsonNode artist : artists) {
                System.out.println(i + ". "+ artist.path("artistName").asString("Unknown artist"));
                i++;
            }
        } catch (JacksonException e) {
            System.out.println("Could not read the top artists response.");
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void getTopSongs() {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/song/popular"))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.out.println("Error: Server returned HTTP " + response.statusCode());
                return;
            }

            String body = response.body().trim();
            if (body.isEmpty() || body.equals("null")) {
                System.out.println("No top songs found.");
                return;
            }

            JsonNode songs = JSON.readTree(body);
            if (songs == null || !songs.isArray()) {
                System.out.println("The server did not return a list of songs.");
                return;
            }
            if (songs.isEmpty()) {
                System.out.println("No top songs found.");
                return;
            }
            System.out.println("\nTop 50 Songs:");
            int i = 1;
            for (JsonNode song : songs) {
                System.out.println(i + ". " + song.path("songName").asString("Unknown song"));
                i++;
            }
        } catch (JacksonException e) {
            System.out.println("Could not read the top songs response.");
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void getTopGenres() {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/genre/popular"))
                .GET()
                .build();
        try{
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.out.println("Error: Server returned HTTP " + response.statusCode());
                return;
            }

            String body = response.body().trim();
            if (body.isEmpty() || body.equals("null")) {
                System.out.println("No top genres found.");
                return;
            }

            JsonNode genres = JSON.readTree(body);
            if (genres == null || !genres.isArray()) {
                System.out.println("The server did not return a list of genres.");
                return;
            }
            if (genres.isEmpty()) {
                System.out.println("No top genres found.");
                return;
            }
            System.out.println("\nTop 5 Genres:");
            int i = 1;
            for (JsonNode genre : genres) {
                System.out.println(i + ". " + genre.path("genreName").asString("Unknown genre"));
                i++;
            }
        } catch (JacksonException e) {
            System.out.println("Could not read the top genres response.");
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void getSongRecommendations() {
        Long userId = AuthService.getUserId();
        if (userId == null) {
            System.out.println("Please log in to view your song recommendations.");
            return;
        }
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/user/recomended/" + userId))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.out.println("Error: Server returned HTTP " + response.statusCode());
                return;
            }

            String body = response.body().trim();
            if (body.isEmpty() || body.equals("null")) {
                System.out.println("No song recommendations found.");
                return;
            }

            JsonNode songs = JSON.readTree(body);
            if (songs == null || !songs.isArray()) {
                System.out.println("The server did not return a list of songs.");
                return;
            }
            if (songs.isEmpty()) {
                System.out.println("No song recommendations found.");
                return;
            }
            System.out.println("\nSong Recommendations:");
            for (JsonNode song : songs) {
                System.out.println(song.path("songName").asString("Unknown song"));
            }
        } catch (JacksonException e) {
            System.out.println("Could not read the song recommendations response.");
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

    }

    public static void getTop50SongsOfFollowers() {
        Long userId = AuthService.getUserId();
        if (userId == null) {
            System.out.println("Please log in to view your top songs of followers.");
            return;
        }
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/user/top-follower-songs/" + userId))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.out.println("Error: Server returned HTTP " + response.statusCode());
                return;
            }

            String body = response.body().trim();
            if (body.isEmpty() || body.equals("null")) {
                System.out.println("No top songs of followers found.");
                return;
            }

            JsonNode songs = JSON.readTree(body);
            if (songs == null || !songs.isArray()) {
                System.out.println("The server did not return a list of songs.");
                return;
            }
            if (songs.isEmpty()) {
                System.out.println("No top songs of followers found.");
                return;
            }
            System.out.println("\nTop 50 Songs of Followers:");
            int i = 1;
            for (JsonNode song : songs) {
                System.out.println(i + ". " + song.path("songName").asString("Unknown song"));
                i++;
            }
        } catch (JacksonException e) {
            System.out.println("Could not read the top songs of followers response.");
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}
