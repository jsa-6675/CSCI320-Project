import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.Scanner;

public class musicApp {
    private static final String BASE_URL = "http://localhost:8080";

    public static void main(String[] args){
        HttpClient client = HttpClient.newHttpClient();
        Scanner scanner = new Scanner(System.in);

        while(true){
            System.out.println("\n=== Music Command Line Interface ===");
            System.out.println("1. Login");
            System.out.println("2. Create Account");
            System.out.println("3. Exit");
            System.out.println("Choose an option: ");

            String choice = scanner.nextLine();

            if(choice.equals("1")){
                System.out.println("Enter Username:");
                String username = scanner.nextLine();
                System.out.println("Enter Password:");
                String password = scanner.nextLine();
                try {
                    boolean loggedIn = login(client, username, password);
                    System.out.println(loggedIn ? "Login successful!" : "Invalid username or password.");
                } catch (IOException e) {
                    System.out.println("Login request failed: " + e.getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            } else if (choice.equals("3")) {
                break;
            } else if(choice.equals("2")){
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

    public static boolean login(HttpClient client, String username, String password)throws IOException, InterruptedException {
        String formData = "username=" + username + "&password=" + password;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/user/login"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(formData))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Server returned HTTP " + response.statusCode());
        }
        return Boolean.parseBoolean(response.body().trim());
    }

    public static void createUser(HttpClient client, String firstName, String lastName, String username, String email, String password ){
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

        try{
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200 || response.statusCode() == 201) {
                System.out.println("Account created successfully!");
            } else {
                System.out.println(
                        "Could not create account. HTTP " + response.statusCode()
                );
            }
        } catch (IOException e) {
            System.out.println("Request failed: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
    }
}
