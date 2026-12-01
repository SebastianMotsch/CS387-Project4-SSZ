import engine.core.MarioGame;
import engine.core.MarioLevelModel;
import engine.core.MarioResult;
import engine.core.MarioTimer;

public class GenerateLevel {
    public static void printResults(MarioResult result) {
        System.out.println("****************************************************************");
        System.out.println("Game Status: " + result.getGameStatus().toString() +
                " Percentage Completion: " + result.getCompletionPercentage());
        System.out.println("Lives: " + result.getCurrentLives() + " Coins: " + result.getCurrentCoins() +
                " Remaining Time: " + (int) Math.ceil(result.getRemainingTime() / 1000f));
        System.out.println("Mario State: " + result.getMarioMode() +
                " (Mushrooms: " + result.getNumCollectedMushrooms() + " Fire Flowers: " + result.getNumCollectedFireflower() + ")");
        System.out.println("Total Kills: " + result.getKillsTotal() + " (Stomps: " + result.getKillsByStomp() +
                " Fireballs: " + result.getKillsByFire() + " Shells: " + result.getKillsByShell() +
                " Falls: " + result.getKillsByFall() + ")");
        System.out.println("Bricks: " + result.getNumDestroyedBricks() + " Jumps: " + result.getNumJumps() +
                " Max X Jump: " + result.getMaxXJump() + " Max Air Time: " + result.getMaxJumpAirTime());
        System.out.println("****************************************************************");
    }

    public static void main(String[] args) {
        long seed = 1;
        boolean human = false;
        if (args.length > 0) {
            seed = Long.parseLong(args[0]);
        }
        if (args.length > 1 && args[1].equals("human")) {
            human = true;
        }

        levelGenerators.ssz.LevelGenerator generator = new levelGenerators.ssz.LevelGenerator(seed);
        String level = generator.getGeneratedLevel(new MarioLevelModel(150, 16), new MarioTimer(5 * 60 * 60 * 1000));
        System.out.println("Seed: " + seed);
        System.out.println("Chunks: " + generator.getLastChunks());
        System.out.println(level);

        MarioGame game = new MarioGame();
        if (human) {
            printResults(game.playGame(level, 200, 0));
        } else {
            printResults(game.runGame(new agents.robinBaumgarten.Agent(), level, 40, 0, true));
        }
    }
}
