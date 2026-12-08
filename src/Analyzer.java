import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Finds the averages, best and worst days, and a few relationships in the
 * typing results. It works with the sessions loaded from the data file.
 *
 * @author Oishani Dey
 * @version 12/5/26
 */
public class Analyzer {
    private final List<TypingSession> sessions;

    /**
     * Keeps its own copy of the results so later list changes do not affect
     * these summaries.
     *
     * @param sessions the typing results to analyze
     */
    public Analyzer(List<TypingSession> sessions) {
        this.sessions = new ArrayList<>(sessions);
    }

    /**
     * Finds the average words per minute across all saved results.
     *
     * @return the average WPM, or NaN if there are no results
     */
    public double getAverageWPM() {
        return sessions.stream().mapToDouble(TypingSession::getWPM).average().orElse(Double.NaN);
    }

    /**
     * Finds the average WPM for one typing category, like baseline or Java.
     *
     * @param category the category to look at
     * @return the average WPM, or NaN if that category has no results
     */
    public double getAverageWPM(String category) {
        return sessions.stream()
                .filter(session -> category != null && session.getCategory().equalsIgnoreCase(category))
                .mapToDouble(TypingSession::getWPM)
                .average()
                .orElse(Double.NaN);
    }

    /**
     * Finds the average accuracy for one typing category.
     *
     * @param category the category to look at
     * @return the average accuracy, or NaN if that category has no results
     */
    public double getAverageAccuracy(String category) {
        return sessions.stream()
                .filter(session -> category != null && session.getCategory().equalsIgnoreCase(category))
                .mapToDouble(TypingSession::getAccuracy)
                .average()
                .orElse(Double.NaN);
    }

    /**
     * Puts results into category groups and finds the average WPM for each.
     *
     * @return a map from each category name to its average WPM
     */
    public Map<String, Double> getAverageWPMByCategory() {
        return sessions.stream().collect(Collectors.groupingBy(
                TypingSession::getCategory,
                TreeMap::new,
                Collectors.averagingDouble(TypingSession::getWPM)));
    }

    /**
     * Puts results into category groups and finds the average accuracy for each.
     *
     * @return a map from each category name to its average accuracy
     */
    public Map<String, Double> getAverageAccuracyByCategory() {
        return sessions.stream().collect(Collectors.groupingBy(
                TypingSession::getCategory,
                TreeMap::new,
                Collectors.averagingDouble(TypingSession::getAccuracy)));
    }

    /**
     * Finds the day with the highest average WPM across its English tests.
     *
     * @return the date and average WPM, or {@code "No data"} if there are no English results
     */
    public String getBestDay() {
        return formatDay(getEnglishDailyAverages().entrySet().stream()
                .max(Map.Entry.comparingByValue()).orElse(null));
    }

    /**
     * Finds the day with the lowest average WPM across its English tests.
     *
     * @return the date and average WPM, or {@code "No data"} if there are no English results
     */
    public String getWorstDay() {
        return formatDay(getEnglishDailyAverages().entrySet().stream()
                .min(Map.Entry.comparingByValue()).orElse(null));
    }

    /**
     * Checks how a few pairs of results move together, using only matching days.
     *
     * @return a map of comparison names to Pearson coefficients; a value is
     *         NaN when there is not enough usable data
     */
    public Map<String, Double> getCorrelations() {
        Map<String, Double> results = new LinkedHashMap<>();
        results.put("Baseline vs hard WPM", correlateCategories("baseline", "hard"));
        results.put("Baseline vs punctuation WPM", correlateCategories("baseline", "punct"));
        results.put("Python vs Java WPM", correlateCategories("Python", "Java"));
        results.put("Day number vs daily average WPM", correlateDayWithAverage());
        return results;
    }

    /**
     * Measures how closely two sets of numbers move together.
     *
     * @param xs values for the first thing being compared
     * @param ys values for the second thing being compared
     * @return a Pearson coefficient from -1 to 1, or NaN if
     *         the lists have different sizes, fewer than two values, or no variation
     */
    public static double pearson(List<Double> xs, List<Double> ys) {
        if (xs.size() != ys.size() || xs.size() < 2) {
            return Double.NaN;
        }

        double sumX = 0;
        double sumY = 0;
        double sumXY = 0;
        double sumX2 = 0;
        double sumY2 = 0;
        for (int i = 0; i < xs.size(); i++) {
            double x = xs.get(i);
            double y = ys.get(i);
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumX2 += x * x;
            sumY2 += y * y;
        }

        double count = xs.size();
        double numerator = count * sumXY - sumX * sumY;
        double denominator = Math.sqrt((count * sumX2 - sumX * sumX)
                * (count * sumY2 - sumY * sumY));
        if (denominator == 0) {
            return Double.NaN;
        }
        return numerator / denominator;
    }

    private Map<LocalDate, Double> getEnglishDailyAverages() {
        // Use English results so missing code tests do not skew the daily comparison.
        return sessions.stream()
                .filter(session -> !session.getCategory().equalsIgnoreCase("Python")
                        && !session.getCategory().equalsIgnoreCase("Java"))
                .collect(Collectors.groupingBy(
                        TypingSession::getDate,
                        TreeMap::new,
                        Collectors.averagingDouble(TypingSession::getWPM)));
    }

    private String formatDay(Map.Entry<LocalDate, Double> entry) {
        if (entry == null) {
            return "No data";
        }
        return String.format("%s (%.1f English WPM average)", entry.getKey(), entry.getValue());
    }

    private double correlateCategories(String firstCategory, String secondCategory) {
        Map<LocalDate, Double> first = getCategoryWPM(firstCategory);
        Map<LocalDate, Double> second = getCategoryWPM(secondCategory);
        List<Double> firstValues = new ArrayList<>();
        List<Double> secondValues = new ArrayList<>();

        for (LocalDate date : first.keySet()) {
            if (second.containsKey(date)) {
                firstValues.add(first.get(date));
                secondValues.add(second.get(date));
            }
        }
        return pearson(firstValues, secondValues);
    }

    private Map<LocalDate, Double> getCategoryWPM(String category) {
        Map<LocalDate, Double> values = new HashMap<>();
        for (TypingSession session : sessions) {
            if (session.getCategory().equalsIgnoreCase(category)) {
                values.put(session.getDate(), session.getWPM());
            }
        }
        return values;
    }

    private double correlateDayWithAverage() {
        Map<LocalDate, Double> dailyAverages = getEnglishDailyAverages();
        List<Double> days = new ArrayList<>();
        List<Double> averages = new ArrayList<>();
        for (Map.Entry<LocalDate, Double> entry : dailyAverages.entrySet()) {
            int dayNumber = sessions.stream()
                    .filter(session -> session.getDate().equals(entry.getKey()))
                    .mapToInt(TypingSession::getDayNumber)
                    .min()
                    .orElse(0);
            days.add((double) dayNumber);
            averages.add(entry.getValue());
        }
        return pearson(days, averages);
    }
}