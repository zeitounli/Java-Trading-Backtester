import java.util.HashMap;
import java.util.Map;

public class SentimentAnalyzer {
    // یک دیکشنری ساده از کلمات کلیدی و وزن احساسی آن‌ها
    private static final Map<String, Integer> SENTIMENT_WORDS = new HashMap<>();

    static {
        // کلمات مثبت
        SENTIMENT_WORDS.put("bullish", 1);
        SENTIMENT_WORDS.put("surge", 1);
        SENTIMENT_WORDS.put("rally", 1);
        SENTIMENT_WORDS.put("gain", 1);
        SENTIMENT_WORDS.put("profit", 1);
        SENTIMENT_WORDS.put("up", 1);

        // کلمات منفی
        SENTIMENT_WORDS.put("bearish", -1);
        SENTIMENT_WORDS.put("crash", -1);
        SENTIMENT_WORDS.put("drop", -1);
        SENTIMENT_WORDS.put("loss", -1);
        SENTIMENT_WORDS.put("down", -1);
        SENTIMENT_WORDS.put("fear", -1);
    }

    /**
     * این متد یک متن خبری را می‌گیرد و یک عدد بین -1 تا 1 برمی‌گرداند.
     * -1 یعنی کاملاً منفی، 1 یعنی کاملاً مثبت، 0 یعنی خنثی.
     */
    public static double analyze(String newsText) {
        if (newsText == null || newsText.isEmpty()) {
            return 0.0;
        }

        String lowerText = newsText.toLowerCase();
        int score = 0;
        int wordCount = 0;

        // جدا کردن کلمات متن
        String[] words = lowerText.split("\\W+");

        for (String word : words) {
            if (SENTIMENT_WORDS.containsKey(word)) {
                score += SENTIMENT_WORDS.get(word);
                wordCount++;
            }
        }

        if (wordCount == 0) {
            return 0.0; // هیچ کلمه احساسی پیدا نشد
        }

        // نرمال‌سازی امتیاز بین -1 و 1
        double normalizedScore = (double) score / wordCount;
        return Math.max(-1.0, Math.min(1.0, normalizedScore));
    }
}
