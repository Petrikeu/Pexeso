package sk.tuke.kpi.kp.gamestudio.service;

import org.junit.Before;
import org.junit.Test;
import sk.tuke.kpi.kp.gamestudio.entity.Score;

import java.util.Date;

import static org.junit.Assert.assertEquals;

public class ScoreServiceTest {
    private ScoreService scoreService;

    @Before
    public void setUp(){
        scoreService = new ScoreServiceJDBC();
        scoreService.reset();
    }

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
        scoreService.addScore(new Score("Jano", "pexeso", 24, new Date()));
        scoreService.addScore(new Score("Zuza", "mines", 23, new Date()));
        scoreService.addScore(new Score("Fero", "pexeso", 22, new Date()));
        scoreService.addScore(new Score("Jozo", "pexeso", 21, new Date()));
        scoreService.addScore(new Score("Jaro", "pexeso", 20, new Date()));

        var scores = scoreService.getTopScores("pexeso");
        assertEquals(4, scores.size());

        var score = scores.get(3);
        assertEquals("Jaro", score.player());
        assertEquals("pexeso", score.game());
        assertEquals(20, score.value());

        score = scores.get(2);
        assertEquals("Jozo", score.player());
        assertEquals("pexeso", score.game());
        assertEquals(21, score.value());

        score = scores.get(1);
        assertEquals("Fero", score.player());
        assertEquals("pexeso", score.game());
        assertEquals(22, score.value());

        score = scores.getFirst();
        assertEquals("Jano", score.player());
        assertEquals("pexeso", score.game());
        assertEquals(24, score.value());
        reset();
    }
    @Test
    public void reset() {
        scoreService.reset();
        assertEquals(0, scoreService.getTopScores("Pexeso").size());
    }
}