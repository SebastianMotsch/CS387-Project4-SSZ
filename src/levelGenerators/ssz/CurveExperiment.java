package levelGenerators.ssz;

import java.io.File;
import java.util.ArrayList;
import java.util.Random;

import engine.core.MarioLevelModel;
import engine.core.MarioTimer;

public class CurveExperiment {
    public static void main(String[] args) {
        int levelsPerCurve = 5;
        int randomSamples = CurveGenerator.GENERATIONS * CurveGenerator.CHILDREN;
        if (args.length > 0) {
            levelsPerCurve = Integer.parseInt(args[0]);
        }
        if (args.length > 1) {
            randomSamples = Integer.parseInt(args[1]);
        }

        String folder = "levels/SSZ/curve/";
        new File(folder).mkdirs();
        new File("results").mkdirs();

        String resultsCsv = "curve,seed,file,status,tries,randomAvgError,randomBestError,searchError,difficulty,verticality,width,jumps,seconds,chunks\n";
        String sectionsCsv = "curve,seed,section,target,actual\n";
        String progressCsv = "curve,seed,generation,score\n";
        String summary = "curve,levels,playable,randomAvgError,randomBestError,searchError\n";

        long totalStart = System.currentTimeMillis();

        for (int c = 0; c < CurveGenerator.CURVE_NAMES.length; c++) {
            String name = CurveGenerator.CURVE_NAMES[c];
            double sumRandomAvg = 0;
            double sumRandomBest = 0;
            double sumSearch = 0;
            int playable = 0;

            for (int i = 1; i <= levelsPerCurve; i++) {
                long seed = i;
                long start = System.currentTimeMillis();

                CurveGenerator generator = new CurveGenerator(name, seed);
                String level = generator.getGeneratedLevel(new MarioLevelModel(150, 16), new MarioTimer(5 * 60 * 1000));
                double seconds = (System.currentTimeMillis() - start) / 1000.0;

                LevelGenerator randomBuilder = new LevelGenerator(seed);
                Random r = new Random(seed + 1000);
                double randomTotal = 0;
                double randomBest = Double.MAX_VALUE;
                for (int k = 0; k < randomSamples; k++) {
                    ArrayList<Chunk> chunks = LevelGenerator.randomChunks(r, LevelGenerator.DEFAULT_CHUNKS);
                    double error = CurveGenerator.curveError(randomBuilder.buildLevel(chunks), generator.getTarget());
                    randomTotal += error;
                    if (error < randomBest) {
                        randomBest = error;
                    }
                }
                double randomAvg = randomTotal / randomSamples;

                String file = "";
                boolean win = LevelTester.isPlayable(generator.result);
                if (win) {
                    playable++;
                    file = name + "-" + i + ".txt";
                    BatchGenerate.writeFile(folder + file, level);
                }

                sumRandomAvg += randomAvg;
                sumRandomBest += randomBest;
                sumSearch += generator.bestError;

                LevelMetrics metrics = new LevelMetrics(level);
                resultsCsv += name + "," + seed + "," + file + "," + generator.result.getGameStatus() + "," + generator.tries + ","
                        + BatchGenerate.round(randomAvg) + "," + BatchGenerate.round(randomBest) + ","
                        + BatchGenerate.round(generator.bestError) + "," + BatchGenerate.round(metrics.difficulty) + ","
                        + BatchGenerate.round(metrics.verticality) + "," + metrics.width + "," + generator.result.getNumJumps() + ","
                        + BatchGenerate.round(seconds) + "," + BatchGenerate.chunksToString(generator.bestChunks) + "\n";

                double[] actual = LevelMetrics.sectionDifficulty(level, CurveGenerator.SECTIONS);
                for (int s = 0; s < actual.length; s++) {
                    sectionsCsv += name + "," + seed + "," + s + "," + generator.getTarget()[s] + "," + BatchGenerate.round(actual[s]) + "\n";
                }

                String[] lines = generator.progress.split("\n");
                for (int p = 0; p < lines.length; p++) {
                    if (!lines[p].isEmpty()) {
                        progressCsv += name + "," + seed + "," + lines[p] + "\n";
                    }
                }

                System.out.println(name + " seed " + seed + ": " + generator.result.getGameStatus() + " after " + generator.tries
                        + " tries | random avg " + BatchGenerate.round(randomAvg) + " | best random " + BatchGenerate.round(randomBest)
                        + " | search " + BatchGenerate.round(generator.bestError) + " | " + BatchGenerate.round(seconds) + "s");
            }

            summary += name + "," + levelsPerCurve + "," + playable + "," + BatchGenerate.round(sumRandomAvg / levelsPerCurve) + ","
                    + BatchGenerate.round(sumRandomBest / levelsPerCurve) + "," + BatchGenerate.round(sumSearch / levelsPerCurve) + "\n";
        }

        BatchGenerate.writeFile("results/curve_results.csv", resultsCsv);
        BatchGenerate.writeFile("results/curve_sections.csv", sectionsCsv);
        BatchGenerate.writeFile("results/curve_progress.csv", progressCsv);
        BatchGenerate.writeFile("results/curve_summary.csv", summary);

        System.out.println();
        System.out.println("Average error per curve (lower is better):");
        System.out.println(summary);
        System.out.println("Total time: " + BatchGenerate.round((System.currentTimeMillis() - totalStart) / 60000.0) + " minutes");
    }
}