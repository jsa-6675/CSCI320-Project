import java.io.IOException;
import java.net.http.HttpClient;
import java.util.Scanner;

public class AppMenu {
    public static void start(HttpClient client, Scanner scanner) {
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
                    boolean loggedIn = AuthService.login(client, username, password);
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
                AuthService.createUser(client, firstName, lastName, username, email, password);
                if (Thread.currentThread().isInterrupted()) {
                    return;
                }
            }
        }
    }

    public static void mainMenu(Scanner scanner) {
        while (!Thread.currentThread().isInterrupted()) {
            System.out.println("\n=== Main menu===");
            System.out.println("1.Search songs");
            System.out.println("2.Collections");
            System.out.println("3.Users");
            System.out.println("4.Recommendations");
            System.out.println("5.Quit");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    SearchMenu.displaySearch(HttpClient.newHttpClient(), scanner);
                    break;
                case "2":
                    PlaylistMenu.collections(scanner);
                    break;
                case "3":
                    UserMenu.users(scanner);
                    break;
                case "4":
                    RecMenu.recMenu(scanner);
                    break;
                case "5":
                    return;
            }
        }
    }
}
