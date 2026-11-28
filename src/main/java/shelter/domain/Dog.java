package shelter.domain;

/**
 * Kutya osztály: a Pet leszármazottja, saját súly attribútummal.
 */
public class Dog extends Pet {

    private final int weightKg;

    public Dog(String name, int age, int weightKg, Adopter adopter) throws ShelterException {
        super(name, age, adopter);
        if (weightKg <= 0 || weightKg > 120) {
            throw new ShelterException("A kutya súlyának 1 és 120 kg között kell lennie!");
        }
        this.weightKg = weightKg;
    }

    public int getWeightKg() {
        return weightKg;
    }

    // Polimorf viselkedés: a kutya napi ételköltsége a súlyától függ
    @Override
    public int getDailyFoodCost() {
        return 500 + (weightKg * 50);
    }

    @Override
    public String getType() {
        return "KUTYA";
    }

    @Override
    public String toFileLine() {
        String adopterName = isAdopted() ? getAdopter().getName() : "NONE";
        return "DOG;" + getName() + ";" + getAge() + ";" + weightKg + ";" + adopterName;
    }

    @Override
    public String toString() {
        return super.toString() + " | Súly: " + weightKg + " kg";
    }
}