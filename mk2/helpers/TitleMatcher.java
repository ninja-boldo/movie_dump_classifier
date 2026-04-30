package mk2.helpers;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import mk2.helpers.MovieEntry;

public class TitleMatcher {
    public static void main(String[] args) {
        String dbPath = "/Users/bennetjollenbeck/Desktop/programming/small_projects/automation/save_tv_auto/mk2/app/src/main/java/title.akas.tsv";
        String ratingsPath = "/Users/bennetjollenbeck/Desktop/programming/small_projects/automation/save_tv_auto/mk2/app/src/main/java/title.ratings.tsv";

        long t0 = System.currentTimeMillis();
        List<MovieEntry> db = getMovieDb(dbPath);
        Map<String, int[]> ratings = getRatingsDb(ratingsPath); // int[]{numVotes}
        System.out.printf("db loaded in %.1fs%n", (System.currentTimeMillis() - t0) / 1000.0);
        System.out.print("db has " + db.size() + " entries");

        // --- interactive search loop (remove this block to go back to single search)
        // ---
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("\nEnter title to search (or 'q' to quit): ");
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("q"))
                break;

            t0 = System.currentTimeMillis();
            MovieEntry entry = matchTitleFuzzy(input, db, ratings);
            System.out.printf("search done in %.1fs%n", (System.currentTimeMillis() - t0) / 1000.0);

            if (entry.imdbId().isEmpty()) {
                System.out.println("couldn't find matching title");
            } else {
                System.out.println("got this imdbId: " + entry.imdbId());
            }
        }
        scanner.close();
        // --- end interactive search loop ---
    }

    private static String normalizeUmlauts(String s) {
        return s.replace("ä", "ae")
                .replace("ö", "oe")
                .replace("ü", "ue")
                .replace("ß", "ss")
                .replace("Ä", "ae")
                .replace("Ö", "oe")
                .replace("Ü", "ue");
    }

    private static String preprocessTitle(String titleMessy) {
        String title = titleMessy.replace("_", " ")
                .replace("-", " ").replace(":", "");
        title = title.strip();
        title = title.replaceAll("\\s+", " ");
        title = title.toLowerCase();
        title = normalizeUmlauts(title);
        return title;
    }

    public static List<MovieEntry> getSubsetForString(List<MovieEntry> db, String prefix) {
        int lo = 0, hi = db.size();

        int left;
        {
            int l = lo, r = hi;
            while (l < r) {
                int m = (l + r) >>> 1;
                if (db.get(m).title().compareTo(prefix) < 0)
                    l = m + 1;
                else
                    r = m;
            }
            left = l;
        }

        String prefixEnd = prefix + '\uffff';
        int right;
        {
            int l = lo, r = hi;
            while (l < r) {
                int m = (l + r) >>> 1;
                if (db.get(m).title().compareTo(prefixEnd) < 0)
                    l = m + 1;
                else
                    r = m;
            }
            right = l;
        }

        return db.subList(left, right);
    }

    public static MovieEntry matchTitleFuzzy(String titleMessy, List<MovieEntry> movieInventory,
            Map<String, int[]> ratings) {

        String title = preprocessTitle(titleMessy);

        if (title.strip().isEmpty()) {
            return new MovieEntry("", "");
        }
        
        String[] titleChunks = title.split(" ");
        List<MovieEntry> subEntries = getSubsetForString(movieInventory, titleChunks[0]);

        List<MovieEntry> hits = new ArrayList<>();
        for (MovieEntry entry : subEntries) {
            if (entry.title().contains(title)) {
                hits.add(entry);
            }
        }

        if (hits.isEmpty())
            return new MovieEntry("", "");
        if (hits.size() == 1)
            return hits.get(0);

        System.out.println("title to search for: " + title);

        // multiple hits — pick the one with the most votes
        return hits.stream()
                .max(Comparator.comparingInt(e -> ratings.getOrDefault(e.imdbId(), new int[] { 0 })[0]))
                .get();
    }

    public static List<MovieEntry> getMovieDb(String filePath) {
        List<MovieEntry> movieDb = readInFile(filePath);
        movieDb.sort(Comparator.comparing(MovieEntry::title));
        return movieDb;
    }

    // ratings loader (remove together with getRatingsDb call in main if not needed)
    public static Map<String, int[]> getRatingsDb(String filePath) {
        Map<String, int[]> ratings = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (first) {
                    first = false;
                    continue;
                }
                String[] parts = line.split("\t");
                // tconst, averageRating, numVotes
                String imdbId = parts[0].toLowerCase();
                int numVotes = Integer.parseInt(parts[2]);
                ratings.put(imdbId, new int[] { numVotes });
            }
        } catch (IOException e) {
            System.out.println("Failed to load ratings.");
            e.printStackTrace();
        }
        return ratings;
    }
    // end ratings loader

    private static MovieEntry parseStringLine(String line, ArrayList<Integer> idxsToAdd) {
        String[] splitLine = line.split("\t");
        String title = preprocessTitle(splitLine[idxsToAdd.get(1)]);
        String imdbId = splitLine[idxsToAdd.get(0)];

        title = preprocessTitle(title);

        return new MovieEntry(title.toLowerCase(), imdbId.toLowerCase());
    }

    private static String getRegionFromLine(String line, int regionIdx) {
        return line.split("\t")[regionIdx];
    }

    private static ArrayList<Integer> getRelevantHeaderIdxs(String headerLine) {
        ArrayList<Integer> numsToAdd = new ArrayList<>();
        String[] headerArr = headerLine.split("\t");
        ArrayList<String> interestingHeaderNames = new ArrayList<>(List.of("titleId", "title", "region"));
        int idx = 0;
        for (String header : headerArr) {
            if (interestingHeaderNames.contains(header))
                numsToAdd.add(idx);
            idx++;
        }
        return numsToAdd;
    }

    private static List<MovieEntry> readInFile(String filePath) {
        List<MovieEntry> entries = new ArrayList<>();
        ArrayList<Integer> headerIdxs = new ArrayList<>();
        int idx = 0;
        HashSet<String> allowedRegions = new HashSet<>(List.of("DE", "US"));

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (idx == 0) {
                    headerIdxs = getRelevantHeaderIdxs(line);
                } else {
                    String region = getRegionFromLine(line, headerIdxs.get(2));
                    if (allowedRegions.contains(region)) {
                        entries.add(parseStringLine(line, headerIdxs));
                    }
                }
                idx++;
            }
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
        return entries;
    }
}