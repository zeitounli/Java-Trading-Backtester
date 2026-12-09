/**
 * Converts recent BTC prices into a 0-100 market psychology index.
 *
 * <p>The index is based on the Relative Strength Index (RSI): low values map to
 * a calm market, middle values to an anxious market, and high values to a greedy
 * market.</p>
 */
public class PsychologyEngine {

    private static final int DEFAULT_PERIOD = 14;

    /**
     * Calculates the psychology index using the default 14-period RSI.
     *
     * @param recentPrices recent prices ordered from oldest to newest
     * @return a value between 0 (calm) and 100 (greedy)
     */
    public int calculateIndex(double[] recentPrices) {
        return calculateIndex(recentPrices, DEFAULT_PERIOD);
    }

    /**
     * Calculates the psychology index using a configurable RSI period.
     *
     * @param recentPrices recent prices ordered from oldest to newest
     * @param period       number of price changes to include
     * @return a value between 0 (calm) and 100 (greedy)
     */
    public int calculateIndex(double[] recentPrices, int period) {
        if (recentPrices == null || recentPrices.length < 2) {
            return 50;
        }

        int effectivePeriod = Math.min(Math.max(period, 1), recentPrices.length - 1);
        int start = recentPrices.length - effectivePeriod;

        double totalGain = 0.0;
        double totalLoss = 0.0;
        for (int i = start; i < recentPrices.length; i++) {
            double change = recentPrices[i] - recentPrices[i - 1];
            if (change >= 0) {
                totalGain += change;
            } else {
                totalLoss -= change;
            }
        }

        double averageGain = totalGain / effectivePeriod;
        double averageLoss = totalLoss / effectivePeriod;

        if (averageGain == 0.0 && averageLoss == 0.0) {
            return 50;
        }
        if (averageLoss == 0.0) {
            return 100;
        }
        if (averageGain == 0.0) {
            return 0;
        }

        double relativeStrength = averageGain / averageLoss;
        double rsi = 100.0 - (100.0 / (1.0 + relativeStrength));
        return (int) Math.round(Math.max(0.0, Math.min(100.0, rsi)));
    }
}
