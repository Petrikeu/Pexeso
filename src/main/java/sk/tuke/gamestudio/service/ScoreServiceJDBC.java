package sk.tuke.gamestudio.service;

import sk.tuke.gamestudio.entity.Score;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ScoreServiceJDBC implements ScoreService {
    private static final String DELETE = "DELETE FROM score";
    private static final String INSERT = "INSERT INTO score (player, game, value, played_on) VALUES (?,?,?,?)";
    private static final String SELECT = "SELECT player, game, value, played_on FROM score WHERE game = ? ORDER BY value DESC LIMIT 5";

    private static final String URL = "jdbc:postgresql://localhost:5432/gamestudio";
    private static final String LOGIN = "postgres";
    private static final String PASSWORD = "WP*uF5e9";

    @Override
    public void addScore(Score score) throws ScoreException {
        try(var connection = DriverManager.getConnection(URL, LOGIN, PASSWORD);
            var statement = connection.prepareStatement(INSERT)
        ){
            statement.setString(1, score.getPlayer());
            statement.setString(2, score.getGame());
            statement.setInt(3, score.getValue());
            statement.setTimestamp(4, new Timestamp(score.getPlayed_on().getTime()));
            statement .executeUpdate();
        }catch (SQLException e){
            throw new ScoreException("Error addScore", e);
        }
    }

    @Override
    public List<Score> getTopScores(String game)  throws ScoreException {
        var scores = new ArrayList<Score>();
        try(var connection = DriverManager.getConnection(URL, LOGIN, PASSWORD);
            var statement = connection.prepareStatement(SELECT)
        ){
            statement.setString(1, game);
            try(var rs = statement.executeQuery()) {
                while(rs.next()) { //posunie sa na dalsi riadok a vracia true - existuje riadok, false - neexistuje
                    scores.add(new Score(
                            rs.getString(1),
                            rs.getString(2),
                            rs.getInt(3),
                            rs.getTimestamp(4)));
                }
            }
        }catch (SQLException e){
            throw new ScoreException("Error getTopScores", e);
        }
        return scores;
    }

    @Override
    public void reset()  throws ScoreException {
        try (var connection = DriverManager.getConnection(URL, LOGIN, PASSWORD);
             var statement = connection.createStatement()
        ) {
            statement.executeUpdate(DELETE);
        } catch (SQLException e) {
            throw new ScoreException("Error reset score", e);
        }
    }
}
