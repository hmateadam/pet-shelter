package shelter.service;

import shelter.domain.Adopter;
import shelter.domain.Pet;
import shelter.domain.ShelterException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A menhely központi szolgáltatás osztálya.
 * - Generikus ArrayList<Pet> kollekcióban tárolja az állatokat (aggregáció: 1 -> 0..*).
 * - Strategy minta kontextusa: futásidőben cserélhető az AdoptionStrategy.
 */
public class ShelterService {

    private final List<Pet> pets = new ArrayList<>();
    private AdoptionStrategy strategy;

    public ShelterService(AdoptionStrategy initialStrategy) {
        if (initialStrategy == null) {
            throw new IllegalArgumentException("A kezdő díjszabási stratégia nem lehet null!");
        }
        this.strategy = initialStrategy;
    }

    public void setStrategy(AdoptionStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("A díjszabási stratégia nem lehet null!");
        }
        this.strategy = strategy;
    }

    public AdoptionStrategy getStrategy() {
        return strategy;
    }

    public void addPet(Pet pet) throws ShelterException {
        if (pet == null) {
            throw new ShelterException("Nem lehet üres (null) kisállatot hozzáadni!");
        }
        for (Pet existing : pets) {
            if (existing.getName().equalsIgnoreCase(pet.getName())) {
                throw new ShelterException("Már létezik ilyen nevű kisállat a menhelyen: " + pet.getName());
            }
        }
        pets.add(pet);
    }

    public List<Pet> getAllPets() {
        return Collections.unmodifiableList(pets);
    }

    public void replaceAllPets(List<Pet> loadedPets) throws ShelterException {
        pets.clear();
        for (Pet pet : loadedPets) {
            addPet(pet);
        }
    }

    public int adoptPet(String petName, Adopter adopter) throws ShelterException {
        if (petName == null || petName.trim().isEmpty()) {
            throw new ShelterException("Add meg a kisállat nevét!");
        }
        for (Pet pet : pets) {
            if (pet.getName().equalsIgnoreCase(petName.trim())) {
                pet.adopt(adopter);
                return strategy.calculateFee(pet);
            }
        }
        throw new ShelterException("Nem található ilyen nevű kisállat: " + petName);
    }

    // 1. Rendezés: Életkor szerint (Comparable<Pet>)
    public void sortByAge() {
        Collections.sort(pets);
    }

    // 2. Rendezés: Név szerint ABC sorrendbe (Lambda kifejezés)
    public void sortByName() {
        pets.sort((p1, p2) -> p1.getName().compareToIgnoreCase(p2.getName()));
    }
}