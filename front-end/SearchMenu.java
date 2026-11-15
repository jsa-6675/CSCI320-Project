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

    public static void displaySearch(HttpClient client, Scanner in) {
        System.out.println("\nSearch by?");
        System.out.println("1. Song");
        System.out.println("2. Artist");
        System.out.println("3. Genre");
        System.out.println("4. Album");
        System.out.println("0. Back");

        String searchType;
        String searchLabel;
        switch (in.nextLine().trim()) {
            case "1":
                searchType = "song";
                searchLabel = "song name";
                break;
            case "2":
                searchType = "artist";
                searchLabel = "artist name";
                break;
            case "3":
                searchType = "genre";
                searchLabel = "genre name";
                break;
            case "4":
                searchType = "album";
                searchLabel = "album name";
                break;
            default:
                return;
        }

        System.out.print("Enter the " + searchLabel + " to search for: ");
        String searchInfo = in.nextLine().trim();
        if (searchInfo.isEmpty()) {
            System.out.println("Please enter something to search for.");
            return;
        }

        String sortType = "default";
        String sortOrder = "ASC";
        while (!Thread.currentThread().isInterrupted()) {
            if (!runSongSearch(client, searchType, searchInfo, sortType, sortOrder)) {
                return;
            }

            System.out.println("\nSort by?");
            System.out.println("1. Default");
            System.out.println("2. Song name");
            System.out.println("3. Artist name");
            System.out.println("4. Genre name");
            System.out.println("5. Release date");
            System.out.println("0. Back");
            sortType = switch (in.nextLine().trim()) {
                case "1" -> "default";
                case "2" -> "song";
                case "3" -> "artist";
                case "4" -> "genre";
                case "5" -> "releasedate";
                default -> null;
            };
            if (sortType == null) {
                return;
            }

            System.out.println("\nChange sort order?");
            System.out.println("1. Ascending");
            System.out.println("2. Descending");
            System.out.println("0. Back");
            String choice = in.nextLine().trim();
            if (choice.equals("0")) {
                return;
            } else if (choice.equals("1")) {
                sortOrder = "ASC";
            } else if (choice.equals("2")) {
                sortOrder = "DESC";
            } else {
                System.out.println("Please choose an option from the list.");
            }
        }
    }

    private static boolean runSongSearch(HttpClient client, String searchType, String searchInfo,
            String sortType, String sortOrder) {
        String query = "searchType=" + URLEncoder.encode(searchType, StandardCharsets.UTF_8)
                + "&searchKeyword=" + URLEncoder.encode(searchInfo, StandardCharsets.UTF_8)
                + "&sortBy=" + URLEncoder.encode(sortType, StandardCharsets.UTF_8)
                + "&sortDirection=" + URLEncoder.encode(sortOrder, StandardCharsets.UTF_8);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/song/fullinfo?" + query))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.out.println("Song search failed. HTTP " + response.statusCode());
                return false;
            }

            JsonNode songs = JSON.readTree(response.body());
            if (songs == null || !songs.isArray()) {
                System.out.println("The server did not return a list of songs.");
                return false;
            }
            if (songs.isEmpty()) {
                System.out.println("No songs matched your search.");
                return false;
            }

            System.out.println("\n=== Search results (" + sortType + ", " + sortOrder + ") ===");
            for (int i = 0; i < songs.size(); i++) {
                JsonNode song = songs.get(i);
                String songName = song.path("songName").asString().trim();
                if (songName.isEmpty()) {
                    songName = "Unknown song";
                }
                System.out.println((i + 1) + ". Song: " + songName);
                System.out.println("   Artist: " + song.path("artistName").asString("Unknown"));
                System.out.println("   Album: " + song.path("albumName").asString("Unknown"));
                System.out.println("   Genre: " + song.path("genreName").asString("Unknown"));
                System.out.println("   Length: " + song.path("length").asString("Unknown")
                        + " | Released: " + song.path("songReleaseDate").asString("Unknown")
                        + " | Listens: " + song.path("listensCount").asLong());
            }
            return true;
        } catch (JacksonException e) {
            System.out.println("Could not read the song search response.");
        } catch (IOException e) {
            System.out.println("Song search request failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return false;
    }
}
