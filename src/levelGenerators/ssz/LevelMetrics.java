package levelGenerators.ssz;

public class LevelMetrics {
    public int width;
    public int enemies;
    public int gapColumns;
    public int maxGap;
    public int blocks;
    public int coins;
    public int heightChange;
    public double difficulty;
    public double verticality;

    public LevelMetrics(String level) {
        String[] rows = level.split("\\r?\\n");
        width = rows[0].length();
        int height = rows.length;
        char[][] map = new char[width][height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                map[x][y] = rows[y].charAt(x);
            }
        }

        int currentGap = 0;
        int lastTop = -1;
        for (int x = 0; x < width; x++) {
            if (map[x][height - 1] == '-') {
                gapColumns++;
                currentGap++;
                if (currentGap > maxGap) {
                    maxGap = currentGap;
                }
            } else {
                currentGap = 0;
            }

            int top = topSolid(map, x, height);
            if (top >= 0) {
                if (lastTop >= 0) {
                    heightChange += Math.abs(top - lastTop);
                }
                lastTop = top;
            }

            for (int y = 0; y < height; y++) {
                char c = map[x][y];
                if (isEnemy(c)) {
                    enemies++;
                }
                if (c == 'T' && (x == 0 || map[x - 1][y] != 'T')) {
                    enemies++;
                }
                if (c == '*' && (y == 0 || map[x][y - 1] != '*')) {
                    enemies++;
                }
                if (isBlock(c)) {
                    blocks++;
                }
                if (c == 'o') {
                    coins++;
                }
            }
        }

        difficulty = 100.0 * (enemies + gapColumns) / width;
        verticality = 100.0 * heightChange / width;
    }

    private int topSolid(char[][] map, int x, int height) {
        for (int y = 0; y < height; y++) {
            char c = map[x][y];
            if (c == 'X' || c == '#' || c == 't' || c == 'T' || c == '*') {
                return y;
            }
        }
        return -1;
    }

    private boolean isEnemy(char c) {
        return "gGkKrRyYE".indexOf(c) >= 0;
    }

    private boolean isBlock(char c) {
        return "S!@CQU?".indexOf(c) >= 0;
    }

    public String toString() {
        return String.format("width=%d enemies=%d gaps=%d maxGap=%d blocks=%d coins=%d difficulty=%.1f verticality=%.1f",
                width, enemies, gapColumns, maxGap, blocks, coins, difficulty, verticality);
    }
}