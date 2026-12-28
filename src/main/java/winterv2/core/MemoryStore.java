package winterv2.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import static java.nio.file.Files.list;

public class MemoryStore {

    public List<String> readFromFile(String path) throws IOException {
        return Files.readAllLines(Paths.get(path));
    }

    public List<Path> listHistoryFiles(String path) throws IOException {
        try (Stream<Path> stream = list(Path.of(path))) {
            return stream.toList();
        }
    }

    public void createFile(String path) throws IOException {
        Files.createFile(Paths.get(path));
    }

    public void appendToFile(String path, String content) throws IOException {
        Path p = Paths.get(path);

        Files.writeString(p, content+"\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public boolean ifFileExists(String name) {
        return !Files.exists(Paths.get(name));
    }

    public boolean deleteFile(String name) throws IOException {
        return Files.deleteIfExists(Paths.get(name));
    }

    public String getFileName() {
        LocalDate date = LocalDate.now();
        return "WinterAi_History_" + date;
    }
}
