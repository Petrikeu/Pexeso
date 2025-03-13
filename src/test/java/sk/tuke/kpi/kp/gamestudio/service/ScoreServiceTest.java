package sk.tuke.kpi.kp.gamestudio.service;

import junit.framework.TestCase;
import org.junit.Test;
import sk.tuke.kpi.kp.gamestudio.entity.Score;

import java.util.Date;

import static org.junit.Assert.assertEquals;

public class ScoreServiceTest {
    private ScoreService scoreService;

    @Test
    public void addScore() {
        scoreService.reset();
        scoreService.addScore(new Score("Jano", "Pexeso", 150, new Date()));
        var scores = scoreService.getTopScores("Pexeso");
        assertEquals(1, scores.size());
        var score = scores.get(0);
        assertEquals("Jano", score.getPlayer());
        assertEquals("Pexeso", score.getGame());
        assertEquals(150, score.getValue());
    }
    @Test
    public void getTopScores() {
        scoreService.reset();
        scoreService.addScore(new Score("Jano", "Pexeso", 150, new Date()));
        scoreService.addScore(new Score("Zuza", "mines", 120, new Date()));
        scoreService.addScore(new Score("Fero", "Pexeso", 110, new Date()));
        scoreService.addScore(new Score("Jozo", "Pexeso", 10, new Date()));
        scoreService.addScore(new Score("Jaro", "Pexeso", 1110, new Date()));

        var scores = scoreService.getTopScores("Pexeso");
        assertEquals(4, scores.size());

        var score = scores.get(0);
        assertEquals("Jano", score.getPlayer());
        assertEquals("Pexeso", score.getGame());
        assertEquals(150, score.getValue());

        /*score = scores.get(0);
        assertEquals("Jano", score.getPlayer());
        assertEquals("Pexeso", score.getGame());
        assertEquals(150, score.getValue());*/
    }
    @Test
    public void reset() {
        scoreService.reset();
        assertEquals(0, scoreService.getTopScores("Pexeso").size());
    }
}