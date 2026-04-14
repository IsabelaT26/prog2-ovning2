package se.su.ovning2;

import java.util.*;
import java.util.stream.Collectors;

public class Searcher implements SearchOperations {

  private final Map<String, Recording> recordingByName = new HashMap<>();
  private final SortedMap<Integer, Set<Recording>> recordingByYear = new TreeMap<>();;
  private final Map<String, Set<Recording>> recordingByArtist = new HashMap<>();;
  private final Map<String, Set<Recording>> recordingByGenre = new HashMap<>();
  private final HashSet<Recording> existingRecordings = new HashSet<>();;


  public Searcher(Collection<Recording> data) {
    for (Recording recording : data) {
      existingRecordings.add(recording);

      recordingByName.putIfAbsent(recording.getTitle(), recording);

      recordingByYear
              .computeIfAbsent(recording.getYear(), k -> new HashSet<>())
              .add(recording);

      recordingByArtist
              .computeIfAbsent(recording.getArtist(), k -> new HashSet<>())
              .add(recording);

      for (String genre : recording.getGenre()) {
        recordingByGenre
                .computeIfAbsent(genre, k -> new HashSet<>())
                .add(recording);
      }
    }
  }


  @Override
  public long numberOfArtists() {
    return (long) recordingByArtist.size();
  }

  @Override
  public long numberOfGenres() {
    return (long) getGenres().size();
  }

  @Override
  public long numberOfTitles() {
    return (long) recordingByName.size();
  }

  @Override
  public boolean doesArtistExist(String name) {
    return recordingByArtist.containsKey(name);
  }

  @Override
  public Collection<String> getGenres() {
    Collection<String> genres = recordingByGenre.keySet();
    return Collections.unmodifiableCollection(genres);
  }

  @Override
  public Recording getRecordingByName(String title) {
    return recordingByName.get(title);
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
    return Collections.unmodifiableSet(recordingByGenre.getOrDefault(genre, Set.of()));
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
    Collection<Recording> missing = new HashSet<>(offered);
    missing.removeAll(existingRecordings);
    return Collections.unmodifiableCollection(missing);
  }
}
