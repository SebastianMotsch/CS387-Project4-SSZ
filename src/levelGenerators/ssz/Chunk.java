package levelGenerators.ssz;

public class Chunk {
    public static final int FLAT = 0;
    public static final int GAP = 1;
    public static final int PIPE = 2;
    public static final int STAIRS = 3;
    public static final int BLOCKS = 4;
    public static final int STEP = 5;
    public static final int CANNON = 6;
    public static final int NUM_TYPES = 7;

    public static final String[] NAMES = {"flat", "gap", "pipe", "stairs", "blocks", "step", "cannon"};

    public int type;
    public int length;
    public int height;
    public int enemies;
    public int variant;

    public Chunk(int type, int length, int height, int enemies, int variant) {
        this.type = type;
        this.length = length;
        this.height = height;
        this.enemies = enemies;
        this.variant = variant;
    }

    public Chunk copy() {
        return new Chunk(type, length, height, enemies, variant);
    }

    public String toString() {
        return NAMES[type] + ":" + length + "/" + height + "/" + enemies;
    }
}
