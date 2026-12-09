package ru.kata.spring.boot_security.demo.tools;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Logger {
    public static void log(String fileName, String message, String level, String source) {
        try {
            Path path = Path.of("log", fileName + ".log");

            if (!Files.exists(path)) {
                Files.createDirectories(path.getParent());
                Files.createFile(path);
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String curTime = LocalDateTime.now().format(formatter);

            Files.writeString(
                    path,
                    String.format("%s [%s %s] - %s%n", curTime, level, source, message),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.err.println("Не удалось записать лог в файл " + fileName + ".log: " + e);
            System.err.print(message);
        }
    }
}
