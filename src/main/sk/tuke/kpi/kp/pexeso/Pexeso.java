package sk.tuke.kpi.kp.pexeso;

import sk.tuke.kpi.kp.pexeso.consoleui.ConsoleUI;
import sk.tuke.kpi.kp.pexeso.core.Bot;
import sk.tuke.kpi.kp.pexeso.core.Field;

public class Pexeso {
    public static void main(String[] args){
        Field field = new Field(2, 4);
        ConsoleUI consoleUI = new ConsoleUI();
        //consoleUI.play(field);
        Bot bot = new Bot(4);
        consoleUI.playWithBot(field, bot);
    }
}