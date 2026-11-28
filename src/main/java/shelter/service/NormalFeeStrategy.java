package shelter.service;

import shelter.domain.Pet;

/**
 * 1. Konkrét stratégia: Normál örökbefogadási díj (10 000 Ft).
 */
public class NormalFeeStrategy implements AdoptionStrategy {

    @Override
    public int calculateFee(Pet pet) {
        return 10000;
    }

    @Override
    public String getStrategyName() {
        return "Normál díjszabás (10 000 Ft)";
    }
}