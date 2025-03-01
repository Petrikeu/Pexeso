package sk.tuke.kpi.kp.pexeso.consoleui;

import sk.tuke.kpi.kp.pexeso.core.Bot;
import sk.tuke.kpi.kp.pexeso.core.Field;
import sk.tuke.kpi.kp.pexeso.core.Tile;
import sk.tuke.kpi.kp.pexeso.core.TileState;

import java.util.*;

public class ConsoleUI {
    public ConsoleUI(){
    }
    public void play(Field field){
        printField(field);
        while(!field.isSolved()){
            System.out.println("Write to flip the tile (ROW COLUMN): ");
            handleInput(field);
            printField(field);
            field.handleCoupleTiles();
        }
        System.out.println("You have won!");
    }
    private void handleInput(Field field){
        Scanner scanner = new Scanner(System.in);
        boolean isCorrect = false;
        int inputRow = 0;
        int inputColumn = 0;
        int rows = field.getRowCount();
        int columns = field.getColumnCount();
        while(!isCorrect){
            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.next();
                continue;
            }
            inputRow = scanner.nextInt() - 1;

            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.next();
                continue;
            }
            inputColumn = scanner.nextInt() - 1;
            if(inputRow>=0 && inputColumn>=0 && inputRow<rows && inputColumn<columns){
                if(field.getTile(inputRow, inputColumn).getState()==TileState.GUESSED){
                    System.out.println("This tile has been already GUESSED.");
                    System.out.println("Try again: ");
                    continue;
                }
                isCorrect = true;
            }else{
                System.out.println("Row should be "+1+"-"+rows+", and column "+1+"-"+columns+".");
                System.out.println("Try again: ");
            }
        }
        field.flipTile(inputRow, inputColumn);
    }
    private void printFieldScore(Field field, int pScore, int bScore){
        printField(field);
        System.out.print("      Your Score: "+ pScore +"    Bots Score: "+bScore);
        System.out.println();
    }
    private void printField(Field field){
        System.out.print("  |");
        for(int i=1; i<field.getColumnCount()+1; i++){
            System.out.print(" "+i+" |");
        }
        System.out.println();
        for (int i = 0; i < field.getRowCount(); i++) {
            for (int j = 0; j < field.getColumnCount(); j++) {
                if (field.getTile(i, j).getState() == TileState.NOTFLIPPED){
                    if(j==0) System.out.print((i+1)+" |");
                    System.out.print(" x  ");
                } else {
                    if(j==0) System.out.print((i+1)+" |");
                    System.out.print(" "+field.getTile(i, j).getPairId() + "  ");
                }
            }
            System.out.println();
        }
    }
    public void playerTurn(Field field, Bot bot, Tile firstTile, Tile secondTile){
        System.out.println("Players turn (ROW COLUMN): ");
        handleInput(field);
        printField(field);
        System.out.println("Players turn (ROW COLUMN): ");
        handleInput(field);
        printField(field);
    }
    public void playWithBot(Field field){
        Deque<Tile> botsQueue = null;
        Bot bot = new Bot(botsQueue);
        Tile pFirstTile = null;
        Tile pSecondTile = null;
        int playerScore = 0;
        int botsScore = 0;
        boolean flipped;

        printFieldScore(field, playerScore, botsScore);
        while(!field.isSolved()) {
            playerTurn(field, bot, pFirstTile, pSecondTile);
            flipped = field.handleCoupleTiles();
            if(flipped) playerScore++;
            System.out.print("      Your Score: "+ playerScore +"    Bots Score: "+botsScore);
            System.out.println();
            wait2Sec();
            bot.botsflipTile(field, bot, pFirstTile, pSecondTile);
            printField(field);
            wait2Sec();
            bot.botsflipTile(field, bot, pFirstTile, pSecondTile);
            printField(field);
            flipped = field.handleCoupleTiles();
            if(flipped) botsScore++;
            System.out.print("      Your Score: "+ playerScore +"    Bots Score: "+botsScore);
            System.out.println();
            wait2Sec();
        }
        if(playerScore > botsScore) System.out.println("Congratulations! You have won!");
        else if(botsScore > playerScore) System.out.println("You got outplayed by BOT.");
        else System.out.println("It is a tie.");

        Scanner scanner = new Scanner(System.in);
        boolean isCorrect = false;
        int input = 0;
        while(!isCorrect){
            System.out.println("Do you want to play again? 1/0: ");
            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input! Enter 1 for YES or 0 for NO.");
                scanner.next();
                continue;
            }
            input = scanner.nextInt();
            if(input==1 || input==0) isCorrect = true;
        }
        if(input==1){
            Field newField = new Field(field.getRowCount(), field.getColumnCount());
            playWithBot(newField);
        }
    }
    public void wait2Sec(){
        try {
            Thread.sleep(2000); // Pauza na 2 sekúnd
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

