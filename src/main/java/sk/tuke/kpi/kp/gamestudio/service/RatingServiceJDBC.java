package sk.tuke.kpi.kp.gamestudio.service;

import sk.tuke.kpi.kp.gamestudio.entity.Rating;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Timestamp;

public class RatingServiceJDBC implements RatingService {
    private static final String DELETE = "DELETE FROM rating";
    private static final String SELECT = "SELECT rating FROM rating WHERE game = ? AND player = ?";
    private static final String SELECTAVG = "SELECT AVG(rating) FROM rating WHERE game = ?";
    private static final String INSERT = "INSERT INTO rating (player, game, rating, ratedOn) VALUES (?,?,?,?) " +
                                        "ON CONFLICT (player, game) DO UPDATE SET rating = EXCLUDED.rating, ratedOn = EXCLUDED.ratedOn";

    private static final String URL = "jdbc:postgresql://localhost:5432/gamestudio";
    private static final String LOGIN = "postgres";
    private static final String PASSWORD = "WP*uF5e9";

    @Override
    public void setRating(Rating rating) throws RatingException {
        if (rating.rating() < 1 || rating.rating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }
        try(var connection = DriverManager.getConnection(URL, LOGIN, PASSWORD);
            var statement = connection.prepareStatement(INSERT)
        ){
            statement.setString(1, rating.player());
            statement.setString(2, rating.game());
            statement.setInt(3, rating.rating());
            statement.setTimestamp(4, new Timestamp(rating.ratedOn().getTime()));
            statement.executeUpdate();
        }catch (SQLException e){
            throw new RatingException("Error with setRating", e);
        }
    }

    @Override
    public int getAverageRating(String game) throws RatingException {
        int averageRating = 0;
        try (var connection = DriverManager.getConnection(URL, LOGIN, PASSWORD);
             var statement = connection.prepareStatement(SELECTAVG)) {

            statement.setString(1, game);

            try (var rs = statement.executeQuery()) {
                if (rs.next()) {
                    averageRating = rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RatingException("Error averageRating", e);
        }
        return averageRating;
    }

    @Override
    public int getRating(String game, String player) throws RatingException {
        int rating = 0;
        try(var connection = DriverManager.getConnection(URL, LOGIN, PASSWORD);
            var statement = connection.prepareStatement(SELECT)
        ){
            statement.setString(1, game);
            statement.setString(2, player);
            try(var rs = statement.executeQuery()) {
                if (rs.next()) { //posunie sa na dalsi riadok a vracia true - existuje riadok, false - neexistuje
                    rating = rs.getInt(1);
                }
            }
        }catch (SQLException e){
            throw new RatingException("Error getRating", e);
        }
        return rating;
    }

    @Override
    public void reset() throws RatingException {
        try (var connection = DriverManager.getConnection(URL, LOGIN, PASSWORD);
             var statement = connection.createStatement()
        ) {
            statement.executeUpdate(DELETE);
        } catch (SQLException e) {
            throw new RatingException("Reset problem with rating.", e);
        }
    }
}
