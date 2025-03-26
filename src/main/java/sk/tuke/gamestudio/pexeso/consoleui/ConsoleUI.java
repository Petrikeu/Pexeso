package sk.tuke.gamestudio.pexeso.consoleui;

import org.springframework.beans.factory.annotation.Autowired;
import sk.tuke.gamestudio.entity.Comment;
import sk.tuke.gamestudio.entity.Rating;
import sk.tuke.gamestudio.entity.Score;
import sk.tuke.gamestudio.pexeso.core.Bot;
import sk.tuke.gamestudio.pexeso.core.Field;
import sk.tuke.gamestudio.pexeso.core.ScoreManager;
import sk.tuke.gamestudio.pexeso.core.TileState;
import sk.tuke.gamestudio.service.*;

import java.util.Date;
import java.util.Scanner;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ConsoleUI {
    private Field field;
    private final Scanner scanner = new Scanner(System.in);

    private static final String RESET = "\033[0m";
    private static final String BLUE = "\u001B[34m";

    @Autowired
    private ScoreService scoreService;

    private final CommentService commentService = new CommentServiceJDBC();
    private final RatingService ratingService = new RatingServiceJDBC();
    private final ScoreManager scoreManager = new ScoreManager();
    private String name;

    public ConsoleUI(Field field){
        this.field = field;
    }

    private void play(){
        printTopScore();
        Bot bot = new Bot();
        boolean pvp = true;
        clearConsole();
        if(getChoice(1) == 2){
            pvp = false;
            clearConsole();
            bot.setQueueSize(bot.handleBotDifficulty(getChoice(2)));
        } else bot = null;
        printField(field);
        printScores(pvp);
        boolean guessed;
        while (!field.isSolved()) {
            int halfField = (field.getColumnCount() * field.getRowCount()) / 2;
            if((!pvp && ((scoreManager.getScore(0) > (halfField)/2))) ||
                    (pvp && ((scoreManager.getScore(1) > (halfField)/2) || (scoreManager.getScore(2) > (halfField)/2)))) {
                System.out.println("CAN'T WIN ANYMORE.");
                break;
            }
            System.out.println("PLAYER 1: ");
            playerTurn(field);
            guessed = field.twoAreGuessed();
            if(guessed) scoreManager.incrementScore(1);
            if(!pvp) bot.handleQueue(field, guessed);
            printScores(pvp);
            if(field.isSolved()) break;
            if(guessed) continue;
            do {
                if(!pvp && ((scoreManager.getScore(0) > (halfField)/2)))  break;
                if(pvp && ((scoreManager.getScore(1) > (halfField)/2) || (scoreManager.getScore(2) > (halfField)/2))) break;
                if(pvp) System.out.println("PLAYER 2: ");
                if(pvp) playerTurn(field);
                else botTurn(field, bot);
                guessed = field.twoAreGuessed();
                if (guessed) {
                    if(pvp) scoreManager.incrementScore(2);
                    else scoreManager.incrementScore(0);
                }
                if(!pvp) bot.handleQueue(field, guessed);
                printScores(pvp);
                if (field.isSolved()) break;
            } while (guessed);
        }
        if(bot == null) {
            if (scoreManager.getScore(1) == scoreManager.getScore(2)) System.out.println("It is a tie!");
            else if (scoreManager.getScore(1) > scoreManager.getScore(2)) System.out.println("Player 1 won!");
            else System.out.println("Player 2 won!");
        } else {
            if(scoreManager.getScore(1) > scoreManager.getScore(0)) {
                System.out.println("Congratulations! You won!");
                scoreService.addScore(new Score(name, "pexeso", scoreManager.getScore(1) * bot.getDifficulty(), new Date()));
            }
            else if(scoreManager.getScore(1) < scoreManager.getScore(0)) System.out.println("You got outplayed by BOT. Your score doesn't count.");
            else System.out.println("It is a tie. Your score doesn't count.");
        }
        scoreManager.reset();
        if(bot != null) printTopScore();
        getChoice(6);
    }

    public void showGameMenu(){
        System.out.println("\nWelcome to the game Pexeso!\nType your name: ");
        name = scanner.nextLine();
        boolean isOn = true;
        while(isOn) {
            clearConsole();
            int input = getChoice(3);
            switch (input) {
                case 1:
                    field = new Field(2, 4);
                    play();
                    continue;
                case 2:
                    System.out.println("Write a comment here:");
                    String comment = scanner.nextLine();
                    commentService.addComment(new Comment(name, "pexeso", comment, new Date()));
                    System.out.println("Your comment will be recorded :).");
                    getChoice(6);
                    continue;
                case 3:
                    var comments = commentService.getComments("pexeso");
                    System.out.println("---------------------------------------------------------------");
                    for (int i = 0; i < comments.size(); i++) {
                        var comment1 = comments.get(i);
                        System.out.println((i+1) + ". " + comment1.player() + "    date: " + comment1.commentedOn() + "\n" + comment1.comment() + "\n");
                    }
                    System.out.println("---------------------------------------------------------------");
                    getChoice(6);
                    continue;
                case 4:
                    printTopScore();
                    getChoice(6);
                    continue;
                case 5:
                    int rating = getChoice(4);
                    ratingService.setRating(new Rating(name, "pexeso", rating, new Date()));
                    System.out.println("Thanks for your feedback!");
                    getChoice(6);
                    continue;
                case 6:
                    System.out.println("The average Rating is " + ratingService.getAverageRating("pexeso") + ".");
                    getChoice(6);
                    continue;
                case 7:
                    isOn = false;
            }
        }
        System.out.println("Thanks for playing! Have a nice day :)");
    }

    private int getChoice(int divide){
        String input;
        Pattern pattern = Pattern.compile("^r$");
        if(divide == 1) {
            System.out.println("'1' - Player vs player\n'2' - Player vs bot\nType (1/2): ");
            pattern = Pattern.compile("^[1-2]$");
        }else if(divide == 2) {
            System.out.println("Which difficulty do you want?\nType '1' for EASY (bot remembers last 2 cards)\n"+
                    "Type '2' for MEDIUM (bot remembers last 4 cards)\nType '3' for HARD (bot remembers last 6 cards)\nType '4' for IMPOSSIBLE (bot remembers everything)\nType (1-4) from options: ");
            pattern = Pattern.compile("^[1-4]$");
        }else if(divide == 3) {
            System.out.println("MENU:\n'1' - play a NEW GAME\n'2' - write a COMMENT\n'3' - see all COMMENTS\n'4' - show LEADERBOARD\n'5' - give a RATING\n'6' - see average RATING\n'7' - LEAVE GAME\nType (1-7):");
            pattern = Pattern.compile("^[1-7]$");
        }else if(divide == 4) {
            System.out.println("Give this game a rating from 1 to 5 :):");
            pattern = Pattern.compile("^[1-5]$");
        }else if(divide == 6) {
            System.out.println("Type 'r' - RETURN to MENU:\n");
            pattern = Pattern.compile("^r$");
        }
        do {
            input = scanner.nextLine().trim().toLowerCase();
            if(!pattern.matcher(input).matches()) System.out.println("Invalid input! TRY AGAIN.");
        }while(!pattern.matcher(input).matches());
        if(divide == 6) { //char v regex
            if(input.equals("y")) return 1;
            else return 0;
        }else return Integer.parseInt(input);
    }

    private void clearConsole(){
        for(int i=0; i<30; i++){ System.out.println();}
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

    private void printScores(boolean pvp){
        System.out.println("Actual score:");
        System.out.println("PLAYER 1:   " + scoreManager.getScore(ScoreManager.PLAYER1));
        if(pvp) System.out.println("PLAYER 2:   " + scoreManager.getScore(ScoreManager.PLAYER2));
        else System.out.println("BOT:        " + scoreManager.getScore(ScoreManager.BOT));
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
    private void printTopScore(){
        var service = scoreService.getTopScores("pexeso");
        System.out.println("\n\nscore = [your score] * [bot's difficulty (1-4)]\nTop 5 players (vs bot) :\n---------------------------------------------------------------");
        for (int i = 0; i < service.size(); i++) {
            var score = service.get(i);
            System.out.printf("%d. %s %d\n", i + 1, score.player(), score.value());
        }
        System.out.println("---------------------------------------------------------------");
    }
}