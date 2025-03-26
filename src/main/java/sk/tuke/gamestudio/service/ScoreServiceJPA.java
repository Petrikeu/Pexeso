/*package sk.tuke.gamestudio.service;

import sk.tuke.gamestudio.entity.Score;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.transaction.Transactional;
import java.util.List;

@Transactional
public class ScoreServiceJPA implements ScoreService {

    @PersistenceContext
    private EntityManager entityManager;


    @Override
    public void addScore(Score score) throws ScoreException {
        entityManager.persist(score);
    }

    @Override
    public List<Score> getTopScores(String game) throws ScoreException {
        List game1 = entityManager.createNamedQuery("Score.getTopScores")
                .setParameter("game", game).setMaxResults(10).getResultList();
        return game1;
    }

    @Override
    public void reset() {
        entityManager.createNamedQuery("Score.resetScores").executeUpdate();
        // alebo:
        // entityManager.createNativeQuery("delete from score").executeUpdate();
    }
}*/
package sk.tuke.gamestudio.service;

import org.springframework.beans.factory.annotation.Autowired;
import sk.tuke.gamestudio.entity.Score;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ScoreServiceJPA implements ScoreService {
    private static final String DELETE = "DELETE FROM score";
    private static final String INSERT = "INSERT INTO score (player, game, value, playedOn) VALUES (?,?,?,?)";
    private static final String SELECT = "SELECT player, game, value, playedOn FROM score WHERE game = ? ORDER BY value DESC LIMIT 5";

    @Autowired
    private DataSource dataSource;

    @Override
    public void addScore(Score score) throws ScoreException {
        try(var connection = dataSource.getConnection();
            var statement = connection.prepareStatement(INSERT)
        ){
            statement.setString(1, score.player());
            statement.setString(2, score.game());
            statement.setInt(3, score.value());
            statement.setTimestamp(4, new Timestamp(score.playedOn().getTime()));
            statement .executeUpdate();
        }catch (SQLException e){
            throw new ScoreException("Error addScore", e);
        }
    }

    @Override
    public List<Score> getTopScores(String game)  throws ScoreException {
        System.out.println(dataSource);
        var scores = new ArrayList<Score>();
        try(var connection = dataSource.getConnection();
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
        try (var connection = dataSource.getConnection();
             var statement = connection.createStatement()
        ) {
            statement.executeUpdate(DELETE);
        } catch (SQLException e) {
            throw new ScoreException("Error reset score", e);
        }
    }
}
