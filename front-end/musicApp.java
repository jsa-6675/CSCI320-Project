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
import java.util.HashSet;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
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
                    displaySearch(HttpClient.newHttpClient(), scanner);
                    break;
                case "2":
                    collections(scanner);
                    break;
                case "3":
                    users(scanner);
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
        System.out.println("3. Delete playlist");
        System.out.println("4. back");
        String choice = scanner.nextLine();

        switch(choice){
            case "1":
                editPlaylist(scanner);
                break;
            case "2":
                getPlaylist(scanner);

                break;
            case "3":
                deletePlaylist(scanner);
                break;
            case "4":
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

    public static void deletePlaylist(Scanner scanner) {
        if (userId == null) {
            System.out.println("Please log in to delete a playlist.");
            return;
        }

        try {
            HttpClient client = HttpClient.newHttpClient();
            JsonNode playlists = getUserPlaylists(client);
            if (playlists.isEmpty()) {
                System.out.println("You do not have any playlists to delete.");
                return;
            }

            System.out.println("\n=== Choose a playlist to delete ===");
            for (int i = 0; i < playlists.size(); i++) {
                System.out.println((i + 1) + ". " + playlists.get(i).path("playlistName").asString());
            }
            System.out.println("0. Back");
            System.out.print("Choose a playlist: ");

            int choice = readNumber(scanner);
            if (choice == 0) {
                return;
            }
            if (choice < 1 || choice > playlists.size()) {
                System.out.println("Please choose a playlist from the list.");
                return;
            }

            JsonNode selectedPlaylist = playlists.get(choice - 1);
            long playlistId = selectedPlaylist.path("playlistId").longValue();
            String playlistName = selectedPlaylist.path("playlistName").asString();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/playlist/" + playlistId))
                    .DELETE()
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200 || response.statusCode() == 204) {
                System.out.println("Deleted playlist: " + playlistName);
            } else if (response.statusCode() == 404) {
                System.out.println("That playlist no longer exists.");
            } else {
                System.out.println("Could not delete playlist. HTTP " + response.statusCode());
            }
        } catch (JacksonException e) {
            System.out.println("Could not read the playlist response.");
        } catch (IOException e) {
            System.out.println("Delete playlist request failed: " + e.getMessage());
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
            HttpClient client = HttpClient.newHttpClient();
            JsonNode playlists = getUserPlaylists(client);
            if (playlists.isEmpty()) {
                System.out.println("You do not have any playlists yet.");
                return;
            }
            System.out.println("\n=== Your playlists ===");
            for (int i = 0; i < playlists.size(); i++) {
                JsonNode playlist = playlists.get(i);
                long playlistId = playlist.path("playlistId").longValue();
                JsonNode songs = getSongsInPlaylist(client, playlistId);
                System.out.println((i + 1) + ". " + playlist.path("playlistName").asString()
                        + " | " + songs.size() + " song" + (songs.size() == 1 ? "" : "s")
                        + " | " + formatDuration(getTotalLength(songs)));
            }
            System.out.println("0. Back");
            System.out.print("Choose a playlist: ");

            int choice = readNumber(scanner);
            if (choice == 0) {
                return;
            }
            if (choice < 1 || choice > playlists.size()) {
                System.out.println("Please choose a playlist from the list.");
                return;
            }
            openPlaylist(scanner, client, playlists.get(choice - 1));

        } catch (JacksonException e) {
            System.out.println("Could not read the playlist response.");
        } catch (IOException e) {
            System.out.println("Playlist request failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static void openPlaylist(Scanner scanner, HttpClient client, JsonNode playlist)
            throws IOException, InterruptedException {
        long playlistId = playlist.path("playlistId").longValue();
        while (!Thread.currentThread().isInterrupted()) {
            JsonNode songs = getSongsInPlaylist(client, playlistId);
            System.out.println("\n=== " + playlist.path("playlistName").asString() + " ===");
            if (songs.isEmpty()) {
                System.out.println("This playlist has no songs.");
            } else {
                for (int i = 0; i < songs.size(); i++) {
                    JsonNode song = songs.get(i);
                    System.out.println((i + 1) + ". " + song.path("songName").asString()
                            + " (" + song.path("length").asString() + ")");
                }
                System.out.println("Total: " + songs.size() + " songs | "
                        + formatDuration(getTotalLength(songs)));
            }
            System.out.println("P. Play entire playlist");
            System.out.println("S. Play a single song");
            System.out.println("A. Add a song");
            System.out.println("L. Add all songs from an album");
            System.out.println("D. Delete a song");
            System.out.println("0. Back");
            System.out.print("Choose an action: ");

            String choice = scanner.nextLine().trim();
            if (choice.equals("0")) {
                return;
            }
            if (choice.equalsIgnoreCase("P")) {
                playPlaylist(client, songs);
                continue;
            }
            if (choice.equalsIgnoreCase("S")) {
                if (songs.isEmpty()) {
                    System.out.println("This playlist has no songs to play.");
                    continue;
                }
                System.out.print("Enter the index of the song to play: ");
                try {
                    int songChoice = Integer.parseInt(scanner.nextLine().trim());
                    if (songChoice < 1 || songChoice > songs.size()) {
                        System.out.println("Please choose a song index from the list.");
                        continue;
                    }
                    playSong(client, songs.get(songChoice - 1));
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid song index.");
                }
                continue;
            }
            if (choice.equalsIgnoreCase("A")) {
                addSongToPlaylist(scanner, client, playlistId, songs);
                continue;
            }
            if (choice.equalsIgnoreCase("L")) {
                addAlbumToPlaylist(scanner, client, playlistId, songs);
                continue;
            }
            if (choice.equalsIgnoreCase("D")) {
                deleteSongFromPlaylist(scanner, client, playlistId, songs);
                continue;
            }
            System.out.println("Please choose an action from the list.");
        }
    }

    private static void addSongToPlaylist(Scanner scanner, HttpClient client, long playlistId,
            JsonNode currentSongs) throws IOException, InterruptedException {
        System.out.print("Enter a song name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Please enter a song name.");
            return;
        }
        String encodedName = URLEncoder.encode(name, StandardCharsets.UTF_8).replace("+", "%20");
        JsonNode matches = getJsonArray(client, URI.create(BASE_URL + "/song/search/" + encodedName), "songs");
        JsonNode song = chooseItem(scanner, matches, "songName", "song");
        if (song == null) {
            return;
        }
        long songId = song.path("songId").longValue();
        if (containsSong(currentSongs, songId)) {
            System.out.println("That song is already in this playlist.");
            return;
        }
        if (addSongRequest(client, playlistId, songId)) {
            System.out.println(song.path("songName").asString() + " added to the playlist.");
        }
    }

    private static void addAlbumToPlaylist(Scanner scanner, HttpClient client, long playlistId,
            JsonNode currentSongs) throws IOException, InterruptedException {
        System.out.print("Enter an album name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Please enter an album name.");
            return;
        }
        String query = URLEncoder.encode(name, StandardCharsets.UTF_8);
        JsonNode albums = getJsonArray(client, URI.create(BASE_URL + "/album/search?name=" + query), "albums");
        JsonNode album = chooseItem(scanner, albums, "albumName", "album");
        if (album == null) {
            return;
        }

        long albumId = album.path("albumId").longValue();
        JsonNode albumSongs = getJsonArray(client, URI.create(BASE_URL + "/album/song/" + albumId), "album songs");
        if (albumSongs.isEmpty()) {
            System.out.println("That album does not contain any songs.");
            return;
        }

        Set<Long> existingSongIds = new HashSet<>();
        for (JsonNode song : currentSongs) {
            existingSongIds.add(song.path("songId").longValue());
        }
        int added = 0;
        int skipped = 0;
        int failed = 0;
        for (JsonNode song : albumSongs) {
            long songId = song.path("songId").longValue();
            if (!existingSongIds.add(songId)) {
                skipped++;
            } else if (addSongRequest(client, playlistId, songId)) {
                added++;
            } else {
                failed++;
            }
        }
        System.out.println("Album added: " + added + " song" + (added == 1 ? "" : "s")
                + " added, " + skipped + " already present"
                + (failed == 0 ? "." : ", " + failed + " failed."));
    }

    private static void deleteSongFromPlaylist(Scanner scanner, HttpClient client, long playlistId,
            JsonNode currentSongs) throws IOException, InterruptedException {
        if (currentSongs.isEmpty()) {
            System.out.println("This playlist has no songs to delete.");
            return;
        }

        System.out.println("\n=== Choose a song to delete ===");
        JsonNode song = chooseItem(scanner, currentSongs, "songName", "song");
        if (song == null) {
            return;
        }

        long songId = song.path("songId").longValue();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/playlist/song/delete/" + playlistId + "/" + songId))
                .DELETE()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200 || response.statusCode() == 204) {
            System.out.println(song.path("songName").asString("Song") + " was deleted from the playlist.");
        } else if (response.statusCode() == 404) {
            System.out.println("That song or playlist no longer exists.");
        } else {
            System.out.println("Could not delete song from playlist. HTTP " + response.statusCode());
        }
    }

    private static void playSong(HttpClient client, JsonNode song) throws IOException, InterruptedException {
        long songId = song.path("songId").longValue();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/user/song/add/" + userId + "/" + songId))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200 || response.statusCode() == 201) {
            System.out.println("Playing: " + song.path("songName").asString());
        } else {
            System.out.println("Could not play song. HTTP " + response.statusCode());
        }
    }

    private static void playPlaylist(HttpClient client, JsonNode songs)
            throws IOException, InterruptedException {
        if (songs.isEmpty()) {
            System.out.println("This playlist has no songs to play.");
            return;
        }

        System.out.println("Playing entire playlist:");
        for (JsonNode song : songs) {
            playSong(client, song);
        }
    }

    private static boolean addSongRequest(HttpClient client, long playlistId, long songId)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/playlist/song/add/" + playlistId + "/" + songId))
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200 || response.statusCode() == 201) {
            return true;
        }
        System.out.println("Could not add song " + songId + ". HTTP " + response.statusCode());
        return false;
    }

    private static JsonNode chooseItem(Scanner scanner, JsonNode items, String nameField, String itemType) {
        if (items.isEmpty()) {
            System.out.println("No matching " + itemType + "s found.");
            return null;
        }
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + items.get(i).path(nameField).asString());
        }
        System.out.println("0. Back");
        System.out.print("Choose a " + itemType + ": ");
        int choice = readNumber(scanner);
        if (choice == 0) {
            return null;
        }
        if (choice < 1 || choice > items.size()) {
            System.out.println("Please choose a " + itemType + " from the list.");
            return null;
        }
        return items.get(choice - 1);
    }

    private static int readNumber(Scanner scanner) {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static boolean containsSong(JsonNode songs, long songId) {
        for (JsonNode song : songs) {
            if (song.path("songId").longValue() == songId) {
                return true;
            }
        }
        return false;
    }

    private static long getTotalLength(JsonNode songs) {
        long totalSeconds = 0;
        for (JsonNode song : songs) {
            try {
                totalSeconds += LocalTime.parse(song.path("length").asString()).toSecondOfDay();
            } catch (DateTimeParseException e) {
                // Ignore an invalid length while keeping the rest of the playlist usable.
            }
        }
        return totalSeconds;
    }

    private static String formatDuration(long totalSeconds) {
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return String.format("%d:%02d:%02d", hours, minutes, seconds);
    }

    private static JsonNode getJsonArray(HttpClient client, URI uri, String description)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(uri)
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Server returned HTTP " + response.statusCode() + " while loading " + description);
        }
        JsonNode items = JSON.readTree(response.body());
        if (items == null || !items.isArray()) {
            throw new IOException("Server did not return a list of " + description);
        }
        return items;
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

    public static void createPlaylist(Scanner scanner) {
        System.out.print("Enter playlist name: ");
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

    public static void users(Scanner scanner) {
        while (!Thread.currentThread().isInterrupted()) {
            System.out.println("\n=== Users ===");
            System.out.println("1. Search users by email");
            System.out.println("2. Follow a user");
            System.out.println("3. Unfollow a user");
            System.out.println("4. Back");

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
        if (userId == null) {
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
            if (followedId == userId) {
                System.out.println("You cannot follow yourself.");
                return;
            }

            HttpRequest followRequest = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/user/user/add/" + followedId + "/" + userId))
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
        if (userId == null) {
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
            if (followedId == userId) {
                System.out.println("You cannot unfollow yourself.");
                return;
            }

            HttpRequest unfollowRequest = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/user/user/delete/" + followedId + "/" + userId))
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
