package shelter.domain;

/**
 * Macska osztály: a Pet második konkrét leszármazottja.
 */
public class Cat extends Pet {

    private final boolean indoor;

    public Cat(String name, int age, boolean indoor, Adopter adopter) throws ShelterException {
        super(name, age, adopter);
        this.indoor = indoor;
    }

    public boolean isIndoor() {
        return indoor;
    }

    // Polimorf viselkedés: benti cica 600 Ft, kinti cica 450 Ft naponta
    @Override
    public int getDailyFoodCost() {
        return indoor ? 600 : 450;
    }

    @Override
    public String getType() {
        return "MACSKA";
    }

    @Override
    public String toFileLine() {
        String adopterName = isAdopted() ? getAdopter().getName() : "NONE";
        return "CAT;" + getName() + ";" + getAge() + ";" + indoor + ";" + adopterName;
    }

    @Override
    public String toString() {
        return super.toString() + " | Benti cica: " + (indoor ? "Igen" : "Nem");
    }
}