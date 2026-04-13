package se.su.ovning2;

import java.util.Collection;
import java.util.Objects;
import java.util.Set;

public class Recording implements Comparable<Recording> {
  private final int year;
  private final String artist;
  private final String title;
  private final String type;
  private final Set<String> genre;

  public Recording(String title, String artist, int year, String type, Set<String> genre) {
    this.title = title;
    this.year = year;
    this.artist = artist;
    this.type = type;
    this.genre = genre;
  }

  public String getArtist() {
    return artist;
  }

  public Collection<String> getGenre() {
    return genre;
  }

  public String getTitle() {
    return title;
  }

  public String getType() {
    return type;
  }

  public int getYear() {
    return year;
  }

  @Override
  public String toString() {
    return String.format("{ %s | %s | %s | %d | %s }", artist, title, genre, year, type);
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) return true;
    if (obj == null || getClass() != obj.getClass()) return false;

    Recording other = (Recording) obj;
    return year == other.year
            && Objects.equals(title, other.title)
            && Objects.equals(artist, other.artist);
  }

  @Override
  public int hashCode() {
    return Objects.hash(year, title,artist);
  }

  @Override
  public int compareTo(Recording other) {
    int cmp = title.compareTo(other.title);
    if (cmp != 0) return cmp;

    cmp = artist.compareTo(other.artist);
    if (cmp != 0) return cmp;

    return Integer.compare(year, other.year);
  }
}
