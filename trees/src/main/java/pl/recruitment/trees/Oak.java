package pl.recruitment.trees;

/** Dąb: rośnie wolno, gruby pień. */
public final class Oak extends DeciduousTree {

    public Oak() {
        super(new Trunk(50, 1));
    }

    @Override
    public String species() {
        return "Oak";
    }

    @Override
    protected double heightGrowthPerYearCm() {
        return 30;
    }

    @Override
    protected double diameterGrowthPerYearCm() {
        return 1.5;
    }

    @Override
    protected int foliagePerBranchPerYear() {
        return 20;
    }
}
