package shelter.domain;

/**
 * Absztrakt ősosztály: minden kisállat közös tulajdonságait és kötelező metódusait
 * foglalja össze. A Comparable<Pet> az életkor szerinti természetes rendezést adja.
 */
public abstract class Pet implements Comparable<Pet> {

    private final String name;
    private final int age;
    private Adopter adopter; // null = még a menhelyen van, nem null = örökbefogadva

    protected Pet(String name, int age, Adopter adopter) throws ShelterException {
        if (name == null || name.trim().isEmpty()) {
            throw new ShelterException("A kisállat neve nem lehet üres!");
        }
        if (name.contains(";")) {
            throw new ShelterException("A kisállat neve nem tartalmazhat pontosvessző (;) karaktert!");
        }
        if (age < 0 || age > 30) {
            throw new ShelterException("Az életkornak 0 és 30 év között kell lennie!");
        }
        this.name = name.trim();
        this.age = age;
        this.adopter = adopter;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public Adopter getAdopter() {
        return adopter;
    }

    public boolean isAdopted() {
        return adopter != null;
    }

    /**
     * Örökbefogadási művelet: tiltja a már örökbefogadott állat újbóli kiadását.
     */
    public void adopt(Adopter newAdopter) throws ShelterException {
        if (newAdopter == null) {
            throw new ShelterException("Az örökbefogadó gazdi megadása kötelező!");
        }
        if (isAdopted()) {
            throw new ShelterException(name + " már örökbefogadásra került (" + adopter.getName() + " által)!");
        }
        this.adopter = newAdopter;
    }

    // Absztrakt metódusok: a Dog és Cat saját módon valósítja meg őket (polimorfizmus)
    public abstract int getDailyFoodCost();

    public abstract String getType();

    public abstract String toFileLine();

    @Override
    public int compareTo(Pet other) {
        return Integer.compare(this.age, other.age);
    }

    @Override
    public String toString() {
        String status = isAdopted()
                ? "ÖRÖKBEFOGADVA (Gazdi: " + adopter.getName() + ")"
                : "GAZDIRA VÁR";
        return "[" + getType() + "] Név: " + name
                + " | Kor: " + age + " év"
                + " | Napi étel: " + getDailyFoodCost() + " Ft"
                + " | Státusz: " + status;
    }
}