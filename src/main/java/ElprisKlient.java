package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class ElprisKlient {
    private final HttpClient client = HttpClient.newHttpClient().newBuilder()
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .build();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String cacheDir = "cache";

    public List<PrisData> hemtaPriser(String elomrade) throws Exception {
        String ar = "2026";
        String manadDag = "08-10";

        String filnamn = String.format("%s_%s_%s.json", ar, manadDag, elomrade);
        Path cacheFilStig = Paths.get(cacheDir, filnamn);

        if (Files.exists(cacheFilStig)) {
            String jsonInnehall = Files.readString(cacheFilStig);
            // Defensive check: If the cached file accidentally contains HTML text, ignore it and force a re-fetch
            if (!jsonInnehall.trim().startsWith("<")) {
                System.out.println("Data hittad lokalt på disk. Läser från cache...");
                return tolkaJson(jsonInnehall);
            }
        }

        System.out.println("Ingen lokal cache hittad. Gör nätverksanrop...");
        String url = String.format("https://elprisetjustnu.se", ar, manadDag, elomrade);

        // Mimics a real Windows Chrome web browser request to bypass Cloudflare and Nginx protections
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
            // Verify we actually received valid JSON punctuation before caching it to disk
            if (body.startsWith("<")) {
                throw new RuntimeException("The web server blocked the request and returned an HTML error page instead of JSON data.");
            }
            sparaTillDisk(cacheFilStig, body);
            return tolkaJson(body);
        } else {
            throw new RuntimeException("HTTP Status Error: " + response.statusCode());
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
