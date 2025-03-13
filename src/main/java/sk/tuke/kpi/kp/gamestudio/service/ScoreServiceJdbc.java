package sk.tuke.kpi.kp.gamestudio.service;

import sk.tuke.kpi.kp.gamestudio.entity.Score;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ScoreServiceJdbc implements ScoreService {
    private static final String CREATE = "CREATE TABLE score (player VARCHAR(64) NOT NULL, game VARCHAR(64) NOT NULL, value INTEGER NOT NULL, played_at TIMESTAMP NOT NULL)";
    private static final String DELETE = "DELETE FROM score";
    private static final String INSERT = "INSERT INTO score (player, game, value, played_at) VALUES (?,?,?)";
    //SELECT - 5 najlepsich podla score v databaze
    private static final String SELECT = "SELECT player, game, value, played_at FROM score WHERE game = ? ORDER BY DESC LIMIT 5";

    private static final String URL = "jdbc.postgresql://host/gamestudio";
    private static final String LOGIN = "postgres";
    private static final String PASSWORD = "postgres";

    @Override
    public void addScore(Score score) {
        try(var connection = DriverManager.getConnection(URL, LOGIN, PASSWORD);
            var statement = connection.prepareStatement(INSERT);
        ){
            statement.setString(1, score.getPlayer());
            statement.setString(2, score.getGame());
            statement.setInt(3, score.getValue());
            statement.setTimestamp(4, new Timestamp(score.getPlayedAt().getTime()));
            statement .executeUpdate();
            //statement.execudeUpdate(DELETE);
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    @Override
    public List<Score> getTopScores(String game) {
        var scores = new ArrayList<Score>();
        try(var connection = DriverManager.getConnection(URL, LOGIN, PASSWORD);
            var statement = connection.prepareStatement(INSERT);
        ){
            statement.setString(1, game);
            try(var rs = statement .executeQuery()) {
                while(rs.next()){ //posunie sa na dalsi riadok a vracia true - existuje riadok, false - neexistuje
                    scores.add(new Score(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getTimestamp(4)));
                }
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return scores;
    }

    @Override
    public void reset() {
        try(var connection = DriverManager.getConnection(URL, LOGIN, PASSWORD);
           //var statement connection.createStatement();
        ){
            //statement.executeUpdate(CREATE);
            //statement.execudeUpdate(DELETE);
        }catch (SQLException e){
            e.printStackTrace();
        }
    }
    //treba databazovy server nainstalovat
}
