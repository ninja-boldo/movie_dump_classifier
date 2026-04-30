package mk2;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashSet;

import mk2.helpers.FileHelper;
import mk2.helpers.MovieEntry;
import mk2.helpers.TitleMatcher;

public class App {
    public static void main(String[] args) throws IOException {

        String rootPath = "/home/movies"; // these paths are only placeholder -> replace accordingly
        String dbPath = "/home/db/title.akas.tsv"; // these paths are only placeholder -> replace accordingly
        String ratingsPath = "/home/db/title.ratings.tsv"; // these paths are only placeholder -> replace accordingly

        Path root = Paths.get(rootPath);
        ArrayList<Path> entries = new ArrayList<>();
        HashSet<String> extensions = new HashSet<>();

        List<MovieEntry> db = TitleMatcher.getMovieDb(dbPath);
        Map<String, int[]> ratings = TitleMatcher.getRatingsDb(ratingsPath);

        System.out.println("loaded db");

        FileHelper.listAllFiles(root, entries, extensions);

        int idx = 1;
        for (Path oldFilePath : entries) {
            String title = FileHelper.extractTitle(oldFilePath);
            MovieEntry entry = TitleMatcher.matchTitleFuzzy(title, db, ratings);
            if (!entry.imdbId().isEmpty()) {

                String extension = FileHelper.getExtension(oldFilePath);
                String newFilename = FileHelper.constructFilename(entry, extension);
                String newPathStr = FileHelper.replaceFilenameInPath(oldFilePath, newFilename);
                Path newPath = Paths.get(newPathStr);
                FileHelper.renameFile(oldFilePath, newPath);
                System.out.println(idx + ". oldPath: " + oldFilePath.toString() + " newPath: " + newPathStr);
                idx += 1;
            }
        }
    }
}