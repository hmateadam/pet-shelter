package shelter.service;

import shelter.domain.Pet;

/**
 * 2. Konkrét stratégia: Diák / Nyugdíjas kedvezményes díj (5 000 Ft).
 */
public class StudentDiscountStrategy implements AdoptionStrategy {

    @Override
    public int calculateFee(Pet pet) {
        return 5000;
    }

    @Override
    public String getStrategyName() {
        return "Diákkedvezményes díjszabás (5 000 Ft)";
    }
}