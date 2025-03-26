package sk.tuke.gamestudio.pexeso;

import sk.tuke.gamestudio.pexeso.consoleui.ConsoleUI;
import sk.tuke.gamestudio.pexeso.core.Field;

public class Main {
    public static void main(String[] args) {
        Field field = new Field(2,4);
        var consoleUI = new ConsoleUI(field);
        consoleUI.showGameMenu();
    }
}
