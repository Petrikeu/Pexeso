package sk.tuke.kpi.kp.gamestudio.pexeso.consoleui;

import sk.tuke.kpi.kp.gamestudio.pexeso.core.Bot;
import sk.tuke.kpi.kp.gamestudio.pexeso.core.Field;
import sk.tuke.kpi.kp.gamestudio.pexeso.core.TileState;

import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ConsoleUI {

    public ConsoleUI(){
    }

    public void play(Field field){
        if(getChoice(1) == 1){
            Bot bot = new Bot();
            int difficulty = bot.handleBotDifficulty(getChoice(2));
            bot.setDifficulty(difficulty);
            playWithBot(field, bot);
            return;
        }
        printField(field);
        int turn = 0;
        while(!field.isSolved()){
            handleGameInput(field, 0);
            printField(field);
            handleGameInput(field, 0);
            turn++;
            printField(field);
            field.handleCoupleTiles();
            field.allToNotFlipped();
        }
        printField(field);
        System.out.println("You did it with "+turn+" turns!");
    }

    private int getChoice(int divide){
        Scanner scanner = new Scanner(System.in);
        String input;
        Pattern pattern;
        if(divide == 1) {
            System.out.println("Do you want to play against bot? y/n: ");
            pattern = Pattern.compile("^[yn]$");
        }else {
            System.out.println("Which difficulty do you want?\nType '1' for EASY\nType '2' for MEDIUM\nType '3' for HARD\nType '4' for IMPOSSIBLE:");
            pattern = Pattern.compile("^[1-4]$");
        }
        do {
            input = scanner.nextLine().trim().toLowerCase();
            if(!pattern.matcher(input).matches()) System.out.println("Invalid input! TRY AGAIN.");
        }while(!pattern.matcher(input).matches());
        if(divide == 1) {
            if(input.equals("y")) return 1;
            else return 0;
        }else return Integer.parseInt(input);
    }

    //pri zadani x skonci hru
    private void handleGameInput(Field field, int position){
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
                System.out.println("Invalid input! TRY AGAIN");
                continue;
            }
            String[] parts = input.split(" ");
            inputRow = Integer.parseInt(parts[0]) - 1;
            inputColumn = Integer.parseInt(parts[1]) - 1;

            if (inputRow >= 0 && inputColumn >= 0 && inputRow < rows && inputColumn < columns) {
                if (field.getTile(inputRow, inputColumn).getState() == TileState.GUESSED) {
                    System.out.println("This tile has been already GUESSED. TRY AGAIN.");
                    continue;
                }
                isCorrect = true;
            } else {
                System.out.println("Row should be between 1 and " + rows + ", and column between 1 and " + columns + ". TRY AGAIN.");
            }
        }
        field.addToFlippedTiles(field.getTile(inputRow, inputColumn), position);
        field.flipTile(inputRow, inputColumn);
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
        System.out.println("Bots difficulty: "+bot.getDifficulty());
        printField(field);
        printScore(field.getPlayerScore(), field.getBotScore());
        while(!field.isSolved()) {
            handleGameInput(field, 0);
            printField(field);
            handleGameInput(field, 1);
            while(field.getFlippedTile(0) == field.getFlippedTile(1)) {
                //flip back
                field.flipTile(field.getFlippedTile(1).getRow(), field.getFlippedTile(1).getColumn());
                System.out.println("You broke the rule, can not flip one tile two times!");
                handleGameInput(field, 1);
            }
            field.handleCoupleTiles();
            printField(field);
            guessed = field.twoAreGuessed();
            field.allToNotFlipped();
            field.handleScoreAndQueue(guessed, bot, 1);
            printScore(field.getPlayerScore(), field.getBotScore());
            if(field.notFlippedCount() == 0) break; //solved
            if(guessed) continue; //player turn again

            do {
                bot.botsTilesToFlip(field);
                System.out.println("BOT: Flipping - " + (field.getFlippedTile(0).getRow() + 1) + " " + (field.getFlippedTile(0).getColumn() + 1));
                wait2Sec();
                field.flipTile(field.getFlippedTile(0).getRow(), field.getFlippedTile(0).getColumn());
                printField(field);
                System.out.println("BOT: Flipping - " + (field.getFlippedTile(1).getRow() + 1) + " " + (field.getFlippedTile(1).getColumn() + 1));
                wait2Sec();
                field.flipTile(field.getFlippedTile(1).getRow(), field.getFlippedTile(1).getColumn());
                field.handleCoupleTiles();
                printField(field);
                guessed = field.twoAreGuessed();
                field.allToNotFlipped();
                field.handleScoreAndQueue(guessed, bot, 0);
                //printBotsQueue(bot);
                printScore(field.getPlayerScore(), field.getBotScore());
                wait2Sec();
                if(field.isSolved()) break;
            }while (guessed);
        }
        if(field.getPlayerScore() > field.getBotScore()) System.out.println("Congratulations! You have won!");
        else if(field.getBotScore() > field.getPlayerScore()) System.out.println("You got outplayed by BOT.");
        else System.out.println("It is a tie.");
        playAgain(field);
    }

    private void playAgain(Field field) {
        int input = getChoice(1);
        if(input==1){
            Field newField = new Field(field.getRowCount(), field.getColumnCount());
            play(newField);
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
