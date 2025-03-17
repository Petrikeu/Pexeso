package sk.tuke.kpi.kp.gamestudio.pexeso.core;

import java.util.HashMap;
import java.util.Map;

public class ScoreManager {
    public static final int PLAYER1 = 1;
    public static final int PLAYER2 = 2;
    public static final int BOT = 0;

    private final Map<Integer, Integer> scores = new HashMap<>();

    public ScoreManager(){
        reset();
    }

    public void reset(){
        scores.put(PLAYER1, 0);
        scores.put(PLAYER2, 0);
        scores.put(BOT, 0);
    }

    public int getScore(int playerId){
        return scores.getOrDefault(playerId, 0);
    }

    public void incrementScore(int playerId){
        scores.put(playerId, scores.get(playerId) + 1);
    }
}
