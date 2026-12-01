package levelGenerators.ssz;

import java.util.ArrayList;
import java.util.Random;

import engine.core.MarioLevelGenerator;
import engine.core.MarioLevelModel;
import engine.core.MarioTimer;

public class LevelGenerator implements MarioLevelGenerator {
    public static final int HEIGHT = 16;
    public static final int START_GROUND = 14;
    public static final int MIN_GROUND = 10;
    public static final int MAX_GROUND = 14;
    public static final int MAX_GAP = 4;
    public static final int MAX_STEP = 3;
    public static final int MAX_PIPE = 4;
    public static final int MAX_STAIRS = 5;
    public static final int MAX_CANNON = 3;
    public static final int MAX_ENEMIES = 3;
    public static final int DEFAULT_CHUNKS = 16;

    private static final char[] ENEMY_TYPES = {'g', 'g', 'g', 'k', 'k', 'r', 'y', 'G', 'K'};

    private long seed;
    private int numChunks;
    private ArrayList<char[]> columns;
    private int ground;
    private ArrayList<Chunk> lastChunks;

    public LevelGenerator() {
        this(new Random().nextLong(), DEFAULT_CHUNKS);
    }

    public LevelGenerator(long seed) {
        this(seed, DEFAULT_CHUNKS);
    }

    public LevelGenerator(long seed, int numChunks) {
        this.seed = seed;
        this.numChunks = numChunks;
    }

    @Override
    public String getGeneratedLevel(MarioLevelModel model, MarioTimer timer) {
        Random rnd = new Random(seed);
        lastChunks = randomChunks(rnd, numChunks);
        return buildLevel(lastChunks);
    }

    @Override
    public String getGeneratorName() {
        return "SSZChunkGenerator";
    }

    public ArrayList<Chunk> getLastChunks() {
        return lastChunks;
    }

    public static ArrayList<Chunk> randomChunks(Random rnd, int count) {
        ArrayList<Chunk> chunks = new ArrayList<Chunk>();
        for (int i = 0; i < count; i++) {
            int type = rnd.nextInt(Chunk.NUM_TYPES);
            chunks.add(randomChunk(rnd, type));
        }
        return chunks;
    }

    public static Chunk randomChunk(Random rnd, int type) {
        int length = 0;
        int height = 0;
        int enemies = 0;
        int variant = rnd.nextInt(1000000);
        if (type == Chunk.FLAT) {
            length = 4 + rnd.nextInt(7);
            enemies = rnd.nextInt(MAX_ENEMIES + 1);
        } else if (type == Chunk.GAP) {
            length = 1 + rnd.nextInt(MAX_GAP);
        } else if (type == Chunk.PIPE) {
            length = 2 + rnd.nextInt(3);
            height = 2 + rnd.nextInt(MAX_PIPE - 1);
            enemies = rnd.nextInt(2);
        } else if (type == Chunk.STAIRS) {
            length = 1 + rnd.nextInt(3);
            height = 2 + rnd.nextInt(MAX_STAIRS - 1);
        } else if (type == Chunk.BLOCKS) {
            length = 3 + rnd.nextInt(5);
            enemies = rnd.nextInt(3);
        } else if (type == Chunk.STEP) {
            length = 3 + rnd.nextInt(4);
            height = 1 + rnd.nextInt(MAX_STEP);
            if (rnd.nextBoolean()) {
                height = -height;
            }
            enemies = rnd.nextInt(2);
        } else if (type == Chunk.CANNON) {
            length = 3 + rnd.nextInt(3);
            height = 1 + rnd.nextInt(MAX_CANNON);
        }
        return new Chunk(type, length, height, enemies, variant);
    }

    public String buildLevel(ArrayList<Chunk> chunks) {
        columns = new ArrayList<char[]>();
        ground = START_GROUND;

        for (int i = 0; i < 6; i++) {
            addGroundColumn();
        }
        columns.get(2)[ground - 1] = 'M';

        for (int i = 0; i < chunks.size(); i++) {
            addChunk(chunks.get(i));
        }

        for (int i = 0; i < 10; i++) {
            addGroundColumn();
        }
        columns.get(columns.size() - 4)[ground - 1] = 'F';

        return columnsToString();
    }

    private void addChunk(Chunk c) {
        Random r = new Random(c.variant);
        if (c.type == Chunk.FLAT) {
            addFlat(c, r);
        } else if (c.type == Chunk.GAP) {
            addGap(c, r);
        } else if (c.type == Chunk.PIPE) {
            addPipe(c, r);
        } else if (c.type == Chunk.STAIRS) {
            addStairs(c, r);
        } else if (c.type == Chunk.BLOCKS) {
            addBlocks(c, r);
        } else if (c.type == Chunk.STEP) {
            addStep(c, r);
        } else if (c.type == Chunk.CANNON) {
            addCannon(c, r);
        }
    }

    private void addFlat(Chunk c, Random r) {
        int start = columns.size();
        for (int i = 0; i < c.length; i++) {
            addGroundColumn();
        }
        if (c.length >= 5 && r.nextInt(3) == 0) {
            for (int x = start + 1; x < start + c.length - 1; x++) {
                columns.get(x)[ground - 3] = 'o';
            }
        }
        placeEnemies(start + 1, c.length - 1, c.enemies, r);
    }

    private void addGap(Chunk c, Random r) {
        addGroundColumn();
        addGroundColumn();
        boolean coins = r.nextBoolean();
        for (int i = 0; i < c.length; i++) {
            char[] col = addEmptyColumn();
            if (coins) {
                col[ground - 4] = 'o';
            }
        }
        addGroundColumn();
        addGroundColumn();
    }

    private void addPipe(Chunk c, Random r) {
        for (int i = 0; i < c.length; i++) {
            addGroundColumn();
        }
        char top = 't';
        if (c.enemies > 0 && c.height < MAX_PIPE) {
            top = 'T';
        }
        char[] left = addGroundColumn();
        char[] right = addGroundColumn();
        for (int y = ground - c.height; y < ground; y++) {
            left[y] = 't';
            right[y] = 't';
        }
        left[ground - c.height] = top;
        right[ground - c.height] = top;
        for (int i = 0; i < c.length; i++) {
            addGroundColumn();
        }
    }

    private void addStairs(Chunk c, Random r) {
        addGroundColumn();
        for (int i = 1; i <= c.height; i++) {
            char[] col = addGroundColumn();
            for (int y = ground - i; y < ground; y++) {
                col[y] = '#';
            }
        }
        boolean gapOnTop = c.height >= 3 && r.nextInt(3) == 0;
        for (int i = 0; i < c.length; i++) {
            if (gapOnTop && i < 2) {
                addEmptyColumn();
            } else {
                char[] col = addGroundColumn();
                for (int y = ground - c.height; y < ground; y++) {
                    col[y] = '#';
                }
            }
        }
        for (int i = c.height; i >= 1; i--) {
            char[] col = addGroundColumn();
            for (int y = ground - i; y < ground; y++) {
                col[y] = '#';
            }
        }
        addGroundColumn();
    }

    private void addBlocks(Chunk c, Random r) {
        addGroundColumn();
        addGroundColumn();
        int start = columns.size();
        for (int i = 0; i < c.length; i++) {
            char[] col = addGroundColumn();
            int pick = r.nextInt(10);
            char block = 'S';
            if (pick < 2) {
                block = '!';
            } else if (pick == 2) {
                block = '@';
            } else if (pick == 3) {
                block = 'C';
            }
            col[ground - 4] = block;
        }
        if (c.length >= 5 && r.nextBoolean()) {
            for (int x = start + 1; x < start + c.length - 1; x++) {
                columns.get(x)[ground - 8] = 'S';
            }
            columns.get(start + c.length / 2)[ground - 8] = '!';
        }
        placeEnemies(start, c.length, c.enemies, r);
        addGroundColumn();
        addGroundColumn();
    }

    private void addStep(Chunk c, Random r) {
        int newGround = ground - c.height;
        if (newGround < MIN_GROUND) {
            newGround = MIN_GROUND;
        }
        if (newGround > MAX_GROUND) {
            newGround = MAX_GROUND;
        }
        ground = newGround;
        int start = columns.size();
        for (int i = 0; i < c.length; i++) {
            addGroundColumn();
        }
        placeEnemies(start + 1, c.length - 1, c.enemies, r);
    }

    private void addCannon(Chunk c, Random r) {
        for (int i = 0; i < c.length; i++) {
            addGroundColumn();
        }
        char[] col = addGroundColumn();
        for (int y = ground - c.height; y < ground; y++) {
            col[y] = '*';
        }
        for (int i = 0; i < c.length; i++) {
            addGroundColumn();
        }
    }

    private void placeEnemies(int start, int width, int count, Random r) {
        if (width <= 0) {
            return;
        }
        for (int i = 0; i < count; i++) {
            int x = start + r.nextInt(width);
            char[] col = columns.get(x);
            if (col[ground - 1] == '-' && col[ground] == 'X') {
                col[ground - 1] = ENEMY_TYPES[r.nextInt(ENEMY_TYPES.length)];
            }
        }
    }

    private char[] addGroundColumn() {
        char[] col = new char[HEIGHT];
        for (int y = 0; y < HEIGHT; y++) {
            if (y >= ground) {
                col[y] = 'X';
            } else {
                col[y] = '-';
            }
        }
        columns.add(col);
        return col;
    }

    private char[] addEmptyColumn() {
        char[] col = new char[HEIGHT];
        for (int y = 0; y < HEIGHT; y++) {
            col[y] = '-';
        }
        columns.add(col);
        return col;
    }

    private String columnsToString() {
        String level = "";
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < columns.size(); x++) {
                level += columns.get(x)[y];
            }
            level += "\n";
        }
        return level;
    }
}
