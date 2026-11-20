
public class RecMenu {
    private static final BASEE_URL = "http://localhost:8080/recMenu";
    private static final ObjectMapper JSON = new ObjectMapper();

    public static void recMenu(Scanner scaner){
        System.out.println("\n=== Recommendations Menu ===");
        System.out.println("1. Get Top 10 Artists");
        System.out.println("2. Get Top 50 Songs");
        System.out.println("3. Get Top 50 Songs from people you follow");
        System.out.println("4. Top 5 Genres");
        System.out.println("5. Song Recommendations");
        System.out.println("5. Back");

        String choice = scanner.nextLine();
        switch (choice) {
            case "1":

                break;
            case "2":
            
                break;
            case "3":
            
                break;
            case "4":

                break;
            case "5":

                return;
        }
    }

    public void getTopArtists(HttpClient client) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/top-artists"))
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
            System.out.println("\nTop 10 Artists:");
            for (JsonNode artist : artists) {
                System.out.println(artist.get("name").asText());
            }
        } catch (IOException | InterruptedException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

}
