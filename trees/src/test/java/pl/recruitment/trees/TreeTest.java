package pl.recruitment.trees;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TreeTest {

    @Test
    @DisplayName("Nowe drzewo ma pień, ale nie ma gałęzi ani ulistowienia")
    void newTreeHasOnlyTrunk() {
        Oak oak = new Oak();

        assertThat(oak.trunk()).isEqualTo(new Trunk(50, 1));
        assertThat(oak.branches()).isEmpty();
        assertThat(oak.foliageCount()).isZero();
        assertThat(oak.ageInYears()).isZero();
    }

    @Test
    @DisplayName("grow() powiększa pień, dodaje gałąź i ulistowienie na każdej gałęzi")
    void growAddsTrunkBranchesAndFoliage() {
        Pine pine = new Pine();

        pine.grow();
        pine.grow();

        assertThat(pine.ageInYears()).isEqualTo(2);
        assertThat(pine.trunk()).isEqualTo(new Trunk(140, 2.8));
        assertThat(pine.branches()).hasSize(2);
        // rok 1: 1 gałąź x 100; rok 2: 2 gałęzie x 100
        assertThat(pine.foliageCount()).isEqualTo(300);
    }

    @Test
    @DisplayName("Gatunki różnią się tempem wzrostu")
    void speciesGrowDifferently() {
        Oak oak = new Oak();
        Pine pine = new Pine();

        oak.grow();
        pine.grow();

        assertThat(pine.trunk().heightCm() - 40).isGreaterThan(oak.trunk().heightCm() - 50);
    }

    @Test
    @DisplayName("Kolekcje zwracane przez drzewo są niemodyfikowalne")
    void exposedCollectionsAreReadOnly() {
        Oak oak = new Oak();
        oak.grow();

        assertThatThrownBy(() -> oak.branches().clear())
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> oak.branches().getFirst().foliage().clear())
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    @DisplayName("Pień musi mieć dodatnie wymiary")
    void trunkRejectsNonPositiveDimensions() {
        assertThatThrownBy(() -> new Trunk(0, 1)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Trunk(1, -1)).isInstanceOf(IllegalArgumentException.class);
    }
}
