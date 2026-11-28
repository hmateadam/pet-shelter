# Kisállat Menhely (Pet Shelter) – Java OOP Projekt

## Projekt összefoglaló
A Kisállat Menhely egy Java 21 LTS és Maven alapú konzolos alkalmazás, amely egy állatmenhely kutyáinak és macskáinak nyilvántartását, típusfüggő napi ételköltségük kiszámítását, örökbefogadását (rugalmas díjszabással) és fájlalapú mentését valósítja meg.

## Előfeltételek (Prerequisites)
* Java JDK 21 LTS
* Apache Maven 3.8+

## Fordítás, tesztelés és futtatás
A projekt egy tiszta klónozás (clean checkout) után az alábbi parancsokkal fordítható, tesztelhető és futtatható:

```bash
# Projekt fordítása és a teljes JUnit 5 tesztcsomag futtatása
mvn clean test

# Konzolos alkalmazás indítása
mvn exec:java
```

## Minta használat (Sample Usage)
1. Indítsd el a programot a `mvn exec:java` paranccsal. Első indításkor 3 kezdő kisállat (Bodri, Cirmi, Rex) töltődik be.
2. Válaszd az `1`-es menüpontot az állatok és napi ételköltségük megtekintéséhez.
3. Válaszd a `6`-os menüpontot, majd a `2`-est a **Diákkedvezményes díjszabás** (5 000 Ft) bekapcsolásához.
4. Válaszd az `5`-ös menüpontot, írd be a kisállat nevéhez, hogy `Bodri`, a gazdi nevéhez pedig, hogy `Kiss Anna`. A rendszer rögzíti az örökbefogadást és kiírja a kedvezményes díjat.
5. Válaszd a `0`-s menüpontot a `pets.txt` fájlba történő mentéshez és kilépéshez. Újraindításkor a mentett adatok töltődnek vissza.

## Megvalósított technikai követelmények
* **Encapsulation**: Privát mezők, konstruktor-szintű validáció (`Pet`, `Dog`, `Cat`, `Adopter`), valamint nem módosítható listanézet (`Collections.unmodifiableList`) a `ShelterService` osztályban.
* **Abstraction**: `Pet` absztrakt ősosztály és `AdoptionStrategy` interfész.
* **Inheritance & Polymorphism**: A `Dog` és `Cat` osztályok a `Pet` osztályból származnak, és futásidőben eltérő módon valósítják meg a `getDailyFoodCost()`, `getType()` és `toFileLine()` metódusokat.
* **Relationships**: A `ShelterService` aggregálja a `Pet` objektumokat (`1` -> `0..*`), a `Pet` pedig asszociációs kapcsolatban áll az `Adopter` (gazdi) domén objektummal (`0..*` -> `0..1`).
* **Collections & Generics**: `ArrayList<Pet>` kollekció; rendezés életkor szerint `Comparable<Pet>` segítségével és név szerint lambda kifejezéssel.
* **Exceptions**: Saját ellenőrzött `ShelterException` kivétel a hibás bemenetek és az üzleti szabályok (pl. már örökbefogadott állat újbóli kiadása) kezelésére.
* **Persistence**: UTF-8 szöveges fájl (`pets.txt`) írása és olvasása `try-with-resources` blokkokkal a `FileStorage` osztályban.
* **Testing**: JUnit 5 egységtesztek (`ShelterServiceTest`).

## Választott tervezési minta (Strategy Pattern)
* **Minta neve**: Strategy (Stratégia)
* **Résztvevő osztályok**: `AdoptionStrategy` (interfész), `NormalFeeStrategy` és `StudentDiscountStrategy` (konkrét stratégiák), `ShelterService` (kontextus).
* **Előny**: Az örökbefogadási díj számítása le van választva a `ShelterService` osztályról, így a díjszabás futás közben szabadon cserélhető (`setStrategy`), és új kedvezmények is hozzáadhatók a meglévő kód átírása nélkül.

## Készítette (Contributor)
* Hári Máté Ádám (MOZBIK)