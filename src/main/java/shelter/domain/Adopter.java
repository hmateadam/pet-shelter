package shelter.domain;

/**
 * Örökbefogadó gazdi domén osztály.
 * Egységbezárás: privát mező, validált konstruktor.
 */
public class Adopter {

    private final String name;

    public Adopter(String name) throws ShelterException {
        if (name == null || name.trim().isEmpty()) {
            throw new ShelterException("A gazdi neve nem lehet üres!");
        }
        if (name.contains(";")) {
            throw new ShelterException("A gazdi neve nem tartalmazhat pontosvessző (;) karaktert!");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}