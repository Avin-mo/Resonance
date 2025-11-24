package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import persistence.Writable;

// Represents a single journal entry with a song title, song artist, date, mood,
// notes, rating, tags, and favorite status
public class Entry implements Writable {
    private static int nextEntryId = 1; // tracks id of next account created
    private int id; // entry id
    private String songTitle; // entry name or the song title
    private String songArtist; // song's artist
    private LocalDate date; // date entry
    private Mood mood; // mood entry
    private String notes; // personal notes/reflections about the song
    private int rating; // rating from 1-5 (0 means unrated)
    private List<String> tags; // tags/categories for the entry
    private boolean isFavorite; // whether this entry is marked as favorite

    public enum Mood {
        HAPPY,
        SAD,
        CALM,
        ANGRY,
        EXCITED
    }

    // REQUIRES: songTitle has a non-zero length
    // EFFECTS: creates a journal entry with a date and a song title;
    // account id is a positive integer not assigned to any other account;
    public Entry(String songTitle, String songArtist, LocalDate date, Mood mood) {
        this.id = nextEntryId++;
        this.songTitle = songTitle;
        this.songArtist = songArtist;
        this.date = date;
        this.mood = mood;
        this.notes = "";
        this.rating = 0;
        this.tags = new ArrayList<>();
        this.isFavorite = false;
    }

    // REQUIRES: songTitle has a non-zero length
    // EFFECTS: creates a journal entry with all fields including notes, rating, tags, and favorite status
    public Entry(String songTitle, String songArtist, LocalDate date, Mood mood, 
                 String notes, int rating, List<String> tags, boolean isFavorite) {
        this.id = nextEntryId++;
        this.songTitle = songTitle;
        this.songArtist = songArtist;
        this.date = date;
        this.mood = mood;
        this.notes = notes != null ? notes : "";
        this.rating = rating;
        this.tags = tags != null ? new ArrayList<>(tags) : new ArrayList<>();
        this.isFavorite = isFavorite;
    }

    // REQUIRES: songTitle has a non-zero length
    // MODIFIES: this
    // EFFECTS: updates the entry with the new songTitle
    public void updateSongTitle(String newSongTitle) {
        this.songTitle = newSongTitle;
    }

    // REQUIRES: songArtist has a non-zero length
    // MODIFIES: this
    // EFFECTS: updates the entry with the new songArtist
    public void updateSongArtist(String newSongArtist) {
        this.songArtist = newSongArtist;
    }

    // REQUIRES: date cannot be null
    // MODIFIES: this
    // EFFECTS: updates the entry with the new date
    public void updateDate(LocalDate newDate) {
        this.date = newDate;
    }

    // REQUIRES: mood cannot be null
    // MODIFIES: this
    // EFFECTS: updates the entry with the new mood
    public void updateMood(Mood newMood) {
        this.mood = newMood;
    }

    // MODIFIES: this
    // EFFECTS: updates the notes for this entry
    public void updateNotes(String newNotes) {
        this.notes = newNotes != null ? newNotes : "";
    }

    // REQUIRES: rating is between 0 and 5 (inclusive)
    // MODIFIES: this
    // EFFECTS: updates the rating for this entry
    public void updateRating(int newRating) {
        if (newRating >= 0 && newRating <= 5) {
            this.rating = newRating;
        }
    }

    // MODIFIES: this
    // EFFECTS: adds a tag to this entry if it's not already present
    public void addTag(String tag) {
        if (tag != null && !tag.trim().isEmpty() && !tags.contains(tag.trim())) {
            tags.add(tag.trim());
        }
    }

    // MODIFIES: this
    // EFFECTS: removes a tag from this entry
    public void removeTag(String tag) {
        tags.remove(tag);
    }

    // MODIFIES: this
    // EFFECTS: toggles the favorite status of this entry
    public void toggleFavorite() {
        this.isFavorite = !this.isFavorite;
    }

    // MODIFIES: this
    // EFFECTS: sets the favorite status of this entry
    public void setFavorite(boolean favorite) {
        this.isFavorite = favorite;
    }

    // EFFECTS: returns entry id
    public int getId() {
        return id;
    }

    // EFFECTS: returns song name of the entry
    public String getSongName() {
        return songTitle;
    }

    // EFFECTS: returns song artist of the entry
    public String getSongArtist() {
        return songArtist;
    }

    // EFFECTS: returns date of the entery
    public LocalDate getDate() {
        return date;
    }

    // EFFECTS: returns mood of the entry
    public Mood getMood() {
        return mood;
    }

    // EFFECTS: returns notes for this entry
    public String getNotes() {
        return notes;
    }

    // EFFECTS: returns rating for this entry (0-5, 0 means unrated)
    public int getRating() {
        return rating;
    }

    // EFFECTS: returns a copy of the tags list
    public List<String> getTags() {
        return new ArrayList<>(tags);
    }

    // EFFECTS: returns whether this entry is marked as favorite
    public boolean isFavorite() {
        return isFavorite;
    }

    // CITATION: part of this code was insipired by CPSC 210 JsonSerializationDemo
    @Override
    public JSONObject toJson() {
        JSONObject json = new JSONObject();
        json.put("id", id);
        json.put("songTitle", songTitle);
        json.put("songArtist", songArtist);
        json.put("date", date);
        json.put("mood", mood);
        json.put("notes", notes);
        json.put("rating", rating);
        json.put("isFavorite", isFavorite);
        json.put("tags", tagsToJson());
        return json;
    }

    // EFFECTS: returns tags as a JSON array
    private JSONArray tagsToJson() {
        JSONArray jsonArray = new JSONArray();
        for (String tag : tags) {
            jsonArray.put(tag);
        }
        return jsonArray;
    }
}
