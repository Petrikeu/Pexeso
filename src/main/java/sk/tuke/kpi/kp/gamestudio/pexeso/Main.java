package sk.tuke.kpi.kp.gamestudio.pexeso;

import sk.tuke.kpi.kp.gamestudio.pexeso.consoleui.ConsoleUI;
import sk.tuke.kpi.kp.gamestudio.pexeso.core.Field;

public class Main {
    public static void main(String[] args) {
        Field field = new Field(4, 5);
        ConsoleUI consoleUI = new ConsoleUI();
        consoleUI.play(field);
    }
}
