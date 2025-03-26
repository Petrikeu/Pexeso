package sk.tuke.gamestudio.entity;

/*import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.NamedQuery;*/
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

/*Entity
@NamedQuery( name = "Score.getTopScores",
        query = "SELECT s FROM Score s WHERE s.game=:game ORDER BY s.value DESC")
@NamedQuery( name = "Score.resetScores",
        query = "DELETE FROM Score")*/

public final class Score implements Serializable {
   /* @Id
    @GeneratedValue
    private int ident;*/

    private String player;
    private String game;
    private int value;
    private Date playedOn;

    public Score(String player, String game, int value, Date playedOn) {
        this.player = player;
        this.game = game;
        this.value = value;
        this.playedOn = playedOn;
    }

    public Score(){}

    //public int getIdent() { return ident; }
    //public void setIdent(int ident) { this.ident = ident; }

    public String player() {
        return player;}

    public String game() {
        return game;}

    public int value() {
        return value;}

    public Date playedOn() {
        return playedOn;}


    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (Score) obj;
        return Objects.equals(this.player, that.player) &&
                Objects.equals(this.game, that.game) &&
                this.value == that.value &&
                Objects.equals(this.playedOn, that.playedOn);
    }

    @Override
    public int hashCode() {
        return Objects.hash(player, game, value, playedOn);
    }

    @Override
    public String toString() {
        return "Score[" +
                "player=" + player + ", " +
                "game=" + game + ", " +
                "value=" + value + ", " +
                "playedOn=" + playedOn + ']';
    }

}