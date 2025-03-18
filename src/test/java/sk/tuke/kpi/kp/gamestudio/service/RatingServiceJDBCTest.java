package sk.tuke.kpi.kp.gamestudio.service;

import org.junit.Before;
import org.junit.Test;
import sk.tuke.kpi.kp.gamestudio.entity.Rating;

import java.util.Date;

import static org.junit.Assert.assertEquals;

public class RatingServiceJDBCTest {
    private RatingService ratingService;

    @Before
    public void setUp(){
        ratingService = new RatingServiceJDBC();
        ratingService.reset();
    }

    @Test
    public void setNewRating() {
        Rating rating = new Rating("Alice", "pexeso", 5, new Date());
        ratingService.setRating(rating);
        int actualRating = ratingService.getRating("pexeso", "Alice");
        assertEquals(5, actualRating);
        reset();
    }

    @Test(expected = IllegalArgumentException.class)
    public void wrongRating(){
        ratingService.setRating(new Rating("Patricia", "pexeso", 6, new Date()));
    }

    @Test
    public void setRatingUpdate() {
        Rating rating = new Rating("Bob", "pexeso", 3, new Date());
        ratingService.setRating(rating);

        Rating updatedRating = new Rating("Bob", "pexeso", 4, new Date());
        ratingService.setRating(updatedRating);

        int actualRating = ratingService.getRating("pexeso", "Bob");
        assertEquals(4, actualRating);
        reset();
    }

    @Test
    public void setRatingMultipleGames() {
        ratingService.setRating(new Rating("Charlie", "pexeso", 5, new Date()));
        ratingService.setRating(new Rating("Charlie", "sudoku", 4, new Date()));

        int pexesoRating = ratingService.getRating("pexeso", "Charlie");
        int sudokuRating = ratingService.getRating("sudoku", "Charlie");

        assertEquals(5, pexesoRating);
        assertEquals(4, sudokuRating);
        reset();
    }

    @Test
    public void getAverageRating() {
        ratingService.setRating(new Rating("Alice", "pexeso", 5, new java.util.Date()));
        ratingService.setRating(new Rating("Bob", "pexeso", 3, new java.util.Date()));
        ratingService.setRating(new Rating("Vlado", "pexeso", 4, new java.util.Date()));

        int averageRating = ratingService.getAverageRating("pexeso");
        int noRating = ratingService.getAverageRating("unknown_game");
        assertEquals(0, noRating);
        assertEquals(4, averageRating);
        reset();
    }

    @Test
    public void getRating() {
        ratingService.setRating(new Rating("John", "pexeso", 4, new java.util.Date()));
        ratingService.setRating(new Rating("Jane", "pexeso", 5, new java.util.Date()));

        int johnRating = ratingService.getRating("pexeso", "John");
        int janeRating = ratingService.getRating("pexeso", "Jane");
        int rating = ratingService.getRating("pexeso", "UnknownPlayer");

        assertEquals(4, johnRating);
        assertEquals(5, janeRating);
        assertEquals(0, rating);
        reset();
    }

    @Test
    public void reset() {
        ratingService.setRating(new Rating("Patricia", "pexeso", 5, new Date()));
        ratingService.reset();
        assertEquals(0, ratingService.getRating("pexeso", "Patricia"));
    }
}