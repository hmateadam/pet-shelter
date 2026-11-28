package shelter.ui;

import shelter.domain.Adopter;
import shelter.domain.Cat;
import shelter.domain.Dog;
import shelter.domain.Pet;
import shelter.domain.ShelterException;
import shelter.persistence.FileStorage;
import shelter.service.NormalFeeStrategy;
import shelter.service.ShelterService;
import shelter.service.StudentDiscountStrategy;

import java.util.List;
import java.util.Scanner;

/**
 * Konzolos felhasználói felület (UI).
 */
public class Main {

    private static final String DATA_FILE = "pets.txt";

    public static void main(String[] args) {
        FileStorage storage = new FileStorage();
        ShelterService shelter = new ShelterService(new NormalFeeStrategy());

        loadInitialData(storage, shelter);

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu(shelter);
                String choice = scanner.nextLine().trim();

                try {
                    switch (choice) {
                        case "1" -> printPets(shelter.getAllPets());
                        case "2" -> {
                            shelter.sortByAge();
                            System.out.println("Sikeresen rendezve életkor szerint (Comparable)!");
                            printPets(shelter.getAllPets());
                        }
                        case "3" -> {
                            shelter.sortByName();
                            System.out.println("Sikeresen rendezve név szerint (Lambda)!");
                            printPets(shelter.getAllPets());
                        }
                        case "4" -> handleAddPet(scanner, shelter);
                        case "5" -> handleAdoptPet(scanner, shelter);
                        case "6" -> handleSwitchStrategy(scanner, shelter);
                        case "0" -> {
                            storage.saveToFile(shelter.getAllPets(), DATA_FILE);
                            System.out.println("Adatok elmentve a(z) " + DATA_FILE + " fájlba. Viszlát!");
                            running = false;
                        }
                        default -> System.out.println("Ismeretlen menüpont! Kérlek 0 és 6 közötti számot adj meg.");
                    }
                } catch (ShelterException e) {
                    System.out.println("SZABÁLYHIBA: " + e.getMessage());
                } catch (NumberFormatException e) {
                    System.out.println("FORMÁTUMHIBA: Kérlek egész számot adj meg!");
                } catch (Exception e) {
                    System.out.println("VÁRATLAN HIBA: " + e.getMessage());
                }
            }
        }
    }

    private static void loadInitialData(FileStorage storage, ShelterService shelter) {
        try {
            List<Pet> loaded = storage.loadFromFile(DATA_FILE);
            if (loaded.isEmpty()) {
                shelter.addPet(new Dog("Bodri", 4, 18, null));
                shelter.addPet(new Cat("Cirmi", 2, true, null));
                shelter.addPet(new Dog("Rex", 1, 30, null));
                System.out.println("Kezdő mintaadatok betöltve.");
            } else {
                shelter.replaceAllPets(loaded);
                System.out.println("Korábbi adatok sikeresen betöltve a(z) " + DATA_FILE + " fájlból!");
            }
        } catch (Exception e) {
            System.out.println("Figyelem: Nem sikerült betölteni a fájlt (" + e.getMessage() + ").");
        }
    }

    private static void printMenu(ShelterService shelter) {
        System.out.println("\n========= KISÁLLAT MENHELY PROGRAM =========");
        System.out.println("Aktuális díjszabás: " + shelter.getStrategy().getStrategyName());
        System.out.println("1 - Kisállatok listázása");
        System.out.println("2 - Rendezés életkor szerint (Comparable)");
        System.out.println("3 - Rendezés név szerint (Lambda)");
        System.out.println("4 - Új kutya vagy macska felvétele");
        System.out.println("5 - Kisállat örökbefogadása");
        System.out.println("6 - Díjszabás váltása (Strategy minta)");
        System.out.println("0 - Mentés és Kilépés");
        System.out.print("Válassz menüpontot: ");
    }

    private static void printPets(List<Pet> pets) {
        if (pets.isEmpty()) {
            System.out.println("Jelenleg nincs kisállat a menhelyen.");
            return;
        }
        System.out.println("\n--- MENHELYI KISÁLLATOK ---");
        for (Pet pet : pets) {
            System.out.println(pet);
        }
    }

    private static void handleAddPet(Scanner scanner, ShelterService shelter) throws ShelterException {
        System.out.print("Típus (1 = Kutya, 2 = Macska): ");
        String type = scanner.nextLine().trim();
        if (!type.equals("1") && !type.equals("2")) {
            System.out.println("Hibás választás! Csak 1 (Kutya) vagy 2 (Macska) adható meg.");
            return;
        }

        System.out.print("Kisállat neve: ");
        String name = scanner.nextLine().trim();
        System.out.print("Életkor (0-30 év): ");
        int age = Integer.parseInt(scanner.nextLine().trim());

        if (type.equals("1")) {
            System.out.print("Súly (1-120 kg): ");
            int weight = Integer.parseInt(scanner.nextLine().trim());
            shelter.addPet(new Dog(name, age, weight, null));
            System.out.println("Kutya sikeresen felvéve!");
        } else {
            System.out.print("Benti cica? (i = igen, n = nem): ");
            String answer = scanner.nextLine().trim().toLowerCase();
            boolean indoor = answer.equals("i") || answer.equals("igen");
            shelter.addPet(new Cat(name, age, indoor, null));
            System.out.println("Macska sikeresen felvéve!");
        }
    }

    private static void handleAdoptPet(Scanner scanner, ShelterService shelter) throws ShelterException {
        System.out.print("Örökbefogadandó kisállat neve: ");
        String petName = scanner.nextLine().trim();
        System.out.print("Örökbefogadó gazdi neve: ");
        String adopterName = scanner.nextLine().trim();

        Adopter adopter = new Adopter(adopterName);
        int fee = shelter.adoptPet(petName, adopter);
        System.out.println("Sikeres örökbefogadás! Gazdi: " + adopter.getName() + " | Fizetendő díj: " + fee + " Ft");
    }

    private static void handleSwitchStrategy(Scanner scanner, ShelterService shelter) {
        System.out.println("1 - Normál díjszabás (10 000 Ft)");
        System.out.println("2 - Diákkedvezményes díjszabás (5 000 Ft)");
        System.out.print("Választás: ");
        String strat = scanner.nextLine().trim();

        if (strat.equals("1")) {
            shelter.setStrategy(new NormalFeeStrategy());
            System.out.println("Átállítva: " + shelter.getStrategy().getStrategyName());
        } else if (strat.equals("2")) {
            shelter.setStrategy(new StudentDiscountStrategy());
            System.out.println("Átállítva: " + shelter.getStrategy().getStrategyName());
        } else {
            System.out.println("Érvénytelen választás, a díjszabás nem változott.");
        }
    }
}