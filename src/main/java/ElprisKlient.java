import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ElprisKlient {
    private static final String CACHE_DIR = "cache";
    private final HttpClient client = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .build();
    private final ObjectMapper mapper = new ObjectMapper();

    public List<PrisData> hemtaPriser(String elomrade) throws Exception {
        LocalDate idag = LocalDate.now();
        String ar = String.valueOf(idag.getYear());
        String manadDag = idag.format(DateTimeFormatter.ofPattern("MM-dd"));

        String filnamn = ar + "_" + manadDag + "_" + elomrade + ".json";
        Path cacheFilStig = Paths.get(CACHE_DIR, filnamn);

        if (Files.exists(cacheFilStig)) {
            String jsonInnehall = Files.readString(cacheFilStig);
            if (!jsonInnehall.trim().startsWith("<")) {
                System.out.println("Data hittad lokalt på disk. Läser från cache...");
                return tolkaJson(jsonInnehall);
            }
        }

        System.out.println("Ingen lokal cache hittad. Gör nätverksanrop...");
        String basUrl = "https://www.elprisetjustnu.se";
        String apiSokvag = "/api/v1/prices/" + ar + "/" + manadDag + "_" + elomrade + ".json";
        String url = basUrl + apiSokvag;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                .header("Accept", "application/json, text/plain, */*")
                .header("Accept-Language", "sv-SE,sv;q=0.9,en-US;q=0.8,en;q=0.7")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() == 200) {
            String body = response.body().trim();
            if (body.startsWith("<")) {
                throw new RuntimeException("The web server blocked the request and returned an HTML error page instead of JSON data.");
            }
            sparaTillDisk(cacheFilStig, body);
            return tolkaJson(body);
        } else {
            throw new RuntimeException("HTTP Status Error: " + response.statusCode() + " för URL: " + url);
        }
    }

    private List<PrisData> tolkaJson(String json) throws IOException {
        return mapper.readValue(json, mapper.getTypeFactory().constructCollectionType(List.class, PrisData.class));
    }

    private void sparaTillDisk(Path stig, String innehall) {
        try {
            Files.createDirectories(stig.getParent());
            Files.writeString(stig, innehall);
            System.out.println("Prisdata har sparats till lokal cache på disk.");
        } catch (IOException e) {
            System.out.println("Kunde inte spara till cache: " + e.getMessage());
        }
    }
}
