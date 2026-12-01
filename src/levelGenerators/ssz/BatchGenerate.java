package levelGenerators.ssz;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

import engine.core.MarioLevelModel;
import engine.core.MarioResult;
import engine.core.MarioTimer;

public class BatchGenerate {
    public static void main(String[] args) {
        int count = 25;
        long seed = 1;
        String folder = "levels/SSZ/chunk/";
        if (args.length > 0) {
            count = Integer.parseInt(args[0]);
        }
        if (args.length > 1) {
            seed = Long.parseLong(args[1]);
        }
        if (args.length > 2) {
            folder = args[2];
        }
        if (!folder.endsWith("/")) {
            folder = folder + "/";
        }

        new File(folder).mkdirs();
        new File("results").mkdirs();

        String csv = "seed,file,width,enemies,gapColumns,maxGap,blocks,coins,difficulty,verticality,status,completion,jumps,kills,seconds,chunks\n";
        int saved = 0;
        int tried = 0;
        double totalDifficulty = 0;
        double totalVerticality = 0;
        double totalSeconds = 0;

        while (saved < count && tried < count * 5) {
            LevelGenerator generator = new LevelGenerator(seed);
            String level = generator.getGeneratedLevel(new MarioLevelModel(150, 16), new MarioTimer(5 * 60 * 1000));
            LevelMetrics metrics = new LevelMetrics(level);

            long start = System.currentTimeMillis();
            MarioResult result = LevelTester.test(level);
            double seconds = (System.currentTimeMillis() - start) / 1000.0;
            totalSeconds += seconds;
            tried++;

            String file = "";
            if (LevelTester.isPlayable(result)) {
                saved++;
                file = "lvl-" + saved + ".txt";
                writeFile(folder + file, level);
                totalDifficulty += metrics.difficulty;
                totalVerticality += metrics.verticality;
            }

            csv += seed + "," + file + "," + metrics.width + "," + metrics.enemies + "," + metrics.gapColumns + ","
                    + metrics.maxGap + "," + metrics.blocks + "," + metrics.coins + "," + round(metrics.difficulty) + ","
                    + round(metrics.verticality) + "," + result.getGameStatus() + "," + round(result.getCompletionPercentage()) + ","
                    + result.getNumJumps() + "," + result.getKillsTotal() + "," + round(seconds) + ","
                    + chunksToString(generator.getLastChunks()) + "\n";

            System.out.println("seed " + seed + ": " + result.getGameStatus() + " (" + round(seconds) + "s) " + metrics);
            seed++;
        }

        writeFile("results/chunk_batch.csv", csv);

        System.out.println();
        System.out.println("Levels tried: " + tried);
        System.out.println("Levels saved: " + saved);
        System.out.println("Pass rate: " + round(100.0 * saved / tried) + "%");
        if (saved > 0) {
            System.out.println("Average difficulty: " + round(totalDifficulty / saved));
            System.out.println("Average verticality: " + round(totalVerticality / saved));
        }
        System.out.println("Average test time: " + round(totalSeconds / tried) + "s");
    }

    public static String chunksToString(ArrayList<Chunk> chunks) {
        String s = "";
        for (int i = 0; i < chunks.size(); i++) {
            if (i > 0) {
                s += " ";
            }
            s += chunks.get(i).toString();
        }
        return s;
    }

    public static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }

    public static void writeFile(String path, String text) {
        try {
            FileWriter writer = new FileWriter(path);
            writer.write(text);
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
