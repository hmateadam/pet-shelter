package shelter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import shelter.domain.Adopter;
import shelter.domain.Cat;
import shelter.domain.Dog;
import shelter.domain.Pet;
import shelter.domain.ShelterException;
import shelter.persistence.FileStorage;
import shelter.service.NormalFeeStrategy;
import shelter.service.ShelterService;
import shelter.service.StudentDiscountStrategy;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 egységtesztek a polimorfizmus, Strategy minta, kivételek,
 * rendezések és fájlkezelés ellenőrzésére.
 */
public class ShelterServiceTest {

    @Test
    public void testPolymorphismDailyFoodCost() throws ShelterException {
        Pet dog = new Dog("Bodri", 3, 10, null);   // 500 + 10 * 50 = 1000 Ft
        Pet cat = new Cat("Cirmi", 2, true, null); // Benti macska = 600 Ft

        assertEquals(1000, dog.getDailyFoodCost());
        assertEquals(600, cat.getDailyFoodCost());
    }

    @Test
    public void testStrategyPatternAndAdoption() throws ShelterException {
        ShelterService shelter = new ShelterService(new NormalFeeStrategy());
        Pet dog = new Dog("Bodri", 3, 10, null);
        Pet cat = new Cat("Cirmi", 2, true, null);
        shelter.addPet(dog);
        shelter.addPet(cat);

        int normalFee = shelter.adoptPet("Bodri", new Adopter("Kiss Anna"));
        assertEquals(10000, normalFee);
        assertTrue(dog.isAdopted());
        assertEquals("Kiss Anna", dog.getAdopter().getName());

        shelter.setStrategy(new StudentDiscountStrategy());
        int studentFee = shelter.adoptPet("Cirmi", new Adopter("Nagy Béla"));
        assertEquals(5000, studentFee);
        assertTrue(cat.isAdopted());
    }

    @Test
    public void testCustomExceptionsForInvalidDataAndDoubleAdoption() throws ShelterException {
        assertThrows(ShelterException.class, () -> new Dog("Hibás", -2, 10, null));

        ShelterService shelter = new ShelterService(new NormalFeeStrategy());
        shelter.addPet(new Dog("Rex", 4, 25, null));
        shelter.adoptPet("Rex", new Adopter("Szabó Péter"));

        assertThrows(ShelterException.class, () ->
                shelter.adoptPet("Rex", new Adopter("Tóth Gábor")));
    }

    @Test
    public void testSortingByAgeAndName() throws ShelterException {
        ShelterService shelter = new ShelterService(new NormalFeeStrategy());
        shelter.addPet(new Dog("Zénó", 5, 20, null));
        shelter.addPet(new Cat("Alma", 2, false, null));
        shelter.addPet(new Dog("Bodri", 8, 15, null));

        shelter.sortByAge();
        assertEquals("Alma", shelter.getAllPets().get(0).getName());
        assertEquals("Zénó", shelter.getAllPets().get(1).getName());
        assertEquals("Bodri", shelter.getAllPets().get(2).getName());

        shelter.sortByName();
        assertEquals("Alma", shelter.getAllPets().get(0).getName());
        assertEquals("Bodri", shelter.getAllPets().get(1).getName());
        assertEquals("Zénó", shelter.getAllPets().get(2).getName());
    }

    @Test
    public void testPersistenceSaveAndLoad(@TempDir Path tempDir) throws IOException, ShelterException {
        Path testFile = tempDir.resolve("test_pets.txt");
        FileStorage storage = new FileStorage();

        ShelterService shelter = new ShelterService(new NormalFeeStrategy());
        shelter.addPet(new Dog("Bodri", 4, 18, new Adopter("Kiss Anna")));
        shelter.addPet(new Cat("Cirmi", 2, true, null));

        storage.saveToFile(shelter.getAllPets(), testFile.toString());
        List<Pet> loaded = storage.loadFromFile(testFile.toString());

        assertEquals(2, loaded.size());
        assertEquals("Bodri", loaded.get(0).getName());
        assertTrue(loaded.get(0).isAdopted());
        assertEquals("Kiss Anna", loaded.get(0).getAdopter().getName());
        assertEquals("Cirmi", loaded.get(1).getName());
        assertFalse(loaded.get(1).isAdopted());
    }
}