# Tervezési Dokumentáció és UML Osztálydiagram

## 1. Problémafelvetés (Problem Statement)
* **Felhasználók**: Kisállat-menhelyek dolgozói és önkéntesei.
* **Céljuk**: A menhelyre bekerülő kutyák és macskák nyilvántartása, a napi ételköltség áttekintése, valamint az örökbefogadások és díjak átlátható kezelése.
* **Megoldott probléma**: Az alkalmazás kiváltja a papíralapú adminisztrációt, megakadályozza a hibás adatok (pl. negatív életkor) rögzítését és egy már örökbefogadott állat újbóli kiadását, továbbá szöveges fájlban tartósan megőrzi az adatokat két futtatás között.

## 2. Felhasználói történetek (User Stories)
1. **US-01 (Nyilvántartás)**: Menhelyi dolgozóként szeretnék új kutyákat és macskákat rögzíteni a rendszerben, és látni a típusfüggő napi ételköltségüket.
2. **US-02 (Rendezés)**: Dolgozóként szeretném életkor vagy név szerint rendezni az állatokat, hogy gyorsan megtaláljak egy keresett kisállatot.
3. **US-03 (Díjszabás és örökbefogadás)**: Dolgozóként szeretnék futás közben váltani a normál és a diákkedvezményes örökbefogadási díj között, és rögzíteni az örökbefogadó gazdi nevét.
4. **US-04 (Adatmegőrzés)**: Dolgozóként szeretném, hogy a program kilépéskor mentse, induláskor pedig visszatöltse a menhely adatait.

## 3. UML Osztálydiagram

```mermaid
classDiagram
    class Comparable~Pet~ {
        <<interface>>
        +compareTo(Pet other) int
    }

    class ShelterException {
        <<exception>>
        +ShelterException(String message)
    }

    class Adopter {
        -String name
        +Adopter(String name)
        +getName() String
    }

    class Pet {
        <<abstract>>
        -String name
        -int age
        -Adopter adopter
        +getName() String
        +getAge() int
        +getAdopter() Adopter
        +isAdopted() boolean
        +adopt(Adopter newAdopter) void
        +getDailyFoodCost()* int
        +getType()* String
        +toFileLine()* String
        +compareTo(Pet other) int
    }

    class Dog {
        -int weightKg
        +getWeightKg() int
        +getDailyFoodCost() int
        +getType() String
        +toFileLine() String
    }

    class Cat {
        -boolean indoor
        +isIndoor() boolean
        +getDailyFoodCost() int
        +getType() String
        +toFileLine() String
    }

    class AdoptionStrategy {
        <<interface>>
        +calculateFee(Pet pet) int
        +getStrategyName() String
    }

    class NormalFeeStrategy {
        +calculateFee(Pet pet) int
        +getStrategyName() String
    }

    class StudentDiscountStrategy {
        +calculateFee(Pet pet) int
        +getStrategyName() String
    }

    class ShelterService {
        -List~Pet~ pets
        -AdoptionStrategy strategy
        +setStrategy(AdoptionStrategy strategy) void
        +getStrategy() AdoptionStrategy
        +addPet(Pet pet) void
        +getAllPets() List~Pet~
        +adoptPet(String petName, Adopter adopter) int
        +sortByAge() void
        +sortByName() void
    }

    class FileStorage {
        +saveToFile(List~Pet~ pets, String filename) void
        +loadFromFile(String filename) List~Pet~
    }

    class Main {
        +main(String[] args) void
    }

    Comparable~Pet~ <|.. Pet : realizes
    Pet <|-- Dog : extends
    Pet <|-- Cat : extends
    Pet "0..*" --> "0..1" Adopter : adopted by

    AdoptionStrategy <|.. NormalFeeStrategy : implements
    AdoptionStrategy <|.. StudentDiscountStrategy : implements

    ShelterService "1" o-- "0..*" Pet : aggregates
    ShelterService "1" --> "1" AdoptionStrategy : uses (Strategy Context)
    Main --> ShelterService : uses
    Main --> FileStorage : uses
```

## 4. A választott tervezési minta magyarázata (Strategy Pattern)
* **Alkalmazott minta**: Strategy (Stratégia) tervezési minta.
* **Résztvevő osztályok (UML és forráskód)**:
  * Strategy interfész: `AdoptionStrategy` (`shelter.service`)
  * Konkrét stratégiák: `NormalFeeStrategy` és `StudentDiscountStrategy` (`shelter.service`)
  * Kontextus (Context): `ShelterService` (`shelter.service`)
* **Előny a tervezésben**: Az örökbefogadási díj kiszámítási szabályai el vannak választva a `ShelterService` osztálytól. A `setStrategy()` metódussal a program futása közben bármikor átállítható a díjszabás, és új kedvezmények is bevezethetők a meglévő kód módosítása nélkül.

## 5. Főbb tervezési döntések és ismert korlátok
* **Tervezési döntések**:
  * A felelősségi körök négy külön csomagba kerültek (`domain`, `service`, `persistence`, `ui`).
  * A `Pet` örökbefogadott állapotát közvetlenül az `Adopter` referencia határozza meg (`adopter != null`), így nem jöhet létre inkonzisztens állapot.
  * A szöveges fájl UTF-8 kódolással, pontosvesszővel elválasztva menti az adatokat a magyar ékezetek biztonságos kezeléséért.
* **Ismert korlátok**:
  * Egyfelhasználós konzolos alkalmazás, helyi szöveges fájllal (`pets.txt`).
  * A kisállatok azonosítása a nevük alapján történik, ezért két azonos nevű állat nem szerepelhet egyszerre a menhelyen.