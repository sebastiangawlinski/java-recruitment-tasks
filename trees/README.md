# Zadanie 1 – drzewa

Model OOP drzew liściastych i iglastych: każde drzewo ma pień, gałęzie i ulistowienie oraz rośnie sezon po sezonie.

## Wymagania

- JDK 21+ (Maven nie jest potrzebny – jest Maven Wrapper)

## Uruchomienie testów

```bash
./mvnw verify        # Linux / macOS
mvnw.cmd verify      # Windows
```

## Model

```
Tree<F extends Foliage>          pień (Trunk), gałęzie (Branch<F>), grow()
├── DeciduousTree  (Leaf)        + shedLeaves()
│   └── Oak
└── ConiferousTree (Needle)
    └── Pine

sealed interface Foliage permits Leaf, Needle
```

## Decyzje

- **Generyk `F extends Foliage`** – kompilator pilnuje, że dąb ma liście, a sosna igły.
- **`shedLeaves()` tylko w `DeciduousTree`** – iglaste nie mają tej metody, więc nie da się jej wywołać na sośnie (zamiast rzucać wyjątek w runtime).
- **`grow()` jako metoda szablonowa (`final`)** – wspólny algorytm sezonu wzrostu, gatunki podają tylko parametry.
- **Hermetyzacja** – gałęzie i ulistowienie są zwracane jako niemodyfikowalne kopie; zmiany tylko przez API drzewa.
- **`Trunk` jako niemutowalny `record`** z walidacją wymiarów.
- **`Leaf`/`Needle` jako puste typy** – służą do rozróżnienia ulistowienia w typach (`Tree<Leaf>` vs `Tree<Needle>`); model nie wymaga od nich stanu, więc go nie wymyślam.
