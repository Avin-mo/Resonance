package ui;


import model.Entry;
import model.Journal;
import model.Statistics;
import persistence.JsonReader;
import persistence.JsonWriter;
import persistence.CsvExporter;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JournalGUI extends JFrame {
    private static final String JSON_STORE = "./data/journal.json";
    private Journal journal;
    private JsonWriter jsonWriter;
    private JsonReader jsonReader;
    private boolean journalSaved = true;

    private DefaultListModel<String> entryListModel;
    private JList<String> entryJList;

    // EFFECTS: constructs the GUI window, initializes components, loads journal
    // into memory,
    // and sets up the window closing behavior.
    public JournalGUI() {
        super("Resonance - Music Mood Journal");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        journal = new Journal();
        jsonWriter = new JsonWriter(JSON_STORE);
        jsonReader = new JsonReader(JSON_STORE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleExit();
            }
        });

        initializePanels();
        setVisible(true);
    }

    // REQUIRES: label is not null or empty, action is not null
    // EFFECTS: creates a JButton with the given label and associates it with the
    // provided action.
    // When the button is clicked, the action is executed.
    private JButton createButton(String label, Runnable action) {
        JButton button = new JButton(label);
        button.addActionListener(e -> action.run());
        return button;
    }

    // MODIFIES: this
    // EFFECTS: initializes the main panel layout, adds image on bottom left, 
    // scrollable journal list center, and buttons bottom right
    private void initializePanels() {
        JPanel panel = new JPanel(new BorderLayout());

        entryListModel = new DefaultListModel<>();
        entryJList = new JList<>(entryListModel);
        JScrollPane scrollPane = new JScrollPane(entryJList);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());

    
        // CITATION: image taken from: https://i.pinimg.com/736x/77/38/51/77385192ae496dbf0b36371e14b563ef.jpg
        JLabel imageLabel = createImageLabel("src/main/resources/photo.png");
        bottomPanel.add(imageLabel, BorderLayout.WEST);

        JPanel buttons = createButtonPanel();
        bottomPanel.add(buttons, BorderLayout.CENTER);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        add(panel);
    }

    // REQUIRES: valid imagePath that exists in the file system
    // EFFECTS: creates and returns a JLabel with a scaled image
    private JLabel createImageLabel(String imagePath) {
        ImageIcon icon = new ImageIcon(imagePath);

        Image scaledImage = icon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        ImageIcon scaledIcon = new ImageIcon(scaledImage);

        JLabel label = new JLabel(scaledIcon);
        label.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Add padding
        return label;
    }



    // MODIFIES: this
    // EFFECTS: creates and returns a panel containing all functional buttons for
    // the GUI.
    // Each button is labeled and connected to its corresponding action.
    private JPanel createButtonPanel() {
        JPanel buttons = new JPanel(new GridLayout(8, 3));
        
        // Entry Management
        buttons.add(createButton("Add Entry", this::addEntry));
        buttons.add(createButton("Remove Entry", this::removeEntry));
        buttons.add(createButton("View Details", this::viewEntryDetails));
        
        // Update Fields
        buttons.add(createButton("Update Title", this::updateEntryTitle));
        buttons.add(createButton("Update Artist", this::updateEntryArtist));
        buttons.add(createButton("Update Date", this::updateEntryDate));
        buttons.add(createButton("Update Mood", this::updateEntryMood));
        buttons.add(createButton("Add Notes", this::addNotes));
        buttons.add(createButton("Set Rating", this::setRating));
        
        // Tags & Favorites
        buttons.add(createButton("Manage Tags", this::manageTags));
        buttons.add(createButton("Toggle Favorite", this::toggleFavorite));
        buttons.add(createButton("View Favorites", this::viewFavorites));
        
        // Filtering & Search
        buttons.add(createButton("View All", this::refreshList));
        buttons.add(createButton("Filter by Title", this::filterByTitle));
        buttons.add(createButton("Filter by Artist", this::filterByArtist));
        buttons.add(createButton("Filter by Date", this::filterByDate));
        buttons.add(createButton("Filter by Mood", this::filterByMood));
        buttons.add(createButton("Advanced Search", this::advancedSearch));
        
        // Statistics & Export
        buttons.add(createButton("Statistics", this::showStatistics));
        buttons.add(createButton("Export CSV", this::exportToCsv));
        
        // Save/Load
        buttons.add(createButton("Save Journal", this::saveJournal));
        buttons.add(createButton("Load Journal", this::loadJournal));
        
        return buttons;
    }

    // MODIFIES: this
    // EFFECTS: if journal is unsaved, prompts the user to optionally save changes;
    // exits the application unless cancelled.
    private void handleExit() {
        if (!journalSaved) {
            int option = JOptionPane.showConfirmDialog(this,
                    "You have unsaved changes. Would you like to save before exiting?",
                    "Unsaved Changes",
                    JOptionPane.YES_NO_CANCEL_OPTION);

            if (option == JOptionPane.CANCEL_OPTION) {
                return;
            } else if (option == JOptionPane.YES_OPTION) {
                saveJournal();
            }
        }
        printEventLog();
        dispose();
    }

    // REQUIRES: EventLog has been populated with events during the program's
    // execution
    // MODIFIES: none
    // EFFECTS: prints all events in the EventLog to the console in the order they
    // were logged
    private void printEventLog() {
        for (model.Event e : model.EventLog.getInstance()) {
            System.out.println(e.getDate() + " → " + e.getDescription());
        }
    }    

    // REQUIRES: valid user input through dialogs for title, artist, date, and mood
    // MODIFIES: this, journal
    // EFFECTS: adds a new entry to the journal and updates the display; shows error
    // if input is invalid
    private void addEntry() {
        String title = JOptionPane.showInputDialog(this, "Enter song title:");
        if (title == null || title.trim().isEmpty()) {
            return;
        }
        
        String artist = JOptionPane.showInputDialog(this, "Enter artist:");
        if (artist == null || artist.trim().isEmpty()) {
            return;
        }
        
        String dateStr = JOptionPane.showInputDialog(this, "Enter date (YYYY-MM-DD):", 
                                                      LocalDate.now().toString());
        if (dateStr == null) {
            return;
        }
        
        String moodStr = JOptionPane.showInputDialog(this, 
            "Enter mood (HAPPY, SAD, CALM, ANGRY, EXCITED):", "HAPPY");
        if (moodStr == null) {
            return;
        }

        try {
            LocalDate date = LocalDate.parse(dateStr);
            Entry.Mood mood = Entry.Mood.valueOf(moodStr.toUpperCase());
            
            // Optional fields
            String notes = JOptionPane.showInputDialog(this, "Enter notes (optional):");
            String ratingStr = JOptionPane.showInputDialog(this, "Enter rating 1-5 (optional, 0 to skip):", "0");
            int rating = 0;
            if (ratingStr != null && !ratingStr.trim().isEmpty()) {
                rating = Integer.parseInt(ratingStr);
                if (rating < 0 || rating > 5) {
                    rating = 0;
                }
            }
            
            Entry entry = new Entry(title, artist, date, mood, notes, rating, new ArrayList<>(), false);
            journal.addEntry(entry);
            journalSaved = false;
            refreshList();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid input. Entry not added: " + e.getMessage(), 
                                        "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // REQUIRES: a journal entry to be selected
    // MODIFIES: this, journal
    // EFFECTS: removes the selected entry from the journal and updates the display;
    // shows warning if no entry is selected
    private void removeEntry() {
        int index = entryJList.getSelectedIndex();
        if (index != -1) {
            Entry toRemove = journal.getAllEntries().get(index);
            journal.removeEntry(toRemove);
            journalSaved = false;
            refreshList();
        } else {
            JOptionPane.showMessageDialog(this, "Please select an entry to remove.", "No selection",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    // REQUIRES: a journal entry to be selected and a valid new title input
    // MODIFIES: this, journal
    // EFFECTS: updates the title of the selected entry; shows warning if no entry
    // is selected
    private void updateEntryTitle() {
        int index = entryJList.getSelectedIndex();
        if (index != -1) {
            Entry entry = journal.getAllEntries().get(index);
            String newTitle = JOptionPane.showInputDialog(this, "Enter new title:", entry.getSongName());
            if (newTitle != null && !newTitle.isBlank()) {
                entry.updateSongTitle(newTitle);
                journalSaved = false;
                refreshList();
            }
        } else {
            JOptionPane
                    .showMessageDialog(this, "Please select an entry to update.", "No selection",
                            JOptionPane.WARNING_MESSAGE);
        }
    }

    // REQUIRES: a journal entry to be selected and a valid new artist input
    // MODIFIES: this, journal
    // EFFECTS: updates the artist of the selected entry; shows warning if no entry
    // is selected
    private void updateEntryArtist() {
        int index = entryJList.getSelectedIndex();
        if (index != -1) {
            Entry entry = journal.getAllEntries().get(index);
            String newArtist = JOptionPane.showInputDialog(this, "Enter new artist:", entry.getSongArtist());
            if (newArtist != null && !newArtist.isBlank()) {
                entry.updateSongArtist(newArtist);
                journalSaved = false;
                refreshList();
            }
        } else {
            JOptionPane
                    .showMessageDialog(this, "Please select an entry to update.", "No selection",
                            JOptionPane.WARNING_MESSAGE);
        }
    }

    // REQUIRES: a journal entry to be selected and a valid new date input
    // MODIFIES: this, journal
    // EFFECTS: updates the date of the selected entry; shows warning if no entry is
    // selected
    private void updateEntryDate() {
        int index = entryJList.getSelectedIndex();
        if (index != -1) {
            Entry entry = journal.getAllEntries().get(index);
            String newDateStr = JOptionPane.showInputDialog(this, "Enter new date (YYYY-MM-DD):",
                    entry.getDate().toString());
            try {
                LocalDate newDate = LocalDate.parse(newDateStr);
                entry.updateDate(newDate);
                journalSaved = false;
                refreshList();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Invalid date format.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an entry to update.", "No selection",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    // REQUIRES: a journal entry to be selected and a valid new mood input
    // MODIFIES: this, journal
    // EFFECTS: updates the mood of the selected entry; shows warning if no entry is
    // selected
    private void updateEntryMood() {
        int index = entryJList.getSelectedIndex();
        if (index != -1) {
            Entry entry = journal.getAllEntries().get(index);
            String newMoodStr = JOptionPane.showInputDialog(this, "Enter new mood (HAPPY, SAD, CALM, ANGRY, EXCITED):",
                    entry.getMood().toString());
            try {
                Entry.Mood newMood = Entry.Mood.valueOf(newMoodStr.toUpperCase());
                entry.updateMood(newMood);
                journalSaved = false;
                refreshList();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Invalid mood.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an entry to update.", "No selection",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    // MODIFIES: this
    // EFFECTS: filters and displays entries with matching song title
    private void filterByTitle() {
        String title = JOptionPane.showInputDialog(this, "Enter song title to filter by:");
        if (title != null) {
            displayFilteredEntries(journal.getEnteriesBySongTitle(title));
        }
    }

    // MODIFIES: this
    // EFFECTS: filters and displays entries with matching song artist
    private void filterByArtist() {
        String artist = JOptionPane.showInputDialog(this, "Enter artist to filter by:");
        if (artist != null) {
            displayFilteredEntries(journal.getEnteriesBySongArtist(artist));
        }
    }

    // MODIFIES: this
    // EFFECTS: filters and displays entries with matching date
    private void filterByDate() {
        String dateStr = JOptionPane.showInputDialog(this, "Enter date to filter by (YYYY-MM-DD):");
        try {
            LocalDate date = LocalDate.parse(dateStr);
            displayFilteredEntries(journal.getEnteriesByDate(date));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid date.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // MODIFIES: this
    // EFFECTS: filters and displays entries with matching mood
    private void filterByMood() {
        String moodStr = JOptionPane.showInputDialog(this,
                "Enter mood to filter by (HAPPY, SAD, CALM, ANGRY, EXCITED):");
        try {
            Entry.Mood mood = Entry.Mood.valueOf(moodStr.toUpperCase());
            displayFilteredEntries(journal.getEnteriesByMood(mood));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid mood.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // REQUIRES: entries is not null
    // MODIFIES: this
    // EFFECTS: displays the provided entries in the GUI list
    private void displayFilteredEntries(java.util.List<Entry> entries) {
        entryListModel.clear();
        for (Entry e : entries) {
            entryListModel.addElement(formatEntry(e));
        }
    }

    // MODIFIES: this, file system
    // EFFECTS: saves journal to file specified by JSON_STORE; shows error if file
    // is not found
    private void saveJournal() {
        try {
            jsonWriter.open();
            jsonWriter.write(journal);
            jsonWriter.close();
            journalSaved = true;
            JOptionPane.showMessageDialog(this, "Journal saved successfully.");
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Unable to write to file.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // MODIFIES: this, journal
    // EFFECTS: loads journal from file specified by JSON_STORE; shows error if file
    // is not readable
    private void loadJournal() {
        try {
            journal = jsonReader.read();
            journalSaved = true;
            refreshList();
            JOptionPane.showMessageDialog(this, "Journal loaded successfully.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Unable to read from file.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // MODIFIES: this
    // EFFECTS: updates the displayed entry list with all current entries from the
    // journal
    private void refreshList() {
        entryListModel.clear();
        for (Entry e : journal.getAllEntries()) {
            entryListModel.addElement(formatEntry(e));
        }
    }

    // REQUIRES: e is not null
    // EFFECTS: returns a formatted string version of the entry
    private String formatEntry(Entry e) {
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(e.getId());
        if (e.isFavorite()) {
            sb.append(" ⭐");
        }
        sb.append(" | \"").append(e.getSongName()).append("\"");
        sb.append(" by ").append(e.getSongArtist());
        sb.append(" on ").append(e.getDate());
        sb.append(" | Mood: ").append(e.getMood());
        if (e.getRating() > 0) {
            sb.append(" | Rating: ").append("★".repeat(e.getRating()));
        }
        if (!e.getTags().isEmpty()) {
            sb.append(" | Tags: ").append(String.join(", ", e.getTags()));
        }
        return sb.toString();
    }

    // REQUIRES: a journal entry to be selected
    // EFFECTS: displays detailed information about the selected entry
    private void viewEntryDetails() {
        int index = entryJList.getSelectedIndex();
        if (index != -1) {
            Entry entry = journal.getAllEntries().get(index);
            StringBuilder details = new StringBuilder();
            details.append("=== ENTRY DETAILS ===\n\n");
            details.append("ID: ").append(entry.getId()).append("\n");
            details.append("Song: \"").append(entry.getSongName()).append("\"\n");
            details.append("Artist: ").append(entry.getSongArtist()).append("\n");
            details.append("Date: ").append(entry.getDate()).append("\n");
            details.append("Mood: ").append(entry.getMood()).append("\n");
            details.append("Rating: ");
            if (entry.getRating() > 0) {
                details.append("★".repeat(entry.getRating())).append(" (").append(entry.getRating()).append("/5)");
            } else {
                details.append("Not rated");
            }
            details.append("\n");
            details.append("Favorite: ").append(entry.isFavorite() ? "Yes ⭐" : "No").append("\n");
            details.append("Tags: ");
            if (entry.getTags().isEmpty()) {
                details.append("None");
            } else {
                details.append(String.join(", ", entry.getTags()));
            }
            details.append("\n\n");
            details.append("Notes:\n");
            details.append(entry.getNotes().isEmpty() ? "(No notes)" : entry.getNotes());
            
            JOptionPane.showMessageDialog(this, details.toString(), "Entry Details", 
                                         JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Please select an entry to view.", "No selection",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    // REQUIRES: a journal entry to be selected
    // MODIFIES: this, journal
    // EFFECTS: allows user to add or edit notes for the selected entry
    private void addNotes() {
        int index = entryJList.getSelectedIndex();
        if (index != -1) {
            Entry entry = journal.getAllEntries().get(index);
            JTextArea textArea = new JTextArea(entry.getNotes(), 10, 30);
            textArea.setLineWrap(true);
            textArea.setWrapStyleWord(true);
            JScrollPane scrollPane = new JScrollPane(textArea);
            
            int option = JOptionPane.showConfirmDialog(this, scrollPane, "Edit Notes", 
                                                      JOptionPane.OK_CANCEL_OPTION);
            if (option == JOptionPane.OK_OPTION) {
                entry.updateNotes(textArea.getText());
                journalSaved = false;
                refreshList();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an entry to edit.", "No selection",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    // REQUIRES: a journal entry to be selected
    // MODIFIES: this, journal
    // EFFECTS: allows user to set rating for the selected entry
    private void setRating() {
        int index = entryJList.getSelectedIndex();
        if (index != -1) {
            Entry entry = journal.getAllEntries().get(index);
            String[] options = {"0 - Not rated", "1 - ★", "2 - ★★", "3 - ★★★", "4 - ★★★★", "5 - ★★★★★"};
            int currentRating = entry.getRating();
            
            int choice = JOptionPane.showOptionDialog(this, 
                "Select rating for \"" + entry.getSongName() + "\":",
                "Set Rating",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[currentRating]);
            
            if (choice >= 0) {
                entry.updateRating(choice);
                journalSaved = false;
                refreshList();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an entry to rate.", "No selection",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    // REQUIRES: a journal entry to be selected
    // MODIFIES: this, journal
    // EFFECTS: allows user to manage tags for the selected entry
    private void manageTags() {
        int index = entryJList.getSelectedIndex();
        if (index != -1) {
            Entry entry = journal.getAllEntries().get(index);
            String[] options = {"Add Tag", "Remove Tag", "View Tags"};
            int choice = JOptionPane.showOptionDialog(this,
                "Manage tags for \"" + entry.getSongName() + "\"",
                "Tag Management",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);
            
            if (choice == 0) { // Add Tag
                String tag = JOptionPane.showInputDialog(this, "Enter tag to add:");
                if (tag != null && !tag.trim().isEmpty()) {
                    entry.addTag(tag.trim());
                    journalSaved = false;
                    refreshList();
                }
            } else if (choice == 1) { // Remove Tag
                List<String> tags = entry.getTags();
                if (tags.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No tags to remove.", "Info", 
                                                JOptionPane.INFORMATION_MESSAGE);
                } else {
                    String[] tagArray = tags.toArray(new String[0]);
                    String selected = (String) JOptionPane.showInputDialog(this,
                        "Select tag to remove:",
                        "Remove Tag",
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        tagArray,
                        tagArray[0]);
                    if (selected != null) {
                        entry.removeTag(selected);
                        journalSaved = false;
                        refreshList();
                    }
                }
            } else if (choice == 2) { // View Tags
                List<String> tags = entry.getTags();
                String message = tags.isEmpty() ? "No tags." : "Tags: " + String.join(", ", tags);
                JOptionPane.showMessageDialog(this, message, "Tags", JOptionPane.INFORMATION_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select an entry to manage.", "No selection",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    // REQUIRES: a journal entry to be selected
    // MODIFIES: this, journal
    // EFFECTS: toggles favorite status of the selected entry
    private void toggleFavorite() {
        int index = entryJList.getSelectedIndex();
        if (index != -1) {
            Entry entry = journal.getAllEntries().get(index);
            entry.toggleFavorite();
            journalSaved = false;
            refreshList();
        } else {
            JOptionPane.showMessageDialog(this, "Please select an entry to favorite.", "No selection",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    // MODIFIES: this
    // EFFECTS: displays all favorite entries
    private void viewFavorites() {
        displayFilteredEntries(journal.getFavoriteEntries());
    }

    // MODIFIES: this
    // EFFECTS: performs advanced search with multiple criteria
    private void advancedSearch() {
        JPanel searchPanel = new JPanel(new GridLayout(6, 2));
        
        JTextField titleField = new JTextField();
        JTextField artistField = new JTextField();
        JComboBox<Entry.Mood> moodCombo = new JComboBox<>(Entry.Mood.values());
        moodCombo.insertItemAt(null, 0);
        moodCombo.setSelectedIndex(0);
        JTextField tagField = new JTextField();
        JSpinner ratingSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 5, 1));
        JCheckBox favoriteCheck = new JCheckBox("Favorites only");
        
        searchPanel.add(new JLabel("Song Title:"));
        searchPanel.add(titleField);
        searchPanel.add(new JLabel("Artist:"));
        searchPanel.add(artistField);
        searchPanel.add(new JLabel("Mood:"));
        searchPanel.add(moodCombo);
        searchPanel.add(new JLabel("Tag:"));
        searchPanel.add(tagField);
        searchPanel.add(new JLabel("Min Rating:"));
        searchPanel.add(ratingSpinner);
        searchPanel.add(new JLabel(""));
        searchPanel.add(favoriteCheck);
        
        int option = JOptionPane.showConfirmDialog(this, searchPanel, "Advanced Search",
                                                   JOptionPane.OK_CANCEL_OPTION);
        
        if (option == JOptionPane.OK_OPTION) {
            String title = titleField.getText().trim().isEmpty() ? null : titleField.getText().trim();
            String artist = artistField.getText().trim().isEmpty() ? null : artistField.getText().trim();
            Entry.Mood mood = (Entry.Mood) moodCombo.getSelectedItem();
            String tag = tagField.getText().trim().isEmpty() ? null : tagField.getText().trim();
            Integer minRating = (Integer) ratingSpinner.getValue() > 0 ? (Integer) ratingSpinner.getValue() : null;
            Boolean favoriteOnly = favoriteCheck.isSelected() ? true : null;
            
            displayFilteredEntries(journal.advancedSearch(title, artist, mood, tag, minRating, favoriteOnly));
        }
    }

    // MODIFIES: this
    // EFFECTS: displays statistics in a dialog
    private void showStatistics() {
        Statistics stats = new Statistics(journal);
        String summary = stats.getSummary();
        
        JTextArea textArea = new JTextArea(summary, 20, 40);
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(textArea);
        
        JOptionPane.showMessageDialog(this, scrollPane, "Journal Statistics", 
                                     JOptionPane.INFORMATION_MESSAGE);
    }

    // MODIFIES: file system
    // EFFECTS: exports journal to CSV file
    private void exportToCsv() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export to CSV");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("CSV Files", "csv"));
        fileChooser.setSelectedFile(new java.io.File("journal_export.csv"));
        
        int userSelection = fileChooser.showSaveDialog(this);
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            try {
                String filePath = fileChooser.getSelectedFile().getAbsolutePath();
                if (!filePath.toLowerCase().endsWith(".csv")) {
                    filePath += ".csv";
                }
                CsvExporter exporter = new CsvExporter(filePath);
                exporter.export(journal);
                JOptionPane.showMessageDialog(this, "Journal exported successfully to:\n" + filePath,
                                            "Export Successful", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error exporting to CSV: " + e.getMessage(),
                                            "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // EFFECTS: Main method to launch the GUI application.
    public static void main(String[] args) {
        new JournalGUI();
    }
}
