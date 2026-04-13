package se.su.ovning2;

import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toSet;

public class Searcher implements SearchOperations {

  private Collection<String> artists;
  private Collection<String> genres;
  private Collection<String> titles;
  private Map<String, Recording> recordingByName;
  private SortedMap<Integer, Set<Recording>> recordingByYear;
  private Map<String, Set<Recording>> recordingByArtist;
  private Map<Collection<String>, Set<Recording>> recordingByGenre;
  private HashSet<Recording> searchableRecordings;


  public Searcher(Collection<Recording> data) {

    Collection<Recording> recordings = data;
    this.searchableRecordings = new HashSet<>(data);

    this.artists =recordings.stream()
            .map(Recording::getArtist)
            .collect(toSet());
    this.genres = recordings.stream()
            .flatMap(recording -> recording.getGenre().stream())
            .collect(toSet());
    this.titles = recordings.stream()
            .map(Recording::getTitle)
            .collect(toSet());
    this.recordingByName = recordings.stream()
            .collect(Collectors.toMap(
                    Recording::getTitle,
                    recording -> recording,
                    (existing, replacement) -> existing
            ));
    this.recordingByYear = recordings.stream()
            .collect(Collectors.groupingBy(
                    Recording::getYear,
                    TreeMap::new,
                    Collectors.toSet()
            ));

    this.recordingByArtist = recordings.stream()
            .collect(Collectors.groupingBy(Recording::getArtist,
                    Collectors.toSet()));

    this.recordingByGenre = recordings.stream()
            .collect(Collectors.groupingBy(Recording::getGenre,
                    Collectors.toSet()));
  }


  @Override
  public long numberOfArtists() {
    return (long) artists.size();
  }

  @Override
  public long numberOfGenres() {
    return (long) getGenres().size();
  }

  @Override
  public long numberOfTitles() {
    return (long) titles.size();
  }

  @Override
  public boolean doesArtistExist(String name) {
    return artists.contains(name);
  }

  @Override
  public Collection<String> getGenres() {
    return Collections.unmodifiableCollection(genres);
  }

  @Override
  public Recording getRecordingByName(String title) {
    return (Recording) recordingByName.get(title);
  }

  @Override
  public Collection<Recording> getRecordingsAfter(int year) {
    return recordingByYear.tailMap(year)
            .values()
            .stream()
            .flatMap(Collection::stream)
            .collect(Collectors.toUnmodifiableSet());
  }

  @Override
  public SortedSet<Recording> getRecordingsByArtistOrderedByYearAsc(String artist) {
    SortedSet<Recording> result = recordingByArtist
            .getOrDefault(artist, Set.of())
            .stream()
            .collect(Collectors.toCollection(
                    () -> new TreeSet<>(Comparator.comparing(Recording::getYear))
            ));

    return Collections.unmodifiableSortedSet(result);
  }

  @Override
  public Collection<Recording> getRecordingsByGenre(String genre) {
    return recordingByGenre.entrySet().stream()
            .filter(entry -> entry.getKey().contains(genre))
            .map(Map.Entry::getValue)
            .flatMap(Collection::stream)
            .collect(Collectors.toUnmodifiableSet());
  }

  @Override
  public Collection<Recording> getRecordingsByGenreAndYear(String genre, int yearFrom, int yearTo) {
    return getRecordingsByGenre(genre)
            .stream()
            .filter(recording -> recording.getYear() >= yearFrom && recording.getYear()<= yearTo)
            .collect(Collectors.toUnmodifiableSet());
  }

  @Override
  public Collection<Recording> offerHasNewRecordings(Collection<Recording> offered) {
    Collection<Recording> copyOfOffered = new HashSet<>(offered);
    copyOfOffered.removeAll(searchableRecordings);
    return Collections.unmodifiableCollection(copyOfOffered);
  }
}
