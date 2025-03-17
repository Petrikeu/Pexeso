package sk.tuke.kpi.kp.gamestudio.service;

import sk.tuke.kpi.kp.gamestudio.entity.Score;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ScoreServiceJDBC implements ScoreService {
    private static final String DELETE = "DELETE FROM score";
    private static final String INSERT = "INSERT INTO score (player, game, value, played_at) VALUES (?,?,?,?)";
    //SELECT - 5 najlepsich podla score v databaze, od najmensieho
    private static final String SELECT = "SELECT player, game, value, played_at FROM score WHERE game = ? ORDER BY value ASC LIMIT 5";

    private static final String URL = "jdbc:postgresql://localhost:5432/gamestudio";
    private static final String LOGIN = "postgres";
    private static final String PASSWORD = "WP*uF5e9";

    @Override
    public void addScore(Score score) {
        try(var connection = DriverManager.getConnection(URL, LOGIN, PASSWORD);
            var statement = connection.prepareStatement(INSERT)
        ){
            statement.setString(1, score.player());
            statement.setString(2, score.game());
            statement.setInt(3, score.value());
            statement.setTimestamp(4, new Timestamp(score.playedAt().getTime()));
            statement .executeUpdate();
        }catch (SQLException e){
            throw new ScoreException(e);
        }
    }

    @Override
    public List<Score> getTopScores(String game) {
        var scores = new ArrayList<Score>();
        try(var connection = DriverManager.getConnection(URL, LOGIN, PASSWORD);
            var statement = connection.prepareStatement(SELECT)
        ){
            statement.setString(1, game);
            try(var rs = statement.executeQuery()) {
                while(rs.next()){ //posunie sa na dalsi riadok a vracia true - existuje riadok, false - neexistuje
                    scores.add(new Score(
                            rs.getString(1),
                            rs.getString(2),
                            rs.getInt(3),
                            rs.getTimestamp(4)));
                }
            }
        }catch (SQLException e){
            throw new ScoreException(e);
        }
        return scores;
    }

    @Override
    public void reset() {
        try (var connection = DriverManager.getConnection(URL, LOGIN, PASSWORD);
             var statement = connection.createStatement()
        ) {
            statement.executeUpdate(DELETE);
        } catch (SQLException e) {
            throw new ScoreException(e);
        }
    }
}
