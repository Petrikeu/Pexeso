package sk.tuke.gamestudio.entity;

import java.util.Date;

public record Comment(String player, String game, String comment, Date commentedOn) {
}