package shelter.domain;

/**
 * Saját ellenőrzött kivétel (Custom Checked Exception).
 * Doménszabályok megsértésekor vagy érvénytelen bemenet esetén dobjuk.
 */
public class ShelterException extends Exception {

    public ShelterException(String message) {
        super(message);
    }
}