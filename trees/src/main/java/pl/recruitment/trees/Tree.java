package pl.recruitment.trees;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Drzewo: pień, gałęzie i ulistowienie typu {@code F}.
 * <p>
 * Algorytm wzrostu (jeden sezon) jest wspólny ({@link #grow()}), a parametry
 * i rodzaj ulistowienia dostarczają podklasy.
 */
public abstract class Tree<F extends Foliage> {

    private Trunk trunk;
    private final List<Branch<F>> branches = new ArrayList<>();
    private int ageInYears;

    protected Tree(Trunk initialTrunk) {
        this.trunk = Objects.requireNonNull(initialTrunk);
    }

    /**
     * Jeden sezon wzrostu: pień rośnie, pojawia się nowa gałąź,
     * a każda gałąź wypuszcza nowe ulistowienie.
     */
    public final void grow() {
        trunk = trunk.grownBy(heightGrowthPerYearCm(), diameterGrowthPerYearCm());
        branches.add(new Branch<>());
        for (Branch<F> branch : branches) {
            for (int i = 0; i < foliagePerBranchPerYear(); i++) {
                branch.sprout(newFoliage());
            }
        }
        ageInYears++;
    }

    public abstract String species();

    protected abstract F newFoliage();

    protected abstract double heightGrowthPerYearCm();

    protected abstract double diameterGrowthPerYearCm();

    protected abstract int foliagePerBranchPerYear();

    public Trunk trunk() {
        return trunk;
    }

    public List<Branch<F>> branches() {
        return List.copyOf(branches);
    }

    public int foliageCount() {
        return branches.stream().mapToInt(Branch::foliageCount).sum();
    }

    public int ageInYears() {
        return ageInYears;
    }

    @Override
    public String toString() {
        return "%s[age=%d, trunk=%s, branches=%d, foliage=%d]"
                .formatted(species(), ageInYears, trunk, branches.size(), foliageCount());
    }
}
