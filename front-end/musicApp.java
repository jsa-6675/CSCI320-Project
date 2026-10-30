import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Map;
import java.util.Scanner;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

public class musicApp {
    private static final String BASE_URL = "http://localhost:8080";
    private static final ObjectMapper JSON = new ObjectMapper();
    private static  Long userId;
    public static void main(String[] args) {
        HttpClient client = HttpClient.newHttpClient();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== Music Command Line Interface ===");
            System.out.println("1. Login");
            System.out.println("2. Create Account");
            System.out.println("3. Exit");
            System.out.println("Choose an option: ");

            String choice = scanner.nextLine();

            if (choice.equals("1")) {
                System.out.println("Enter Username:");
                String username = scanner.nextLine();
                System.out.println("Enter Password:");
                String password = scanner.nextLine();
                try {
                    boolean loggedIn = login(client, username, password);
                    System.out.println(loggedIn ? "Login successful!" : "Invalid username or password.");
                    if (loggedIn) {
                        mainMenu(scanner);
                    }
                } catch (IOException e) {
                    System.out.println("Login request failed: " + e.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            } else if (choice.equals("3")) {
                break;
            } else if (choice.equals("2")) {
                System.out.println("\n=== Create Account ===");

                System.out.print("Enter your first name:");
                String firstName = scanner.nextLine();

                System.out.print("Enter your Last name:");
                String lastName = scanner.nextLine();

                System.out.print("Choose a username: ");
                String username = scanner.nextLine();

                System.out.print("Enter your email: ");
                String email = scanner.nextLine();

                System.out.print("Choose a password: ");
                String password = scanner.nextLine();

                System.out.print("Confirm your password: ");
                String confirmPassword = scanner.nextLine();

                if (!password.equals(confirmPassword)) {
                    System.out.println("Passwords do not match. Please try again.");
                    continue;
                }
                createUser(client, firstName, lastName, username, email, password);
                if (Thread.currentThread().isInterrupted()) {
                    return;
                }
            }
        }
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

    public static void mainMenu(Scanner scanner) {
        while (!Thread.currentThread().isInterrupted()) {
            System.out.println("\n=== Main menu===");
            System.out.println("1.Search songs");
            System.out.println("2.Collections");
            System.out.println("3.Users");
            System.out.println("4.Quit");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    searchSongs(scanner);
                    break;
                case "2":
                    collections(scanner);
                    break;
                case "4":
                    return;
            }
        }
    }

    public static void collections(Scanner scanner){
        System.out.println("\n=== playlists ===");
        System.out.println("1.Playlists");
        System.out.println("2.Create new Playlists");
        System.out.println("3.back");

        String choice = scanner.nextLine();
        switch (choice){
            case "1":
                playlist(scanner);
                break;
            case "2":
                createPlaylist(scanner);
                break;
            case "3":
                return;
        }

    }


    public static void playlist(Scanner scanner){
        System.out.println("\n1. edit playlist");
        System.out.println("2. Show all Playlist");
        System.out.println("3. back");
        String choice = scanner.nextLine();

        switch(choice){
            case "1":
                editPlaylist(scanner);
                break;
            case "2":
                getPlaylist(scanner);

                break;
            case "3":
                return;
        }
    }

    
    public static void editPlaylist(Scanner scanner){
        try {
            HttpClient client = HttpClient.newHttpClient();
            JsonNode playlists = getUserPlaylists(client);
            if (playlists.isEmpty()) {
                System.out.println("You do not have any playlists to edit.");
                return;
            }

            System.out.println("\n=== Choose a playlist to edit ===");
            for (int i = 0; i < playlists.size(); i++) {
                System.out.println((i + 1) + ". " + playlists.get(i).path("playlistName").asString());
            }
            System.out.println("0. Back");
            System.out.print("Choose an option: ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number from the list.");
                return;
            }
            if (choice == 0) {
                return;
            }
            if (choice < 1 || choice > playlists.size()) {
                System.out.println("Please choose an option from the list.");
                return;
            }

            JsonNode selectedPlaylist = playlists.get(choice - 1);
            long playlistId = selectedPlaylist.path("playlistId").longValue();
            System.out.println("Enter new name for " + selectedPlaylist.path("playlistName").asString() + ":");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("Please enter a playlist name.");
                return;
            }

            String body = JSON.writeValueAsString(Map.of(
                    "playlistId", playlistId,
                    "playlistName", name,
                    "userId", userId));
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/playlist"))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200 || response.statusCode() == 204) {
                System.out.println("Playlist updated successfully!");
            } else {
                System.out.println("Could not update playlist. HTTP " + response.statusCode());
            }
        } catch (JacksonException e) {
            System.out.println("Could not process the playlist JSON.");
        } catch (IOException e) {
            System.out.println("Playlist request failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    public static void  getPlaylist(Scanner scanner){
        if (userId == null) {
            System.out.println("Please log in to view your playlists.");
            return;
        }
        try {
            JsonNode playlists = getUserPlaylists(HttpClient.newHttpClient());
            if (playlists.isEmpty()) {
                System.out.println("You do not have any playlists yet.");
                return;
            }
            System.out.println("\n=== Your playlists ===");
            for (JsonNode playlist : playlists) {
                long playlistId = playlist.path("playlistId").longValue();
                JsonNode songs = getSongsInPlaylist(HttpClient.newHttpClient(), playlistId);
                long totalSeconds = 0;
                for (JsonNode song : songs) {
                    String length = song.path("length").asString();
                    try {
                        totalSeconds += LocalTime.parse(length).toSecondOfDay();
                    } catch (DateTimeParseException e) {
                        // Keep listing the playlist if one song has a missing or invalid length.
                    }
                }
                System.out.println(playlistId + ": " + playlist.path("playlistName").asString()
                        + " | " + songs.size() + " song" + (songs.size() == 1 ? "" : "s")
                        + " | " + formatDuration(totalSeconds));
            }

        } catch (JacksonException e) {
            System.out.println("Could not read the playlist response.");
        } catch (IOException e) {
            System.out.println("Playlist request failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static JsonNode getUserPlaylists(HttpClient client) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/user/playlist/" + userId))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Server returned HTTP " + response.statusCode());
        }
        JsonNode playlists = JSON.readTree(response.body());
        if (playlists == null || !playlists.isArray()) {
            throw new IOException("Server did not return a playlist list");
        }
        return playlists;
    }

    private static JsonNode getSongsInPlaylist(HttpClient client, long playlistId)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/playlist/song/" + playlistId))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Server returned HTTP " + response.statusCode()
                    + " while loading songs for playlist " + playlistId);
        }
        JsonNode songs = JSON.readTree(response.body());
        if (songs == null || !songs.isArray()) {
            throw new IOException("Server did not return a song list for playlist " + playlistId);
        }
        return songs;
    }

    private static String formatDuration(long totalSeconds) {
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return String.format("%d:%02d:%02d", hours, minutes, seconds);
    }



    public static void createPlaylist(Scanner scanner){

        System.out.println("Enter playlist name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Please enter a playlist name.");
            return;
        }

        String encodedName = URLEncoder.encode(name, StandardCharsets.UTF_8).replace("+", "%20");
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/playlist/" + userId + "/" + encodedName))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200 || response.statusCode() == 201) {
                System.out.println("Playlist created successfully!");
                if (!response.body().isBlank()) {
                    System.out.println(JSON.readTree(response.body()).toPrettyString());
                }
            } else {
                System.out.println("Could not create playlist. HTTP " + response.statusCode());
            }
        } catch (JacksonException e) {
            System.out.println("Could not read the created playlist's response.");
        } catch (IOException e) {
            System.out.println("Playlist request failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void searchSongs(Scanner scanner) {
        System.out.println("\n=== Search Songs by===");
        System.out.println("1.Name");
        System.out.println("2.Author");
        System.out.println("3.Album");
        System.out.println("4.Genre");
        System.out.println("5.back");

        String choice = scanner.nextLine();

        switch (choice) {

            case "1":
                searchSongsByName(scanner);
                break;

            case "2":
                searchSongsByAuthor(scanner);
                break;
            case "3":
                searchSongsByAlbum(scanner);
                break;
            case "4":
                searchSongsByGenre(scanner);
        }

    }

    public static void searchSongsByName(Scanner scanner) {
        System.out.println("Enter Song Name:");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Please enter a song name.");
            return;
        }

        try {
            URI uri = new URI("http", "localhost:8080", "/song/search/" + name, null, null);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .GET()
                    .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            String body = response.body().trim();
            if (response.statusCode() != 200) {
                System.out.println("Song search failed. HTTP " + response.statusCode());
            } else if (body.isEmpty() || body.equals("null") || body.equals("[]")) {
                System.out.println("No song found with that name.");
            } else {
                System.out.println(body);
            }
        } catch (URISyntaxException e) {
            System.out.println("Invalid song search URL: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Song search request failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void searchSongsByAuthor(Scanner scanner) {
        System.out.println("Enter Author Name:");
        String authorName = scanner.nextLine().trim();
        if (authorName.isEmpty()) {
            System.out.println("Please enter an author name.");
            return;
        }

        try {
            URI uri = new URI("http", "localhost:8080", "/song/search/author", "name=" + authorName, null);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(uri)
                    .GET()
                    .build();

            HttpClient client = HttpClient.newHttpClient();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                System.out.println("Author search failed. HTTP " + response.statusCode());
            } else if (response.body().isBlank() || response.body().trim().equals("[]")) {
                System.out.println("No songs found for that author.");
            } else {
                System.out.println(response.body());
            }

        } catch (URISyntaxException e) {
            System.out.println("Invalid author search URL: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Author search request failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void searchSongsByGenre(Scanner scanner){
        System.out.println("Enter Genre:");
        String genre = scanner.nextLine().trim();
        // to-do: 
    }

    public static void searchSongsByAlbum(Scanner scanner){
        System.out.println("Enter Album Name:");
        String authorName = scanner.nextLine().trim();
        // to-do:
    }


    public void playSong(Scanner scanner) {

        System.out.println("Play song?y/n");
        String choice = scanner.nextLine();
        switch (choice) {
            case "y":
                // to-do: update last listend date of song
                return;
        }
    }
}
