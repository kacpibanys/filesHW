package com.example.pliki.zad3;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ImportCsv {

    record Sprzedaz(int id, String data, String region, String produkt, double cena, int ilosc) {
        double wartosc() {
            return cena * ilosc;
        }
    }

    static int pominietych = 0;

    /**
     * Parsuje jedną linię CSV na Sprzedaz.
     * Zły wiersz => log na System.err + Optional.empty() (program leci dalej).
     */
    static Optional<Sprzedaz> parsuj(String linia, int nrLinii) {
        // TODO 1: split(",", -1); jeśli pól != 6 -> log na stderr, pominietych++, Optional.empty()
        String[] parts = linia.split(",", -1);
        // TODO 2: w try/catch (NumberFormatException) zbuduj Optional.of(new Sprzedaz(...))
        //          format logu: "linia %d: oczekiwano 6 pól, jest %d -> pomijam%n"
        //                       "linia %d: zła liczba (%s) -> pomijam%n"
        if (parts.length != 6) {
            System.err.printf("linia %d: oczekiwano 6 pól, jest %d -> pomijam%n", nrLinii, parts.length);
            pominietych++;
            return Optional.empty();
        }

        try {
            int id = Integer.parseInt(parts[0]);
            String date = parts[1];
            String region = parts[2];
            String product = parts[3];
            double price = Double.parseDouble(parts[4]);
            int quantity = Integer.parseInt(parts[5]);

            return Optional.of(new Sprzedaz(id, date, region, product, price, quantity));
        } catch (NumberFormatException e) {
            System.err.printf("linia %d: zła liczba (%s) -> pomijam%n", nrLinii, e.getMessage());
            pominietych++;
            return Optional.empty();
        }
    }

    public static void main(String[] args) throws IOException {
        Path zrodlo = Path.of("dane/zad3/sprzedaz.csv");

        // TODO 3: wczytaj LENIWIE (Files.lines + try-with-resources), pomijając nagłówek
        //          i puste linie; złe wiersze wypadną same przez flatMap(...stream())
        int[] nr = {0};
        List<Sprzedaz> dane = List.of();
        try (Stream<String> lines = Files.lines(zrodlo, StandardCharsets.UTF_8)) {
            dane = lines
                    .peek(line -> nr[0]++) // numer rośnie także dla nagłówka i pustych linii
                    .filter(line -> nr[0] > 1) // pomiń nagłówek
                    .filter(line -> !line.isBlank()) // pomiń puste linie przed parsowaniem
                    .flatMap(line -> parsuj(line, nr[0]).stream())
                    .toList();
        }
        System.out.println("Wczytano: " + dane.size() + " wierszy, pominięto: " + pominietych);

        // TODO 4: policz sumę wartości i liczbę transakcji w każdym regionie
        //          (Collectors.groupingBy + summingDouble / counting)
        Map<String, Double> wgRegionu = dane.stream()
                .collect(Collectors.groupingBy(Sprzedaz::region, Collectors.summingDouble(Sprzedaz::wartosc)));

        Map<String, Long> liczbaTransakcji = dane.stream()
                .collect(Collectors.groupingBy(Sprzedaz::region, Collectors.counting()));

        // TODO 5: posortuj regiony malejąco po wartości i zbuduj wiersze "region,wartosc,transakcje"
        //          format kwoty: "%.2f"
        List<String> wiersze = wgRegionu.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .map(entry -> {
                    String region = entry.getKey();
                    double totalValue = entry.getValue();
                    long count = liczbaTransakcji.get(region);
                    // Locale.US zapewnia kropkę w liczbach zmiennoprzecinkowych zamiast przecinka
                    return String.format(Locale.US, "%s,%.2f,%d", region, totalValue, count);
                })
                .toList();

        System.out.println("--- raport ---");
        wiersze.forEach(w -> System.out.println("  " + w));

        // TODO 6: znajdź najlepszą pojedynczą transakcję (max po wartosc())
        //          i wypisz: "Najlepsza transakcja: #%d %s (%.2f zł)%n"
        Sprzedaz bestTransaction = dane.stream()
                .max(Comparator.comparingDouble(Sprzedaz::wartosc))
                .orElseThrow();
        System.out.printf(Locale.US, "Najlepsza transakcja: #%d %s (%.2f zł)%n",
                bestTransaction.id(), bestTransaction.produkt(), bestTransaction.wartosc());
        // TODO 7: zapisz raport ATOMOWO: writeString do pliku .tmp, potem Files.move
        //          z REPLACE_EXISTING + ATOMIC_MOVE na dane/zad3/raport-regiony.csv
        Path cel = Path.of("dane/zad3/raport-regiony.csv");
        Path tmpFile = cel.resolveSibling("raport-regiony.csv.tmp");
        String reportContent = Stream.concat(Stream.of("region,wartosc,transakcje"), wiersze.stream())
                .collect(Collectors.joining("\n", "", "\n"));

        Files.writeString(tmpFile, reportContent, StandardCharsets.UTF_8);
        Files.move(tmpFile, cel, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        System.out.println("Zapisano " + cel);
    }
}