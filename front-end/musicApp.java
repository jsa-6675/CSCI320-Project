import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.Scanner;

public class musicApp {
    private static final String BASE_URL = "http://localhost:8080";
    private static final Long userId;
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
        String formData = "username=" + username + "&password=" + password;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/user/login"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .PUT(HttpRequest.BodyPublishers.ofString(formData))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Server returned HTTP " + response.statusCode());
        }
        return Boolean.parseBoolean(response.body().trim());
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

        }

    }

    public static void  getPlaylist(){
        
    }

    public static void getSongsInPlaylist(){
        return;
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
