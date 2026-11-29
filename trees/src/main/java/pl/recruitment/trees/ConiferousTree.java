package pl.recruitment.trees;

/** Drzewo iglaste – igły utrzymuje przez cały rok, więc nie ma {@code shedLeaves()}. */
public abstract class ConiferousTree extends Tree<Needle> {

    protected ConiferousTree(Trunk initialTrunk) {
        super(initialTrunk);
    }

    @Override
    protected final Needle newFoliage() {
        return new Needle();
    }
}
