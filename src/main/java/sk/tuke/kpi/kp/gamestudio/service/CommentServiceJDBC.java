package sk.tuke.kpi.kp.gamestudio.service;

import sk.tuke.kpi.kp.gamestudio.entity.Comment;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

public class CommentServiceJDBC implements CommentService {
    private static final String CREATE = "CREATE TABLE comment (player VARCHAR(64) NOT NULL, game VARCHAR(64) NOT NULL, comment VARCHAR(100) NOT NULL, commented_on TIMESTAMP NOT NULL)";
    private static final String INSERT = "INSERT INTO comment (player, game, comment, commented_on) VALUES (?, ?, ?, ?)";
    //private static final String SELECT = "SELECT player, game, value, played_at FROM score WHERE game = ? ORDER BY value DESC LIMIT 5";
    private static final String DELETE = "DELETE FROM comment";

    private static final String URL = "jdbc:postgresql://localhost:5432/gamestudio";
    private static final String LOGIN = "postgres";
    private static final String PASSWORD = "WP*uF5e9";

    @Override
    public void addComment(Comment comment) throws CommentException {

    }

    @Override
    public List<Comment> getComments(String game) throws CommentException {
        return List.of();
    }

    @Override
    public void reset() throws CommentException {
        try (var connection = DriverManager.getConnection(URL, LOGIN, PASSWORD);
             var statement = connection.createStatement()
        ) {
            statement.executeUpdate(DELETE);
        } catch (SQLException e) {
            throw new CommentException("Reset problem with comment.", e);
        }
    }
}
