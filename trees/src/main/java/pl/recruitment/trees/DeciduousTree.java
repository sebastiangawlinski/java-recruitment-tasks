package pl.recruitment.trees;

/** Drzewo liściaste – jesienią zrzuca liście. */
public abstract class DeciduousTree extends Tree<Leaf> {

    protected DeciduousTree(Trunk initialTrunk) {
        super(initialTrunk);
    }

    @Override
    protected final Leaf newFoliage() {
        return new Leaf();
    }

    /** Zrzuca wszystkie liście; gałęzie zostają. */
    public void shedLeaves() {
        branches().forEach(Branch::shed);
    }
}
