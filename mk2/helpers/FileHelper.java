package mk2.helpers;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import mk2.helpers.MovieEntry;

public class FileHelper {

    public static void main(String[] args) throws IOException {

        String rootPathStr = "/Users/bennetjollenbeck/Desktop/programming";
        Path rootPath = Paths.get(rootPathStr);

        ArrayList<Path> fileList = new ArrayList<>();
        HashSet<String> extensions = new HashSet<>();

        listAllFiles(rootPath, fileList, extensions);

        System.out.println("Files found: " + fileList.size());
        int idx = 0;
        for (Path p : fileList) {
            idx += 1;
            System.out.println(idx + ". " + p);
        }
    }

    public static String extractTitle(Path filePath) {
        String filename = getFilename(filePath);
        Pattern pattern = Pattern.compile("^([a-zA-Z_]+?)_\\d{4}-\\d{2}-\\d{2}", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(filename);
        if (matcher.find()) {
            return matcher.group(1).replace("_", " ").replace(":", "");
        } else {
            return "";
        }
    }

    public static String[] getPathChunks(Path p) {
        String pathString = p.toString();
        String[] pathChunks = pathString.split("/");
        return pathChunks;
    }

    public static String getFilename(Path p) {
        String[] pathChunks = getPathChunks(p);
        int pathChunksLen = pathChunks.length;
        return pathChunks[pathChunksLen - 1];
    }

    // Fixed: now returns the actual file extension (e.g. ".mp4", ".nfo")
    public static String getExtension(Path p) {
        String filename = getFilename(p);
        int dotIdx = filename.lastIndexOf('.');
        return dotIdx >= 0 ? filename.substring(dotIdx) : "";
    }

    public static void renameFile(Path oldFilePath, Path newFilePath) {
        try {
            Files.move(oldFilePath, newFilePath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Fixed: takes extension as parameter instead of hardcoding ".mp4"
    public static String constructFilename(MovieEntry entry, String extension) {
        String filename = entry.title() + "[" + entry.imdbId() + "]" + extension;
        filename = filename.replace(" ", "_");
        return filename;
    }

    public static String replaceFilenameInPath(Path oldPath, String newFilename) {
        String[] pathChunks = getPathChunks(oldPath);
        int chunkCount = pathChunks.length;
        pathChunks[chunkCount - 1] = newFilename;
        return String.join("/", pathChunks);
    }

    public static void listAllFiles(Path currentPath, List<Path> allFiles, HashSet<String> extensions)
            throws IOException {
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(currentPath)) {
            for (Path entry : stream) {
                if (Files.isDirectory(entry)) {
                    listAllFiles(entry, allFiles, extensions);
                } else {
                    if (extensions.contains(getExtension(entry)) || extensions.size() == 0)
                        allFiles.add(entry);
                }
            }
        }
    }
}