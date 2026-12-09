import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Fetches BTC/USDT prices and recent candles from the public Binance API.
 */
public class LiveDataFetcher {

    private static final String[] BINANCE_TICKER_URLS = {
            "https://data-api.binance.vision/api/v3/ticker/price?symbol=BTCUSDT",
            "https://api.binance.com/api/v3/ticker/price?symbol=BTCUSDT"
    };
    private static final String[] BINANCE_KLINES_URL_TEMPLATES = {
            "https://api.binance.com/api/v3/klines?symbol=BTCUSDT&interval=1h&limit=%d",
            "https://data-api.binance.vision/api/v3/klines?symbol=BTCUSDT&interval=1h&limit=%d"
    };
    private static final Pattern PRICE_PATTERN =
            Pattern.compile("\"price\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern KLINES_PATTERN = Pattern.compile(
            "\\[\\s*(\\d+)\\s*,\\s*\"([^\"]+)\"\\s*,\\s*\"([^\"]+)\""
                    + "\\s*,\\s*\"([^\"]+)\"\\s*,\\s*\"([^\"]+)\"");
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

    /**
     * Requests recent hourly BTC/USDT candles from Binance.
     *
     * @param limit number of candles to request
     * @return candles ordered from oldest to newest
     * @throws IOException          when every request fails or a response is invalid
     * @throws InterruptedException when a request is interrupted
     */
    public List<Candle> fetchRecentCandles(int limit) throws IOException, InterruptedException {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be positive");
        }

        IOException lastError = null;
        for (String template : BINANCE_KLINES_URL_TEMPLATES) {
            try {
                return fetchCandles(String.format(template, limit));
            } catch (IOException error) {
                lastError = error;
            }
        }

        throw lastError != null ? lastError : new IOException("No Binance klines endpoint configured");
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

    private List<Candle> fetchCandles(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(TIMEOUT)
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Binance klines API returned HTTP " + response.statusCode());
        }

        Matcher matcher = KLINES_PATTERN.matcher(response.body());
        List<Candle> candles = new ArrayList<>();
        while (matcher.find()) {
            long openTimeMillis = Long.parseLong(matcher.group(1));
            double open = Double.parseDouble(matcher.group(2));
            double high = Double.parseDouble(matcher.group(3));
            double low = Double.parseDouble(matcher.group(4));
            double close = Double.parseDouble(matcher.group(5));
            candles.add(new Candle(openTimeMillis / 1000L, open, high, low, close));
        }

        if (candles.isEmpty()) {
            throw new IOException("No candles parsed from Binance response");
        }

        return candles;
    }

    public static final class Candle {
        private final long time;
        private final double open;
        private final double high;
        private final double low;
        private final double close;

        public Candle(long time, double open, double high, double low, double close) {
            this.time = time;
            this.open = open;
            this.high = high;
            this.low = low;
            this.close = close;
        }

        public long getTime() {
            return time;
        }

        public double getOpen() {
            return open;
        }

        public double getHigh() {
            return high;
        }

        public double getLow() {
            return low;
        }

        public double getClose() {
            return close;
        }
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        LiveDataFetcher fetcher = new LiveDataFetcher();
        System.out.println("BTCUSDT: " + fetcher.fetchCurrentBTCPrice());

        List<Candle> candles = fetcher.fetchRecentCandles(50);
        Candle last = candles.get(candles.size() - 1);
        System.out.println("Candles: " + candles.size());
        System.out.println("Last close: " + last.getClose() + " at " + last.getTime());
    }
}
