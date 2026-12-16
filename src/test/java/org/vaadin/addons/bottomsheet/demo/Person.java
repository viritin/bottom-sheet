package org.vaadin.addons.bottomsheet.demo;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Demo data.
 */
public record Person(String name, String email, String country, String role, LocalDate birthDate) {

    private static final String[] FIRST = {"Aino", "Eero", "Helmi", "Juhani", "Lea", "Mikko", "Noora", "Pekka", "Sanna", "Ville"};
    private static final String[] LAST = {"Korhonen", "Virtanen", "Mäkinen", "Nieminen", "Hämäläinen", "Laine"};
    private static final String[] COUNTRIES = {"Finland", "Germany", "Sweden", "United States"};
    private static final String[] ROLES = {"Developer", "Designer", "Manager"};

    public static List<Person> generate(int count) {
        return IntStream.range(0, count).mapToObj(i -> {
            String first = FIRST[i % FIRST.length];
            String last = LAST[(i / FIRST.length) % LAST.length];
            return new Person(first + " " + last,
                    (first + "." + last + i + "@example.com").toLowerCase(),
                    COUNTRIES[i % COUNTRIES.length],
                    ROLES[i % ROLES.length],
                    LocalDate.of(1960 + i % 40, 1 + i % 12, 1 + i % 28));
        }).toList();
    }
}
