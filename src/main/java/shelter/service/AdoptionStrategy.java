package shelter.service;

import shelter.domain.Pet;

/**
 * Strategy tervezési minta interfésze az örökbefogadási díj számításához.
 */
public interface AdoptionStrategy {

    int calculateFee(Pet pet);

    String getStrategyName();
}