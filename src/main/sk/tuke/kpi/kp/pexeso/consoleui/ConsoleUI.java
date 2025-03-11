package sk.tuke.kpi.kp.pexeso.consoleui;

import sk.tuke.kpi.kp.pexeso.core.Bot;
import sk.tuke.kpi.kp.pexeso.core.Field;
import sk.tuke.kpi.kp.pexeso.core.Tile;
import sk.tuke.kpi.kp.pexeso.core.TileState;

import java.util.*;
import java.util.regex.*;
import java.util.regex.Pattern;

public class ConsoleUI {
    public ConsoleUI(){
    }
    //skusit urobit to, ze ak uhadnem, tak rovno sa otocia oranzove
    //vsetky inputy aby boli cez regularne vyrazy

    public void play(Field field){
        System.out.println("Do you want to play against bot? 1/0: ");
        if(answerInput(1) == 1){
            System.out.println("Which difficulty do you want? Type '1' for EASY, type '2' for MEDIUM, type '3' for HARD.");
            int difficulty = handleBotDifficulty(answerInput(2));
            Bot bot = new Bot(difficulty);
            playWithBot(field, bot);
            return;
        }
        printField(field);
        while(!field.isSolved()){
            handleGameInput(field);
            printField(field);
            field.handleCoupleTiles();
        }
        printField(field);
        System.out.println("You have won!");
    }
    private int handleBotDifficulty(int difficulty){
        int botsDifficulty = difficulty;
        if(difficulty == 1) botsDifficulty++;
        else if(difficulty == 2) botsDifficulty = botsDifficulty + 4;
        else if(difficulty == 3) botsDifficulty = botsDifficulty + 7;
        return botsDifficulty;
    }
    private int answerInput(int divide){
        Scanner scanner = new Scanner(System.in);
        boolean isCorrect = false;
        int input = 0;
        while(!isCorrect){
            if (!scanner.hasNextInt()) {
                System.out.println("Invalid input!");
                scanner.next();
                continue;
            }
            input = scanner.nextInt();
            if(divide == 1 && (input==1 || input==0)) isCorrect = true;
            else if(divide == 2 && (input == 1 || input == 2 || input == 3)) isCorrect = true;
        }
        return input;
    }
    //zmenit stlpce na A,B,C...
    //pri zadani x skonci hru
    private Tile handleGameInput(Field field){
        Scanner scanner = new Scanner(System.in);
        boolean isCorrect = false;
        int inputRow = 0;
        int inputColumn = 0;
        int rows = field.getRowCount();
        int columns = field.getColumnCount();
        String regex = "\\d+ \\d+";
        Pattern pattern = Pattern.compile(regex);
        while(!isCorrect){
            System.out.println("Please enter the row and column (for example: '1 2'):");
            String input = scanner.nextLine();
            Matcher matcher = pattern.matcher(input);
            if (!matcher.matches()) {
                System.out.println("Invalid input!");
                System.out.println("Try again.");
                continue;
            }
            String[] parts = input.split(" ");
            inputRow = Integer.parseInt(parts[0]) - 1;
            inputColumn = Integer.parseInt(parts[1]) - 1;

            if (inputRow >= 0 && inputColumn >= 0 && inputRow < rows && inputColumn < columns) {
                if (field.getTile(inputRow, inputColumn).getState() == TileState.GUESSED) {
                    System.out.println("This tile has been already GUESSED.");
                    System.out.println("Try again:");
                    continue;
                }
                isCorrect = true;
            } else {
                System.out.println("Row should be between 1 and " + rows + ", and column between 1 and " + columns + ".");
                System.out.println("Try again:");
            }
        }
        field.flipTile(inputRow, inputColumn);
        return field.getTile(inputRow, inputColumn);
    }
    private void printScore(int pScore, int bScore){
        System.out.print("      YOUR score: "+ pScore +"    BOT'S Score: "+bScore);
        System.out.println();
    }
    private void printField(Field field){
        System.out.print("\033[0;36m"+"  |"+"\033[0m");
        for(int i=1; i<field.getColumnCount()+1; i++){
            System.out.print(" "+i+"\033[0;36m"+" |"+"\033[0m");
        }
        System.out.println();
        for (int i = 0; i < field.getRowCount(); i++) {
            for (int j = 0; j < field.getColumnCount(); j++) {
                if(j==0) System.out.print((i+1)+"\033[0;36m"+" |"+"\033[0m");
                if(field.getTile(i, j).getPairId()>9 && field.getTile(i, j).getState()!=TileState.NOTFLIPPED){
                    if(field.getTile(i, j).getState()==TileState.GUESSED) {
                        System.out.print("\u001B[38;5;214m" + " " + field.getTile(i, j).getPairId() + " " + "\033[0m");
                        continue;
                    }
                    System.out.print("\033[0;31m"+" "+field.getTile(i, j).getPairId() + " "+"\033[0m"); //only one space
                    continue;
                }
                if(field.getTile(i, j).getState()==TileState.GUESSED){
                    System.out.print("\u001B[38;5;214m"+" "+field.getTile(i, j).getPairId() + "  "+"\033[0m"); //only one space
                }else if(field.getTile(i, j).getState() == TileState.FLIPPED){
                    System.out.print("\033[0;31m"+" "+field.getTile(i, j).getPairId() + "  "+"\033[0m");
                }else{
                    System.out.print("\033[0;34m"+" x  "+"\033[0m");
                }
            }
            System.out.println();
        }
    }
    private void playWithBot(Field field, Bot bot){
        boolean guessed;

        printField(field);
        printScore(field.getPlayerScore(), field.getBotScore());
        while(!field.isSolved()) {
            Tile flippedByPlayer1 = handleGameInput(field);
            printField(field);
            Tile flippedByPlayer2 = handleGameInput(field);
            printField(field);
            if(flippedByPlayer1 == flippedByPlayer2) {
                System.out.println("You broke the rule, can not flip one tile two times! YOU LOST.");
                return;
            }
            guessed = field.handleCoupleTiles();
            field.handleScoreAndQueue(guessed, bot, flippedByPlayer1, flippedByPlayer2, 1);
            printScore(field.getPlayerScore(), field.getBotScore());
            if(field.notFlippedCount()==0) break;
            if(guessed) continue; //play again

            guessed = true;
            while(guessed) {
                List<Tile> botsTiles = bot.botsTilesToFlip(field);
                Tile flippedByBot1 = botsTiles.getFirst();
                Tile flippedByBot2 = botsTiles.get(1);

                System.out.println("BOT: Flipping: " + (flippedByBot1.getRow() + 1) + " " + (flippedByBot1.getColumn() + 1));
                wait2Sec();
                field.flipTile(flippedByBot1.getRow(), flippedByBot1.getColumn());
                printField(field);
                System.out.println("BOT: Flipping: " + (flippedByBot2.getRow() + 1) + " " + (flippedByBot2.getColumn() + 1));
                wait2Sec();
                field.flipTile(flippedByBot2.getRow(), flippedByBot2.getColumn());
                printField(field);
                guessed = field.handleCoupleTiles();
                field.handleScoreAndQueue(guessed, bot, flippedByBot1, flippedByBot2, 0);
                //printBotsQueue(bot);
                printScore(field.getPlayerScore(), field.getBotScore());
                wait2Sec();
                if(field.isSolved()) break;
            }
        }
        printField(field);
        printScore(field.getPlayerScore(), field.getBotScore());
        if(field.getPlayerScore() > field.getBotScore()) System.out.println("Congratulations! You have won!");
        else if(field.getBotScore() > field.getPlayerScore()) System.out.println("You got outplayed by BOT.");
        else System.out.println("It is a tie.");
        playAgain(field, bot);
    }
    private void playAgain(Field field, Bot bot){
        System.out.println("Do you want to play again? Type '1' for yes and '0' for no.");
        int input = answerInput(1);
        if(input==1){
            Field newField = new Field(field.getRowCount(), field.getColumnCount());
            System.out.println("Which difficulty do you want? Type '1' for EASY, type '2' for MEDIUM, type '3' for HARD.");
            int difficulty = handleBotDifficulty(answerInput(2));
            Bot nextBot = new Bot(difficulty);
            playWithBot(newField, nextBot);
        }
    }
    private void wait2Sec(){
        try {
            Thread.sleep(2000); // Pauza na 2 s
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    /*private void printBotsQueue(Bot bot){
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
    }*/
}

