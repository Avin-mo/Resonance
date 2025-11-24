# Resonance
### A personal app to log and reflect on your music and mood

**Resonance** is a comprehensive desktop application that helps users capture and reflect on their daily listening habits.  
Each entry records the song, artist, mood, date, personal notes, ratings, tags, and favorite status, creating a meaningful journal of how music accompanies their lives. Over time, users can browse, search, analyze, and export their entries with powerful filtering and statistics features.

This app is designed for anyone who enjoys journaling, loves music, treasures memories, or wants to track their life through the lens of the songs they listen to.

I chose this project because music is a big part of my daily life, I'm almost always listening to something, and certain periods of my life are deeply tied to the music I was into at the time. For example, when I think back to summer 2018, the songs I listened to then immediately bring back the mood and memories of that time. Until now, I've kept these notes in a generic notes app, but I wanted to create something more intentional and personal, a journal made specifically for preserving memories through music.

## Key Features

- **Rich Entry Management**: Add entries with song title, artist, date, mood, personal notes, ratings (1-5 stars), tags, and favorite status
- **Advanced Search**: Search across multiple criteria simultaneously (title, artist, mood, tags, rating, favorites)
- **Statistics Dashboard**: View comprehensive analytics including:
  - Total entries and favorite count
  - Average rating across all entries
  - Most listened artists
  - Mood distribution
  - Top 5 artists by play count
- **Tag System**: Organize entries with custom tags/categories
- **Favorites**: Mark and filter favorite entries
- **Rating System**: Rate songs from 1-5 stars
- **Personal Notes**: Add detailed reflections and thoughts about each song
- **Export Functionality**: Export your journal to CSV format for external analysis
- **Persistent Storage**: Save and load your journal in JSON format


## User Stories

### Core Functionality
- As a user, I want to be able to add multiple journal entries to my music journal and specify the song title, artist, mood, and date.
- As a user, I want to be able to remove multiple journal entries.
- As a user, I want to be able to update a specific category of every journal entry; including song title, artist, mood, and date.
- As a user, I want to be able to filter and view my journal entries by categories; including song title, artist, mood, and date.
- As a user, I want to be given the option to save my journal to a chosen file.
- As a user, I want to be given the option to import my journal from a file.
- As a user, I want to be reminded to save my journal (if I want to) before closing the app.

### Enhanced Features
- As a user, I want to add personal notes and reflections to each entry.
- As a user, I want to rate songs from 1-5 stars to track my favorites.
- As a user, I want to add tags to entries for better organization.
- As a user, I want to mark entries as favorites and view all favorites.
- As a user, I want to perform advanced searches across multiple criteria simultaneously.
- As a user, I want to view statistics about my listening habits (most listened artists, mood trends, etc.).
- As a user, I want to export my journal data to CSV format for external analysis.

## Instructions for End User:

### Basic Operations
- **Add Entry**: Click "Add Entry" and fill in the song title, artist, mood, and date. You can optionally add notes and a rating (1-5 stars).
- **Remove Entry**: Select an entry from the list and click "Remove Entry".
- **View Entry Details**: Select an entry and click "View Details" to see all information including notes, rating, tags, and favorite status.
- **Save Journal**: Click "Save Journal" to save your data to a JSON file.
- **Load Journal**: Click "Load Journal" to load previously saved data.

### Updating Entries
- **Update Title**: Select an entry and click "Update Title", then enter the new title.
- **Update Artist**: Select an entry and click "Update Artist", then enter the new artist.
- **Update Date**: Select an entry and click "Update Date", then enter the new date (YYYY-MM-DD).
- **Update Mood**: Select an entry and click "Update Mood", then select from HAPPY, SAD, CALM, ANGRY, or EXCITED.
- **Add Notes**: Select an entry and click "Add Notes" to add or edit personal reflections.
- **Set Rating**: Select an entry and click "Set Rating" to rate it from 1-5 stars (or 0 for unrated).

### Tags and Favorites
- **Manage Tags**: Select an entry and click "Manage Tags" to add or remove tags. Tags help organize entries by genre, occasion, or any custom category.
- **Toggle Favorite**: Select an entry and click "Toggle Favorite" to mark/unmark it as a favorite. Favorites are displayed with a ⭐ icon.
- **View Favorites**: Click "View Favorites" to see all your favorite entries.

### Filtering and Search
- **Filter by Title**: Click "Filter by Title" and enter a song title to filter entries.
- **Filter by Artist**: Click "Filter by Artist" and enter an artist name to filter entries.
- **Filter by Date**: Click "Filter by Date" and enter a date (YYYY-MM-DD) to filter entries.
- **Filter by Mood**: Click "Filter by Mood" and select a mood to filter entries.
- **Advanced Search**: Click "Advanced Search" to search across multiple criteria simultaneously (title, artist, mood, tags, minimum rating, favorites only).
- **View All**: Click "View All" to display all entries after filtering.

### Statistics and Export
- **Statistics**: Click "Statistics" to view comprehensive analytics including:
  - Total entries and favorite count
  - Average rating
  - Most listened artist
  - Mood distribution
  - Top 5 artists by play count
- **Export CSV**: Click "Export CSV" to export your journal data to a CSV file for external analysis (e.g., in Excel or data analysis tools).

## Technical Features

- **Object-Oriented Design**: Clean separation of concerns with model, persistence, and UI layers
- **JSON Persistence**: Automatic saving and loading of journal data
- **Event Logging**: Comprehensive event tracking for debugging and audit trails
- **Data Analytics**: Built-in statistics and analysis capabilities
- **CSV Export**: Data portability for external analysis
- **Advanced Search**: Multi-criteria filtering with Java Streams API
- **Tag System**: Flexible categorization system
- **Rating System**: 1-5 star rating with average calculations
