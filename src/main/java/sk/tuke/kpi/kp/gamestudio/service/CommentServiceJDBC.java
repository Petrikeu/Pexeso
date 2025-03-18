package sk.tuke.kpi.kp.gamestudio.service;

import sk.tuke.kpi.kp.gamestudio.entity.Comment;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class CommentServiceJDBC implements CommentService {
    //private static final String CREATE = "CREATE TABLE comment (player VARCHAR(64) NOT NULL, game VARCHAR(64) NOT NULL, comment VARCHAR(100) NOT NULL, commentedOn TIMESTAMP NOT NULL)";
    private static final String INSERT = "INSERT INTO comment (player, game, comment, commentedOn) VALUES (?,?,?,?)";
    private static final String SELECT = "SELECT player, game, comment, commentedOn FROM comment WHERE game = ? ORDER BY commentedOn DESC";
    private static final String DELETE = "DELETE FROM comment";

    private static final String URL = "jdbc:postgresql://localhost:5432/gamestudio";
    private static final String LOGIN = "postgres";
    private static final String PASSWORD = "WP*uF5e9";

    @Override
    public void addComment(Comment comment) throws CommentException {
        try(var connection = DriverManager.getConnection(URL, LOGIN, PASSWORD);
            var statement = connection.prepareStatement(INSERT)
        ){
            statement.setString(1, comment.player());
            statement.setString(2, comment.game());
            statement.setString(3, comment.comment());
            statement.setTimestamp(4, new Timestamp(comment.commentedOn().getTime()));
            statement.executeUpdate();
        }catch (SQLException e){
            throw new CommentException("Error with adding comment", e);
        }
    }

    @Override
    public List<Comment> getComments(String game) throws CommentException {
        var comments = new ArrayList<Comment>();
        try(var connection = DriverManager.getConnection(URL, LOGIN, PASSWORD);
            var statement = connection.prepareStatement(SELECT)
        ){
            statement.setString(1, game);
            try(var rs = statement.executeQuery()) {
                while(rs.next()) { //posunie sa na dalsi riadok a vracia true - existuje riadok, false - neexistuje
                    comments.add(new Comment(
                            rs.getString(1),
                            rs.getString(2),
                            rs.getString(3),
                            rs.getTimestamp(4)));
                }
            }
        }catch (SQLException e){
            throw new CommentException("Error getComments", e);
        }
        return comments;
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
