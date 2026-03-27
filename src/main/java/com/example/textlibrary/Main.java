package com.example.textlibrary;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        try (TextLibrary index = new TextLibrary();
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Команды: add <путь>, remove <путь>, search <слово>, exit");

            while (true) {
                String line = scanner.nextLine().trim();

                if (line.equals("exit")) {
                    break;
                } else if (line.startsWith("add ")) {
                    index.add(Path.of(line.substring(4).trim()));
                    System.out.println("Путь добавлен в индекс.");
                } else if (line.startsWith("remove ")) {
                    index.remove(Path.of(line.substring(7).trim()));
                    System.out.println("Путь удален из индекса.");
                } else if (line.startsWith("search ")) {
                    String word = line.substring(7).trim();
                    List<Path> result = index.search(word);
                    if (result.isEmpty()) {
                        System.out.println("Совпадений не найдено.");
                    } else {
                        result.forEach(System.out::println);
                    }
                } else {
                    System.out.println("Неизвестная команда.");
                }
            }
        }
    }
}
