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

public class SearchMenu {
    private static final String BASE_URL = "http://localhost:8080";
    private static final ObjectMapper JSON = new ObjectMapper();

    public static void displaySearch(HttpClient client, Scanner in){

        String searchType;
        String searchInfo;
        System.out.println("Search by?\n1.Song\n2.Artist\n3.Album\n4.Genre\n Else.Back");
        String input = in.nextLine().trim();
        switch (input) {
            case "1":
                searchType = "song";
                System.out.print("Enter Song name: ");
                break;
            case "2":
                searchType = "artist";
                System.out.print("Enter Artist name: ");
                break;
            case "3":
                searchType = "album";
                System.out.print("Enter Album name: ");
                break;
            case "4":
                searchType = "genre";
                System.out.print("Enter Genre name: ");
                break;
            default:
                return;
        }

        searchInfo = in.nextLine().trim();
        if (searchInfo.isEmpty()) {
            System.out.println("Please enter something to search for.");
            return;
        }
        String query = "searchType=" + searchType
                + "&searchKeyword=" + URLEncoder.encode(searchInfo, StandardCharsets.UTF_8)
                + "&sortBy=default&sortDirection=ASC";
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(BASE_URL + "/song/fullinfo?" + query))
            .GET()
            .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IOException("Server returned HTTP " + response.statusCode()
                        + " while searching for songs");
            }
            JsonNode songs = JSON.readTree(response.body());
            if (songs == null || !songs.isArray()) {
                System.out.println("The server did not return a list of songs.");
                return;
            }
            if (songs.isEmpty()) {
                System.out.println("No songs matched your search.");
                return;
            }
            System.out.println("\n=== Search results ===");
            for (int i = 0; i < songs.size(); i++) {
                JsonNode song = songs.get(i);
                System.out.println((i + 1) + ". " + song.path("songName").asString("Unknown song")
                        + " | Artist: " + song.path("artistName").asString("Unknown")
                        + " | Album: " + song.path("albumName").asString("Unknown")
                        + " | Genre: " + song.path("genreName").asString("Unknown"));
            }
        } catch (JacksonException e) {
            System.out.println("Could not read the song search response.");
        } catch (IOException e) {
            System.out.println("Song search request failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
