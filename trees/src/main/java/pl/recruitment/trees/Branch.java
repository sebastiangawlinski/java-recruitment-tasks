package pl.recruitment.trees;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Gałąź z ulistowieniem konkretnego typu (liście albo igły).
 */
public final class Branch<F extends Foliage> {

    private final List<F> foliage = new ArrayList<>();

    void sprout(F item) {
        foliage.add(Objects.requireNonNull(item));
    }

    void shed() {
        foliage.clear();
    }

    /** Widok tylko do odczytu – zmiany wyłącznie przez drzewo. */
    public List<F> foliage() {
        return List.copyOf(foliage);
    }

    public int foliageCount() {
        return foliage.size();
    }
}
