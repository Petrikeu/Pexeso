package sk.tuke.kpi.kp.gamestudio.pexeso.consoleui;

import sk.tuke.kpi.kp.gamestudio.entity.Score;
import sk.tuke.kpi.kp.gamestudio.pexeso.core.Bot;
import sk.tuke.kpi.kp.gamestudio.pexeso.core.Field;
import sk.tuke.kpi.kp.gamestudio.pexeso.core.ScoreManager;
import sk.tuke.kpi.kp.gamestudio.pexeso.core.TileState;
import sk.tuke.kpi.kp.gamestudio.service.ScoreService;
import sk.tuke.kpi.kp.gamestudio.service.ScoreServiceJDBC;

import java.util.Date;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ConsoleUI {
    private final ScoreManager scoreManager = new ScoreManager();
    private final Scanner scanner = new Scanner(System.in);
    private static final String RESET = "\033[0m";
    private static final String BLUE = "\u001B[34m";
    private final ScoreService scoreService = new ScoreServiceJDBC();

    public ConsoleUI(){
    }

    public void play(Field field){
        if(getChoice(1) == 1){
            Bot bot = new Bot();
            bot.setDifficulty(bot.handleBotDifficulty(getChoice(2)));
            printTopScore("pexeso w/bot: " + bot.getDifficulty());
            playWithBot(field, bot);
        } else {
            printField(field);
            boolean guessed;
            while (!field.isSolved()) {
                System.out.println("PLAYER 1: ");
                playerTurn(field);
                guessed = field.twoAreGuessed();
                if(guessed) scoreManager.incrementScore(1);
                printScore(scoreManager.getScore(1), scoreManager.getScore(2), true);
                if(field.isSolved()) break;
                if(guessed) continue;
                do {
                    System.out.println("PLAYER 2: ");
                    playerTurn(field);
                    guessed = field.twoAreGuessed();
                    if(guessed) scoreManager.incrementScore(2);
                    printScore(scoreManager.getScore(1), scoreManager.getScore(2), true);
                    if(field.isSolved()) break;
                }while(guessed);
            }
            if(scoreManager.getScore(1) == scoreManager.getScore(2)) System.out.println("It is a tie!");
            else if (scoreManager.getScore(1) > scoreManager.getScore(2)) System.out.println("Player 1 won!");
            else System.out.println("Player 2 won!");
        }
        scoreManager.reset();
        playAgain(field);
    }

    private int getChoice(int divide){
        String input;
        Pattern pattern = Pattern.compile("^[yn]$");
        if(divide == 1) System.out.println("Do you want to play against bot? (If not, then you will play PVP) y/n: ");
        else if(divide == 2){
            System.out.println("Which difficulty do you want?\nType '1' for EASY\nType '2' for MEDIUM\nType '3' for HARD\nType '4' for IMPOSSIBLE:");
            pattern = Pattern.compile("^[1-4]$");
        }else if(divide == 3) System.out.println("Do you want to play again? y/n: ");

        do {
            input = scanner.nextLine().trim().toLowerCase();
            if(!pattern.matcher(input).matches()) System.out.println("Invalid input! TRY AGAIN.");
        }while(!pattern.matcher(input).matches());
        if(divide == 1 || divide == 3) {
            if(input.equals("y")) return 1;
            else return 0;
        }else return Integer.parseInt(input);
    }

    private void handleGameInput(Field field, int position){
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

    private void printScore(int pScore, int bScore, boolean pvp){
        if(pvp) System.out.print("   1st Player SCORE: "+ pScore +"    2nd Player SCORE: "+bScore);
        else System.out.print("      YOUR SCORE: "+ pScore +"    BOT'S SCORE: "+bScore);
        System.out.println();
    }

    private void printField(Field field){

        System.out.print("   ");
        for(int i=1; i<field.getColumnCount()+1; i++){
            System.out.print(" " + RESET + i + BLUE + "  ");
        }
        System.out.println();
        System.out.print("  ┌");
        for(int i=0; i<field.getColumnCount()-1; i++){
            System.out.print(BLUE + "───┬");
        }
        System.out.print("───┐" + RESET);
        System.out.println();
        for (int i = 0; i < field.getRowCount(); i++) {
            for (int j = 0; j < field.getColumnCount(); j++) {
                if(j==0) System.out.print(RESET + (i+1) + BLUE + " │" + RESET);
                if(field.getTile(i, j).getPairId()>9 && field.getTile(i, j).getState()!=TileState.NOTFLIPPED){
                    if(field.getTile(i, j).getState()==TileState.GUESSED) {
                        System.out.print("\u001B[38;5;214m" + " " + field.getTile(i, j).getPairId() + BLUE + "│" + RESET);
                        continue;
                    }
                    System.out.print("\033[0;31m" + " " + field.getTile(i, j).getPairId() + BLUE + "│" + RESET); //only one space
                    continue;
                }
                if(field.getTile(i, j).getState()==TileState.GUESSED){
                    System.out.print("\u001B[38;5;214m" + " " + field.getTile(i, j).getPairId() + BLUE + " │" + RESET); //only one space
                }else if(field.getTile(i, j).getState() == TileState.FLIPPED){
                    System.out.print("\033[0;31m" + " " + field.getTile(i, j).getPairId() + BLUE + " │" + RESET);
                }else{
                    System.out.print("\033[0;34m" + "\033[0m" + " ▓ " + BLUE + "│" + RESET);
                }
            }
            if(i+1 == field.getRowCount()) continue;
            System.out.println();
            System.out.print(BLUE + "  ├");
            for(int m=0; m<field.getColumnCount()-1; m++){
                System.out.print("───┼");
            }
            System.out.print("───┤");
            System.out.println();
        }
        System.out.println();
        System.out.print(BLUE + "  └");
        for(int i=0; i<field.getColumnCount()-1; i++){
            System.out.print("───┴");
        }
        System.out.print("───┘" + RESET);
        System.out.println();
    }

    private void playWithBot(Field field, Bot bot){
        boolean guessed;
        printField(field);
        printScore(scoreManager.getScore(1), scoreManager.getScore(0), false);
        while(!field.isSolved()) {
            if(scoreManager.getScore(0) > (((field.getRowCount() * field.getColumnCount()))/2)/2) {
                System.out.println("YOU CAN'T WIN ANYMORE.");
                break;
            }
            playerTurn(field);
            guessed = field.twoAreGuessed();
            if(guessed) scoreManager.incrementScore(1);
            bot.handleQueue(field, guessed);
            printScore(scoreManager.getScore(1), scoreManager.getScore(0), false);
            if(field.isSolved()) break;
            if(guessed) continue; //player turn again

            do {
                if(scoreManager.getScore(0) > (((field.getRowCount() * field.getColumnCount()))/2)/2) break;
                botTurn(field, bot);
                guessed = field.twoAreGuessed();
                if(guessed) scoreManager.incrementScore(0);
                bot.handleQueue(field, guessed);
                printScore(scoreManager.getScore(1), scoreManager.getScore(0), false);
                if(field.isSolved()) break;
                wait2Sec();
            }while (guessed);
        }
        if(scoreManager.getScore(1) > scoreManager.getScore(0)) {
            System.out.println("Congratulations! You won!");
            scoreService.addScore(new Score(System.getProperty("user.name"), "pexeso w/bot: " + bot.getDifficulty(), scoreManager.getScore(1), new Date()));
        }
        else if(scoreManager.getScore(1) < scoreManager.getScore(0)) System.out.println("You got outplayed by BOT. Your score doesn't count.");
        else System.out.println("It is a tie. Your score doesn't count.");
    }

    private void playAgain(Field field) {
        int input = getChoice(3);
        if(input == 0) {
            System.out.println("See you later!");
            return;
        }
        Field newField = new Field(field.getRowCount(), field.getColumnCount());
        play(newField);
    }

    private void botTurn(Field field, Bot bot){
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
        field.allToNotFlipped();
    }

    private void playerTurn(Field field){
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
        field.allToNotFlipped();
    }

    private void wait2Sec(){
        try {
            TimeUnit.SECONDS.sleep(2);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
    private void printTopScore(String game){
        var scores = scoreService.getTopScores(game);

        System.out.println("---------------------------------------------------------------");
        for (int i = 0; i < scores.size(); i++) {
            var score = scores.get(i);
            System.out.printf("%d. %s %d\n", i + 1, score.player(), score.value());
        }
        System.out.println("---------------------------------------------------------------");
    }
}
