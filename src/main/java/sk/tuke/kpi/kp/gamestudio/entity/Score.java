package sk.tuke.kpi.kp.gamestudio.entity;

import java.util.Date;

public class Score {
    private String player;
    private String game;
    private int value;
    private Date playedAt;

    public Score(String player, String game, int value, Date playedAt){
        this.player = player;
        this.game = game;
        this.value = value;
        this.playedAt = playedAt;
    }
    public String getPlayer(){
        return this.player;
    }
    public String getGame(){
        return this.game;
    }
    public int getValue(){
        return this.value;
    }
    public Date getPlayedAt(){
        return this.playedAt;
    }
}
