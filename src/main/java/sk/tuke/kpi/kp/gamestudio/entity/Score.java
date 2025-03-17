package sk.tuke.kpi.kp.gamestudio.entity;

import java.util.Date;

public record Score(String player, String game, int value, Date playedAt) {
}