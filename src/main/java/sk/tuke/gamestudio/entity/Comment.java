package sk.tuke.gamestudio.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

@Entity
public class Comment implements Serializable {
    @Id
    @GeneratedValue
    private int ident;

    private String player;
    private String game;
    private String comment;
    private Date commentedOn;

    public Comment(String player, String game, String comment, Date commentedOn) {
        this.player = player;
        this.game = game;
        this.comment = comment;
        this.commentedOn = commentedOn;
    }

    public Comment(){}

    public int getIdent() { return ident; }

    public void setIdent(int ident) { this.ident = ident; }

    public String getPlayer() {
        return player;}

    public String getGame() {
        return game;}

    public String getComment() {
        return comment;}

    public Date getCommentedOn() {
        return commentedOn;}

    public void setPlayer(String player) { this.player = player;}
    public void setGame(String game){this.game = game;}
    public void setComment(String comment){this.comment = comment;}

    public void setCommentedOn(Date commentedOn) {
        this.commentedOn = commentedOn;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (Comment) obj;
        return Objects.equals(this.player, that.player) &&
                Objects.equals(this.game, that.game) &&
                Objects.equals(this.comment, that.comment) &&
                Objects.equals(this.commentedOn, that.commentedOn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(player, game, comment, commentedOn);
    }

    @Override
    public String toString() {
        return "Comment[" +
                "player=" + player + ", " +
                "game=" + game + ", " +
                "comment=" + comment + ", " +
                "commentedOn=" + commentedOn + ']';
    }
}

