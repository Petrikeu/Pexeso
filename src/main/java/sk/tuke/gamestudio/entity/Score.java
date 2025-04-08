package sk.tuke.gamestudio.entity;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

@Entity
public class Score implements Serializable {
    @Id
    @GeneratedValue
    private int ident;

    private String player;
    private String game;
    private int value;
    private Date played_on;

    public Score(String player, String game, int value, Date playedOn) {
        this.player = player;
        this.game = game;
        this.value = value;
        this.played_on = playedOn;
    }

    public Score(){}

    public int getIdent() { return ident; }

    public void setIdent(int ident) { this.ident = ident; }

    public String getPlayer() {
        return player;}

    public String getGame() {
        return game;}

    public int getValue() {
        return value;}

    public Date getPlayed_on() {
        return played_on;}


    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (Score) obj;
        return Objects.equals(this.player, that.player) &&
                Objects.equals(this.game, that.game) &&
                this.value == that.value &&
                Objects.equals(this.played_on, that.played_on);
    }

    @Override
    public int hashCode() {
        return Objects.hash(player, game, value, played_on);
    }

    @Override
    public String toString() {
        return "Score[" +
                "player=" + player + ", " +
                "game=" + game + ", " +
                "value=" + value + ", " +
                "playedOn=" + played_on + ']';
    }

}