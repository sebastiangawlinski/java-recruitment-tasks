package pl.recruitment.trees;

/**
 * Pień drzewa. Niemutowalny – wzrost zwraca nowy pień.
 *
 * @param heightCm   wysokość w centymetrach
 * @param diameterCm średnica w centymetrach
 */
public record Trunk(double heightCm, double diameterCm) {

    public Trunk {
        if (heightCm <= 0 || diameterCm <= 0) {
            throw new IllegalArgumentException("Trunk dimensions must be positive");
        }
    }

    Trunk grownBy(double heightDeltaCm, double diameterDeltaCm) {
        return new Trunk(heightCm + heightDeltaCm, diameterCm + diameterDeltaCm);
    }
}
