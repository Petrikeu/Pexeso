package sk.tuke.gamestudio.entity;

import java.util.Date;

public record Rating(String player, String game, int rating, Date ratedOn) {
}