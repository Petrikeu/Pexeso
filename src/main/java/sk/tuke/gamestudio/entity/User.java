package sk.tuke.gamestudio.entity;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "Users")
public class User implements Serializable {
    @Id
    private String player;
    @Id
    private String game;

    private String password;

    public User(){
    }

    public User(String player, String password, String game){
        this.player = player;
        this.password = password;
        this.game = game;
    }

    public String getPlayer(){
        return player;
    }

    public String getPassword(){
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getGame(){
        return game;
    }

    public void setPlayer(String player){
        this.player = player;
    }
}
