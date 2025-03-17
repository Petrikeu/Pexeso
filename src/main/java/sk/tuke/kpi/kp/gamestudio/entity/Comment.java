package sk.tuke.kpi.kp.gamestudio.entity;

import java.util.Date;

public record Comment(String player, String game, int points, Date commentedOn) {
}