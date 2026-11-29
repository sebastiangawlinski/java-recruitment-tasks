package pl.recruitment.trees;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FoliageTest {

    @Test
    @DisplayName("Drzewo liściaste ma liście, iglaste – igły")
    void treesHaveMatchingFoliage() {
        Oak oak = new Oak();
        Pine pine = new Pine();
        oak.grow();
        pine.grow();

        assertThat(allFoliage(oak)).isNotEmpty().allMatch(Leaf.class::isInstance);
        assertThat(allFoliage(pine)).isNotEmpty().allMatch(Needle.class::isInstance);
    }

    @Test
    @DisplayName("Liście opadają tylko z drzew liściastych; gałęzie zostają")
    void onlyDeciduousTreesShedLeaves() {
        Oak oak = new Oak();
        oak.grow();
        oak.grow();

        oak.shedLeaves();

        assertThat(oak.foliageCount()).isZero();
        assertThat(oak.branches()).hasSize(2);
        // Pine nie ma shedLeaves() – gwarantuje to kompilator, nie test.
    }

    @Test
    @DisplayName("Po zrzuceniu liści drzewo wypuszcza nowe w kolejnym sezonie")
    void leavesRegrowAfterShedding() {
        Oak oak = new Oak();
        oak.grow();
        oak.shedLeaves();

        oak.grow();

        assertThat(oak.foliageCount()).isEqualTo(2 * 20);
    }

    @Test
    @DisplayName("Sealed Foliage pozwala na wyczerpujący switch bez default")
    void sealedFoliageSupportsExhaustiveSwitch() {
        assertThat(describe(new Leaf())).isEqualTo("leaf");
        assertThat(describe(new Needle())).isEqualTo("needle");
    }

    private static String describe(Foliage foliage) {
        return switch (foliage) {
            case Leaf leaf -> "leaf";
            case Needle needle -> "needle";
        };
    }

    private static List<Foliage> allFoliage(Tree<?> tree) {
        return tree.branches().stream()
                .flatMap(branch -> branch.foliage().stream())
                .map(Foliage.class::cast)
                .toList();
    }
}
