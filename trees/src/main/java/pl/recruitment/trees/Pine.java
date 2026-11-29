package pl.recruitment.trees;

/** Sosna: rośnie szybciej w górę, cieńszy pień, dużo igieł. */
public final class Pine extends ConiferousTree {

    public Pine() {
        super(new Trunk(40, 0.8));
    }

    @Override
    public String species() {
        return "Pine";
    }

    @Override
    protected double heightGrowthPerYearCm() {
        return 50;
    }

    @Override
    protected double diameterGrowthPerYearCm() {
        return 1.0;
    }

    @Override
    protected int foliagePerBranchPerYear() {
        return 100;
    }
}
