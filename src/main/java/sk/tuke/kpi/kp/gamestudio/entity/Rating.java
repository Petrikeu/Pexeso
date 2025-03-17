package sk.tuke.kpi.kp.gamestudio.entity;

import java.util.Date;

public record Rating(String player, String game, int rating, Date ratedOn) {
}