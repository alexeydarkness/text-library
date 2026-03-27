package com.example.textlibrary;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class TextLibrary implements AutoCloseable {

    private final Map<String, Set<Path>> wordToFiles = new ConcurrentHashMap<>();
    private final Map<Path, Set<String>> fileToWords = new ConcurrentHashMap<>();

    public void add(Path path) {
        Path normalized = path.toAbsolutePath().normalize();

        if (Files.isDirectory(normalized)) {
            try (var stream = Files.walk(normalized)) {
                stream.filter(Files::isRegularFile).forEach(this::indexFile);
            } catch (IOException e) {
                throw new RuntimeException("Не удалось обработать каталог: " + normalized, e);
            }
        } else if (Files.isRegularFile(normalized)) {
            indexFile(normalized);
        } else {
            System.out.println("Путь не найден: " + normalized);
        }
    }

    public void remove(Path path) {
        Path normalized = path.toAbsolutePath().normalize();

        for (Path file : new ArrayList<>(fileToWords.keySet())) {
            if (file.startsWith(normalized)) {
                removeFile(file);
            }
        }
    }

    public List<Path> search(String word) {
        return wordToFiles.getOrDefault(normalize(word), Set.of())
                .stream()
                .sorted()
                .toList();
    }

    private void indexFile(Path file) {
        try {
            String text = Files.readString(file);

            Set<String> words = new HashSet<>();
            for (String word : text.split("[^\\p{L}\\p{Nd}]+")) {
                if (!word.isBlank()) {
                    words.add(normalize(word));
                }
            }

            removeFile(file);
            fileToWords.put(file, words);

            for (String word : words) {
                wordToFiles.computeIfAbsent(word, key -> ConcurrentHashMap.newKeySet())
                        .add(file);
            }
        } catch (IOException e) {
            System.out.println("Не удалось прочитать файл: " + file);
        }
    }

    private void removeFile(Path file) {
        Set<String> oldWords = fileToWords.remove(file);
        if (oldWords == null) {
            return;
        }

        for (String word : oldWords) {
            Set<Path> files = wordToFiles.get(word);
            if (files != null) {
                files.remove(file);
                if (files.isEmpty()) {
                    wordToFiles.remove(word);
                }
            }
        }
    }

    private String normalize(String word) {
        return word.toLowerCase(Locale.ROOT).trim();
    }

    @Override
    public void close() {
    }
}
