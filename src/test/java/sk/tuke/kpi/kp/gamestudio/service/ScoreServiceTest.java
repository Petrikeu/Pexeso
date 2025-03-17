package sk.tuke.kpi.kp.gamestudio.service;

import org.junit.Test;
import sk.tuke.kpi.kp.gamestudio.entity.Score;

import java.util.Date;

import static org.junit.Assert.assertEquals;

public class ScoreServiceTest {
    private final ScoreService scoreService = new ScoreServiceJDBC();

    @Test
    public void addScore() {
        scoreService.reset();
        scoreService.addScore(new Score("Jano", "Pexeso", 150, new Date()));
        var scores = scoreService.getTopScores("Pexeso");
        assertEquals(1, scores.size());
        var score = scores.getFirst();
        assertEquals("Jano", score.player());
        assertEquals("Pexeso", score.game());
        assertEquals(150, score.value());
    }
    @Test
    public void getTopScores() {
        scoreService.reset();
        scoreService.addScore(new Score("Jano", "Pexeso", 24, new Date()));
        scoreService.addScore(new Score("Zuza", "mines", 23, new Date()));
        scoreService.addScore(new Score("Fero", "Pexeso", 22, new Date()));
        scoreService.addScore(new Score("Jozo", "Pexeso", 21, new Date()));
        scoreService.addScore(new Score("Jaro", "Pexeso", 20, new Date()));

        var scores = scoreService.getTopScores("Pexeso");
        assertEquals(4, scores.size());

        var score = scores.getFirst();
        assertEquals("Jaro", score.player());
        assertEquals("Pexeso", score.game());
        assertEquals(20, score.value());

        score = scores.get(1);
        assertEquals("Jozo", score.player());
        assertEquals("Pexeso", score.game());
        assertEquals(21, score.value());

        score = scores.get(2);
        assertEquals("Fero", score.player());
        assertEquals("Pexeso", score.game());
        assertEquals(22, score.value());

        score = scores.get(3);
        assertEquals("Jano", score.player());
        assertEquals("Pexeso", score.game());
        assertEquals(24, score.value());
    }
    @Test
    public void reset() {
        scoreService.reset();
        assertEquals(0, scoreService.getTopScores("Pexeso").size());
    }
}