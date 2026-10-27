import java.net.http.HttpClient;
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


        }
    }

    private static void Login(HttpClient client){
        System.out.println("Enter Username: ");
        String username = scanner.nextline();
        try {
            if(username != null || username == ""){
                HttpClient
            }
        }
    }
}
