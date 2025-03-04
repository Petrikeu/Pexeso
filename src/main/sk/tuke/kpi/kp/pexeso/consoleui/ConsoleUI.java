package sk.tuke.kpi.kp.pexeso.consoleui;

import sk.tuke.kpi.kp.pexeso.core.Bot;
import sk.tuke.kpi.kp.pexeso.core.Field;
import sk.tuke.kpi.kp.pexeso.core.Tile;
import sk.tuke.kpi.kp.pexeso.core.TileState;

import java.util.*;

public class ConsoleUI {
    public static final String CYAN = "\033[0;36m";
    public static final String BLUE = "\033[0;34m";
    public static final String RED = "\033[0;31m";
    public static final String RESET = "\033[0m";  // Resetuje farbu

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
    private Tile handleInput(Field field){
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
        return field.getTile(inputRow, inputColumn);
    }
    private void printScore(int pScore, int bScore){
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
                    System.out.print(BLUE+" x  "+RESET);
                } else {
                    if(j==0) System.out.print((i+1)+" |");
                    System.out.print(CYAN+" "+field.getTile(i, j).getPairId() + "  "+RESET);
                }
            }
            System.out.println();
        }
    }
    public List<Tile> playerTurn(Field field){
        System.out.println("Players turn (ROW COLUMN): ");
        Tile first = handleInput(field);
        printField(field);
        System.out.println("Players turn (ROW COLUMN): ");
        Tile second = handleInput(field);
        if(first == second) return null;
        printField(field);
        List<Tile> flippedTiles = field.getFlippedTiles();
        if (flippedTiles.size() != 2) {
            throw new IllegalStateException("Error: More or less than 2 tiles were flipped.");
        }
        return flippedTiles;
    }
    public void playWithBot(Field field, Bot bot){
        int playerScore = 0;
        int botsScore = 0;
        boolean guessed;

        printField(field);
        printScore(playerScore, botsScore);
        while(!field.isSolved()) {
            //players turn
            List<Tile> playerFlippedTiles = playerTurn(field);
            if (playerFlippedTiles == null){
                System.out.println("You broke the rule, can not flip one tile two times! YOU LOST.");
                break;
            }
            guessed = field.handleCoupleTiles();
            if(guessed) {
                playerScore++;
                printScore(playerScore, botsScore);
            }else {
                printScore(playerScore, botsScore);
                bot.addToQueue(bot.getBotsQueue(), playerFlippedTiles.get(0), bot.getDifficulty());
                bot.addToQueue(bot.getBotsQueue(), playerFlippedTiles.get(1), bot.getDifficulty());
            }
            printBotsQueue(bot);
            //check for two same in botsQueue
            Tile flippedByBot1;
            Tile flippedByBot2;
            List<Tile> twoSameInQueue = bot.lookForSameInQueue();
            if(twoSameInQueue != null){
                System.out.println("Bot: I remember this one!");
                field.flipTile(twoSameInQueue.getFirst().getRow(), twoSameInQueue.getFirst().getColumn());
                System.out.println(field.getTile(twoSameInQueue.get(0).getRow(), twoSameInQueue.get(0).getColumn()).getPairId());
                wait2Sec();
                printField(field);
                field.flipTile(twoSameInQueue.get(1).getRow(), twoSameInQueue.get(1).getColumn());
                System.out.println(field.getTile(twoSameInQueue.get(1).getRow(), twoSameInQueue.get(1).getColumn()).getPairId());
                wait2Sec();
                printField(field);
                guessed = field.handleCoupleTiles();
                if(guessed) botsScore++;
            }else {
                //bots turn 1
                wait2Sec();
                flippedByBot1 = bot.botsFlipTile(field, playerFlippedTiles, 1);
                printField(field);
                //bots turn 2
                wait2Sec();
                if (bot.isIdInQueue(flippedByBot1) != null) {
                    flippedByBot2 = bot.isIdInQueue(flippedByBot1);
                    System.out.println("Bot: I remember this one!");
                    bot.getBotsQueue().remove(flippedByBot1);
                    field.flipTile(flippedByBot2.getRow(), flippedByBot2.getColumn());
                } else {
                    flippedByBot2 = bot.botsFlipTile(field, playerFlippedTiles, 2);
                    System.out.println("Did NOT found in bots QUEUE.");
                }
                printField(field);
                guessed = field.handleCoupleTiles();
                if (guessed) {
                    botsScore++;
                } else {
                    bot.addToQueue(bot.getBotsQueue(), flippedByBot1, bot.getDifficulty());
                    bot.addToQueue(bot.getBotsQueue(), flippedByBot2, bot.getDifficulty());
                    printBotsQueue(bot);
                }
            }
            printScore(playerScore, botsScore);
            wait2Sec();

        }
        if(playerScore > botsScore) System.out.println("Congratulations! You have won!");
        else if(botsScore > playerScore) System.out.println("You got outplayed by BOT.");
        else System.out.println("It is a tie.");

        /*Scanner scanner = new Scanner(System.in);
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
            Bot nextBot = new Bot(5);
            playWithBot(newField, bot);
        }*/
    }
    private void wait2Sec(){
        try {
            Thread.sleep(2000); // Pauza na 2 sekúnd
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    private void printBotsQueue(Bot bot){
        bot.clearGuessedInQueue();
        System.out.println("Bot's memory (queue):");

        if (bot.getBotsQueue().isEmpty()) {
            System.out.println("Queue is empty.");
            return;
        }
            for (Tile tile : bot.getBotsQueue()) {
                System.out.println("Tile ID: " + tile.getPairId() +
                        " at (" + (tile.getRow() + 1) + ", " + (tile.getColumn() + 1) + ")");
            }
    }
}

