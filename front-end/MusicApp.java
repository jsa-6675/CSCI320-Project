import java.net.http.HttpClient;
import java.util.Scanner;

public class MusicApp {
    public static void main(String[] args) {
        HttpClient client = HttpClient.newHttpClient();
        Scanner scanner = new Scanner(System.in);
        AppMenu.start(client, scanner);
    }
}
