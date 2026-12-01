package levelGenerators.ssz;

import java.util.ArrayList;
import java.util.Random;

import engine.core.MarioLevelGenerator;
import engine.core.MarioLevelModel;
import engine.core.MarioResult;
import engine.core.MarioTimer;

public class CurveGenerator implements MarioLevelGenerator {
    public static final int SECTIONS = 8;
    public static final int GENERATIONS = 300;
    public static final int CHILDREN = 10;
    public static final int MAX_TRIES = 5;
    public static final int MAX_SAME_TYPE = 4;

    public static final String[] CURVE_NAMES = {"rising", "peak", "twopeaks", "rollercoaster"};
    public static final double[][] CURVES = {
            {2, 5, 8, 11, 14, 17, 20, 24},
            {3, 8, 14, 22, 22, 14, 8, 3},
            {4, 14, 22, 8, 4, 14, 24, 10},
            {4, 20, 4, 20, 4, 20, 4, 20}
    };

    private String curveName;
    private double[] target;
    private long seed;
    private Random rnd;
    private LevelGenerator builder;

    public ArrayList<Chunk> bestChunks;
    public double bestScore;
    public double bestError;
    public int tries;
    public MarioResult result;
    public String progress;

    public CurveGenerator(String curveName, long seed) {
        this.curveName = curveName;
        this.target = getCurve(curveName);
        this.seed = seed;
        this.builder = new LevelGenerator(seed);
    }

    public static double[] getCurve(String name) {
        for (int i = 0; i < CURVE_NAMES.length; i++) {
            if (CURVE_NAMES[i].equals(name)) {
                return CURVES[i];
            }
        }
        System.out.println("Unknown curve " + name + ", using rising");
        return CURVES[0];
    }

    public double[] getTarget() {
        return target;
    }

    @Override
    public String getGeneratedLevel(MarioLevelModel model, MarioTimer timer) {
        rnd = new Random(seed);
        String level = "";
        for (tries = 1; tries <= MAX_TRIES; tries++) {
            bestChunks = search();
            level = builder.buildLevel(bestChunks);
            result = LevelTester.test(level);
            if (LevelTester.isPlayable(result)) {
                break;
            }
        }
        if (tries > MAX_TRIES) {
            tries = MAX_TRIES;
        }
        return level;
    }

    @Override
    public String getGeneratorName() {
        return "SSZCurveGenerator-" + curveName;
    }

    private ArrayList<Chunk> search() {
        progress = "";
        ArrayList<Chunk> parent = LevelGenerator.randomChunks(rnd, LevelGenerator.DEFAULT_CHUNKS);
        double parentScore = score(parent);

        for (int g = 0; g < GENERATIONS; g++) {
            ArrayList<Chunk> bestChild = null;
            double bestChildScore = 0;
            for (int c = 0; c < CHILDREN; c++) {
                ArrayList<Chunk> child = mutate(parent);
                double s = score(child);
                if (bestChild == null || s < bestChildScore) {
                    bestChild = child;
                    bestChildScore = s;
                }
            }
            if (bestChildScore <= parentScore) {
                parent = bestChild;
                parentScore = bestChildScore;
            }
            if (g % 10 == 0 || g == GENERATIONS - 1) {
                progress += g + "," + BatchGenerate.round(parentScore) + "\n";
            }
        }

        bestScore = parentScore;
        bestError = curveError(builder.buildLevel(parent), target);
        return parent;
    }

    private double score(ArrayList<Chunk> chunks) {
        String level = builder.buildLevel(chunks);
        double error = curveError(level, target);
        int[] count = new int[Chunk.NUM_TYPES];
        for (int i = 0; i < chunks.size(); i++) {
            count[chunks.get(i).type]++;
        }
        int missing = 0;
        int extra = 0;
        for (int t = 0; t < Chunk.NUM_TYPES; t++) {
            if (count[t] == 0) {
                missing++;
            }
            if (count[t] > MAX_SAME_TYPE) {
                extra += count[t] - MAX_SAME_TYPE;
            }
        }
        return error + 0.5 * missing + 1.0 * extra;
    }

    public static double curveError(String level, double[] target) {
        double[] actual = LevelMetrics.sectionDifficulty(level, target.length);
        double total = 0;
        for (int i = 0; i < target.length; i++) {
            total += Math.abs(actual[i] - target[i]);
        }
        return total / target.length;
    }

    private ArrayList<Chunk> mutate(ArrayList<Chunk> parent) {
        ArrayList<Chunk> child = new ArrayList<Chunk>();
        for (int i = 0; i < parent.size(); i++) {
            child.add(parent.get(i).copy());
        }

        int numMutations = 1 + rnd.nextInt(2);
        for (int m = 0; m < numMutations; m++) {
            int i = rnd.nextInt(child.size());
            int j = rnd.nextInt(child.size());
            int kind = rnd.nextInt(4);
            if (kind == 0) {
                child.set(i, LevelGenerator.randomChunk(rnd, rnd.nextInt(Chunk.NUM_TYPES)));
            } else if (kind == 1) {
                child.set(i, LevelGenerator.randomChunk(rnd, child.get(i).type));
            } else if (kind == 2) {
                Chunk temp = child.get(i);
                child.set(i, child.get(j));
                child.set(j, temp);
            } else {
                child.set(i, child.get(j).copy());
            }
        }
        return child;
    }
}