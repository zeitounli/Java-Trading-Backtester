import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fetches the market Fear &amp; Greed Index from alternative.me.
 *
 * <p>The index is a 0-100 value where low readings indicate fear and high
 * readings indicate greed. The frontend uses the same value to colour the
 * simulated candlestick chart.</p>
 */
public class PsychologyEngine {

    private static final String FEAR_GREED_URL = "https://api.alternative.me/fng/?limit=1";
    private static final Pattern VALUE_PATTERN = Pattern.compile("\"value\"\\s*:\\s*\"(\\d+)\"");
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final HttpClient httpClient;

    public PsychologyEngine() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(TIMEOUT)
                .build();
    }

    /**
     * Fetches the current Fear &amp; Greed Index.
     *
     * @return a value between 0 (extreme fear) and 100 (extreme greed)
     * @throws IOException          when the request fails or the response is invalid
     * @throws InterruptedException when the request is interrupted
     */
    public int fetchFearGreedIndex() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(FEAR_GREED_URL))
                .timeout(TIMEOUT)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Fear & Greed API returned HTTP " + response.statusCode());
        }

        Matcher matcher = VALUE_PATTERN.matcher(response.body());
        if (!matcher.find()) {
            throw new IOException("Unable to parse Fear & Greed index from response: " + response.body());
        }

        int value = Integer.parseInt(matcher.group(1));
        return Math.max(0, Math.min(100, value));
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        PsychologyEngine engine = new PsychologyEngine();
        System.out.println("Fear & Greed Index: " + engine.fetchFearGreedIndex());
    }
}
