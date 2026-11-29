package pl.recruitment.trees;

/**
 * Element ulistowienia drzewa. Zbiór typów jest zamknięty: drzewo ma albo liście, albo igły.
 */
public sealed interface Foliage permits Leaf, Needle {
}
