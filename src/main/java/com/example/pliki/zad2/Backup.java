package com.example.pliki.zad2;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;

public class Backup {

    // dwukropki są zabronione w nazwach plików na Windowsie — dlatego myślniki
    private static final DateTimeFormatter STEMPEL =
            DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    public static void main(String[] args) throws IOException {
        Path zrodlo = Path.of("dane/zad2/wazne.txt");
        Path katalogKopii = Path.of("dane/zad2/backupy");

        // TODO 1: jeśli plik źródłowy nie istnieje — wypisz komunikat i zakończ (return),
        //          bez stack trace'a. Podpowiedź: Files.notExists(zrodlo)
        if (Files.notExists(zrodlo)) {
            System.out.println("Błąd: Plik źródłowy nie istnieje (" + zrodlo + ").");
            return;
        }

        // TODO 2: utwórz katalog kopii, jeśli go nie ma (Files.createDirectories)
        Files.createDirectories(katalogKopii);

        // TODO 3: zbuduj nazwę kopii: wazne_yyyy-MM-dd_HH-mm-ss.txt
        //          LocalDateTime.now().format(STEMPEL)
        String timestamp = LocalDateTime.now().format(STEMPEL);
        String fileName = "wazne_" + timestamp + ".txt";
        Path kopia = katalogKopii.resolve(fileName);


        // TODO 4: skopiuj plik (Files.copy)
        Files.copy(zrodlo, kopia);

        // TODO 5: wypisz ścieżkę BEZWZGLĘDNĄ kopii, rozmiary obu plików
        //          i wynik porównania treści: Files.mismatch(zrodlo, kopia) == -1
        System.out.println("Utworzono backup: " + kopia.toAbsolutePath());
        long sourceSize = Files.size(zrodlo);
        long copySize = Files.size(kopia);
        boolean isContentIdentical = Files.mismatch(zrodlo, kopia) == -1;

        System.out.println("Rozmiar: " + copySize + " B (oryginał: " + sourceSize + " B)");
        System.out.println("Treść identyczna?: " + isContentIdentical);

        try (Stream<Path> backupFiles = Files.list(katalogKopii)) {
            long backupsCount = backupFiles.count();
            System.out.println("Kopii w katalogu: " + backupsCount);
        }
    }
}