package mk2.helpers;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    public static String extractTitle(String fileName) {
        Pattern pattern = Pattern.compile("/[a-zA-Z]+_[a-zA-Z]+/gm", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(fileName);
        boolean matchFound = matcher.find();
        if (matchFound) {
            int startIdx = matcher.start();
            int endIdx = matcher.end();

            return fileName.substring(startIdx, endIdx);
        }
        else{
            return "";
        }
    }

    public static String[] getPathChunks(Path p) {
        String pathString = p.toString();
        String[] pathChunks = pathString.split("/");
        return pathChunks;
    }

    static String getExtension(Path p) {
        String[] pathChunks = getPathChunks(p);
        int lastIdx = pathChunks.length - 1;
        return pathChunks[lastIdx];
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