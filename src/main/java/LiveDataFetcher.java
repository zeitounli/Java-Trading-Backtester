import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fetches the current BTC/USDT price from the public Binance ticker API.
 */
public class LiveDataFetcher {

    private static final String[] BINANCE_TICKER_URLS = {
            "https://data-api.binance.vision/api/v3/ticker/price?symbol=BTCUSDT",
            "https://api.binance.com/api/v3/ticker/price?symbol=BTCUSDT"
    };
    private static final Pattern PRICE_PATTERN =
            Pattern.compile("\"price\"\\s*:\\s*\"([^\"]+)\"");
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final HttpClient httpClient;

    public LiveDataFetcher() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(TIMEOUT)
                .build();
    }

    /**
     * Requests the latest BTC/USDT price from Binance.
     *
     * <p>The public data endpoint is tried first, then the main API endpoint as
     * a fallback for environments where the first one is unavailable.</p>
     *
     * @return the current BTC price in USDT
     * @throws IOException          when every request fails or a response is invalid
     * @throws InterruptedException when a request is interrupted
     */
    public double fetchCurrentBTCPrice() throws IOException, InterruptedException {
        IOException lastError = null;

        for (String url : BINANCE_TICKER_URLS) {
            try {
                return fetchPrice(url);
            } catch (IOException error) {
                lastError = error;
            }
        }

        throw lastError != null ? lastError : new IOException("No Binance endpoint configured");
    }

    private double fetchPrice(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(TIMEOUT)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Binance API returned HTTP " + response.statusCode());
        }

        Matcher matcher = PRICE_PATTERN.matcher(response.body());
        if (!matcher.find()) {
            throw new IOException("Unable to parse BTC price from response: " + response.body());
        }

        return Double.parseDouble(matcher.group(1));
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        LiveDataFetcher fetcher = new LiveDataFetcher();
        System.out.println("BTCUSDT: " + fetcher.fetchCurrentBTCPrice());
    }
}
