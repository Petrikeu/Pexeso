package sk.tuke.kpi.kp.pexeso;

import sk.tuke.kpi.kp.pexeso.consoleui.ConsoleUI;

public class Pexeso {
    public static void main(String[] args) {
        ConsoleUI consoleUI = new ConsoleUI();
        consoleUI.play();
        System.out.println("CONGRATS!");
        consoleUI.getScanner().close();
    }
}