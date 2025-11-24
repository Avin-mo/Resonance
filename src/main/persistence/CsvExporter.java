package persistence;

import model.Entry;
import model.Journal;

import java.io.FileWriter;
import java.io.IOException;

/**
 * Exports Journal data to CSV format.
 */
public class CsvExporter {
    private String destination;

    // EFFECTS: constructs exporter to write to destination file
    public CsvExporter(String destination) {
        this.destination = destination;
    }

    // MODIFIES: file system
    // EFFECTS: exports journal entries to CSV file
    public void export(Journal journal) throws IOException {
        try (FileWriter writer = new FileWriter(destination)) {
            // Write CSV header
            writer.append("ID,Song Title,Artist,Date,Mood,Rating,Notes,Is Favorite,Tags\n");
            
            // Write entries
            for (Entry entry : journal.getAllEntries()) {
                writer.append(String.valueOf(entry.getId())).append(",");
                writer.append(escapeCsv(entry.getSongName())).append(",");
                writer.append(escapeCsv(entry.getSongArtist())).append(",");
                writer.append(entry.getDate().toString()).append(",");
                writer.append(entry.getMood().toString()).append(",");
                writer.append(String.valueOf(entry.getRating())).append(",");
                writer.append(escapeCsv(entry.getNotes())).append(",");
                writer.append(entry.isFavorite() ? "Yes" : "No").append(",");
                writer.append(escapeCsv(String.join(";", entry.getTags()))).append("\n");
            }
        }
    }

    // EFFECTS: escapes special characters in CSV fields
    private String escapeCsv(String field) {
        if (field == null) {
            return "";
        }
        // If field contains comma, quote, or newline, wrap in quotes and escape quotes
        if (field.contains(",") || field.contains("\"") || field.contains("\n")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }
}

