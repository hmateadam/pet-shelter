package shelter.persistence;

import shelter.domain.Adopter;
import shelter.domain.Cat;
import shelter.domain.Dog;
import shelter.domain.Pet;
import shelter.domain.ShelterException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Szöveges fájlkezelő osztály (Persistence) try-with-resources használatával.
 */
public class FileStorage {

    public void saveToFile(List<Pet> pets, String filename) throws IOException {
        Path path = Paths.get(filename);
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (Pet pet : pets) {
                writer.write(pet.toFileLine());
                writer.newLine();
            }
        }
    }

    public List<Pet> loadFromFile(String filename) throws IOException, ShelterException {
        List<Pet> loadedPets = new ArrayList<>();
        Path path = Paths.get(filename);

        if (!Files.exists(path)) {
            return loadedPets;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                loadedPets.add(parseLine(trimmed, lineNumber));
            }
        }
        return loadedPets;
    }

    private Pet parseLine(String line, int lineNumber) throws ShelterException {
        String[] parts = line.split(";");
        if (parts.length != 5) {
            throw new ShelterException("Hibás sorformátum a(z) " + lineNumber + ". sorban: " + line);
        }

        try {
            String type = parts[0].trim();
            String name = parts[1].trim();
            int age = Integer.parseInt(parts[2].trim());
            String extra = parts[3].trim();
            String adopterField = parts[4].trim();

            Adopter adopter = "NONE".equals(adopterField) ? null : new Adopter(adopterField);

            if ("DOG".equals(type)) {
                int weightKg = Integer.parseInt(extra);
                return new Dog(name, age, weightKg, adopter);
            } else if ("CAT".equals(type)) {
                boolean indoor = Boolean.parseBoolean(extra);
                return new Cat(name, age, indoor, adopter);
            } else {
                throw new ShelterException("Ismeretlen állattípus a(z) " + lineNumber + ". sorban: " + type);
            }
        } catch (NumberFormatException e) {
            throw new ShelterException("Érvénytelen szám a fájl " + lineNumber + ". sorában!");
        }
    }
}