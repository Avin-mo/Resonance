package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Provides statistical analysis and insights for a Journal.
 */
public class Statistics {
    private Journal journal;

    // EFFECTS: creates a Statistics object for the given journal
    public Statistics(Journal journal) {
        this.journal = journal;
    }

    // EFFECTS: returns a formatted summary of all statistics
    public String getSummary() {
        StringBuilder summary = new StringBuilder();
        summary.append("=== JOURNAL STATISTICS ===\n\n");
        summary.append("Total Entries: ").append(journal.getTotalEntries()).append("\n");
        summary.append("Favorite Entries: ").append(journal.getFavoriteCount()).append("\n");
        summary.append("Average Rating: ").append(String.format("%.2f", journal.getAverageRating())).append("\n");
        summary.append("Most Listened Artist: ").append(journal.getMostListenedArtist()).append("\n\n");
        
        summary.append("=== MOOD DISTRIBUTION ===\n");
        Map<Entry.Mood, Integer> moodDist = journal.getMoodDistribution();
        for (Entry.Mood mood : Entry.Mood.values()) {
            int count = moodDist.getOrDefault(mood, 0);
            summary.append(mood).append(": ").append(count).append("\n");
        }
        summary.append("\n");
        
        summary.append("=== TOP ARTISTS ===\n");
        Map<String, Integer> artistCounts = journal.getArtistPlayCounts();
        List<Map.Entry<String, Integer>> topArtists = artistCounts.entrySet().stream()
            .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
            .limit(5)
            .collect(Collectors.toList());
        
        for (int i = 0; i < topArtists.size(); i++) {
            Map.Entry<String, Integer> entry = topArtists.get(i);
            summary.append((i + 1)).append(". ").append(entry.getKey())
                   .append(" (").append(entry.getValue()).append(" plays)\n");
        }
        
        return summary.toString();
    }

    // EFFECTS: returns entries from the last N days
    public ArrayList<Entry> getRecentEntries(int days) {
        LocalDate cutoff = LocalDate.now().minusDays(days);
        return journal.getAllEntries().stream()
            .filter(e -> e.getDate().isAfter(cutoff) || e.getDate().isEqual(cutoff))
            .sorted((a, b) -> b.getDate().compareTo(a.getDate()))
            .collect(Collectors.toCollection(ArrayList::new));
    }

    // EFFECTS: returns entries from a specific month and year
    public ArrayList<Entry> getEntriesByMonth(int year, int month) {
        return journal.getAllEntries().stream()
            .filter(e -> e.getDate().getYear() == year && e.getDate().getMonthValue() == month)
            .sorted((a, b) -> b.getDate().compareTo(a.getDate()))
            .collect(Collectors.toCollection(ArrayList::new));
    }

    // EFFECTS: returns a map of months to entry counts for the given year
    public Map<Integer, Integer> getMonthlyDistribution(int year) {
        Map<Integer, Integer> distribution = new HashMap<>();
        for (int month = 1; month <= 12; month++) {
            distribution.put(month, getEntriesByMonth(year, month).size());
        }
        return distribution;
    }

    // EFFECTS: returns the most common mood
    public Entry.Mood getMostCommonMood() {
        Map<Entry.Mood, Integer> moodDist = journal.getMoodDistribution();
        if (moodDist.isEmpty()) {
            return null;
        }
        return moodDist.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse(null);
    }

    // EFFECTS: returns entries with the highest ratings
    public ArrayList<Entry> getTopRatedEntries(int limit) {
        return journal.getAllEntries().stream()
            .filter(e -> e.getRating() > 0)
            .sorted((a, b) -> Integer.compare(b.getRating(), a.getRating()))
            .limit(limit)
            .collect(Collectors.toCollection(ArrayList::new));
    }
}

