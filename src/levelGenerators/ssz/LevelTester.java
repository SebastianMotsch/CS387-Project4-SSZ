package levelGenerators.ssz;

import engine.core.MarioGame;
import engine.core.MarioResult;
import engine.helper.GameStatus;

public class LevelTester {
    public static int timeLimit(String level) {
        int width = level.split("\\r?\\n")[0].length();
        return 10 + width / 15;
    }

    public static MarioResult test(String level) {
        MarioGame game = new MarioGame();
        return game.runGame(new agents.robinBaumgarten.Agent(), level, timeLimit(level), 0, false);
    }

    public static boolean isPlayable(MarioResult result) {
        return result.getGameStatus() == GameStatus.WIN;
    }
}