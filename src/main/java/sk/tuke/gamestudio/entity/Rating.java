package sk.tuke.gamestudio.entity;

import javax.persistence.Entity;
import javax.persistence.Id;
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

@Entity
public class Rating implements Serializable {
    @Id
    private String player;
    @Id
    private String game;
    private int rating;
    private Date ratedOn;

    public Rating(String player, String game, int rating, Date ratedOn) {
        this.player = player;
        this.game = game;
        this.rating = rating;
        this.ratedOn = ratedOn;
    }

    public Rating(){}

    public String getPlayer() {
        return player;
    }

    public String getGame() {
        return game;
    }

    public int getRating() {
        return rating;
    }

    public Date getRatedOn() {
        return ratedOn;
    }

    public void setRating(int rating){
        this.rating = rating;
    }

    public void setRatedOn(Date ratedOn){
        this.ratedOn = ratedOn;
    }

    public void setPlayer(String player) {this.player = player;}

    public void setGame(String game) {this.game = game;}

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (Rating) obj;
        return Objects.equals(this.player, that.player) &&
                Objects.equals(this.game, that.game) &&
                this.rating == that.rating &&
                Objects.equals(this.ratedOn, that.ratedOn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(player, game, rating, ratedOn);
    }

    @Override
    public String toString() {
        return "Rating[" +
                "player=" + player + ", " +
                "game=" + game + ", " +
                "rating=" + rating + ", " +
                "ratedOn=" + ratedOn + ']';
    }

}