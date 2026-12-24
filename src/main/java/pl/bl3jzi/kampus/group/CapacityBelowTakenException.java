package pl.bl3jzi.kampus.group;

public class CapacityBelowTakenException extends RuntimeException {

    public CapacityBelowTakenException(int capacity, int taken) {
        super("Capacity %d is below the number of taken seats (%d)".formatted(capacity, taken));
    }
}
