package sk.tuke.gamestudio.server.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.WebApplicationContext;
import sk.tuke.gamestudio.entity.Comment;
import sk.tuke.gamestudio.entity.Rating;
import sk.tuke.gamestudio.entity.Score;
import sk.tuke.gamestudio.pexeso.core.*;
import sk.tuke.gamestudio.service.*;

import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

//napisem do googlu /pexeso, ide dopyt na server,
// controller tento zacne vykonavat metodu pexeso, ktora povie ze zober sablonu pexeso,
// spusti sa sablonovaci stroj,
// ktory zacne tlacit zhora nadol co je v sablone

@Controller
@RequestMapping("/pexeso") //odchytava tuto adresu
@Scope(WebApplicationContext.SCOPE_SESSION)
public class PexesoController {
    @Autowired
    private ScoreService scoreService;
    @Autowired
    private UserController userController;
    @Autowired
    private CommentService commentService;
    @Autowired
    private RatingService ratingService;
    private Bot bot = new Bot();
    private Field field = new Field(6, 6);
    private ScoreManager scoreManager = new ScoreManager();

    private boolean botsTurn = false;
    private boolean botsMoveFinished = false;
    private String botsDifficulty;
    private boolean userInputEnabled = true;

    @RequestMapping
    public String pexeso(@RequestParam(required = false) Integer row, @RequestParam(required = false) Integer column, Model model) throws InterruptedException {
        if (!userInputEnabled) {
            model.addAttribute("currentScore", scoreManager.getScore(1));
            model.addAttribute("currentScoreBot", scoreManager.getScore(0));
            return "pexeso";
        }
        if(botsMoveFinished){
            field.allToNotFlipped();
            botsMoveFinished = false;
        }
        if (row != null && column != null && !botsTurn) {
            int flippedCount = 0;
            if (field.getTile(row, column).getState() == TileState.NOTFLIPPED) {
                field.flipTile(row, column);
                //
                //field.addToFlippedTiles(field.getTile(row, column), 0);

            }

            for (int i = 0; i < field.getRowCount(); i++) {
                for (int j = 0; j < field.getColumnCount(); j++) {
                    if(field.getTile(i,j).getState() !=TileState.FLIPPED && field.getTile(i,j).getPairId() == field.getTile(row, column).getPairId()){
                        //
                        //field.flipTile(i, j);
                        //field.addToFlippedTiles(field.getTile(row, column), 1);
                    }
                    if (field.getTile(i, j).getState() == TileState.FLIPPED) {
                        flippedCount++;
                    }
                }
            }
            if (flippedCount == 1) {
                field.addToFlippedTiles(field.getTile(row, column), 0);
            }
            if (flippedCount == 2) {
                field.addToFlippedTiles(field.getTile(row, column), 1);
                field.handleCoupleTiles();
                bot.handleQueue(field, field.twoAreGuessed());
                if (field.twoAreGuessed()) {
                    scoreManager.incrementScore(1);
                }
            }
            if (flippedCount > 2) {
                field.allToNotFlipped();
                botsTurn = true;
            }
        }
        if(botsTurn) {
            userInputEnabled = false;
            bot.botsTilesToFlip(field);
            field.flipTile(field.getFlippedTile(0).getRow(), field.getFlippedTile(0).getColumn());
            field.flipTile(field.getFlippedTile(1).getRow(), field.getFlippedTile(1).getColumn());
            field.handleCoupleTiles();
            bot.handleQueue(field, field.twoAreGuessed());
            if (field.twoAreGuessed()) {
                scoreManager.incrementScore(0);
            }
            Thread.sleep(1500);
            if(!field.twoAreGuessed()) botsTurn = false;
            botsMoveFinished = true;
            userInputEnabled = true;
        }
        if(field.isSolved()){
            botsTurn = false;
            botsMoveFinished = true;
            if(userController.isLogged()) {
                if (scoreManager.getScore(1) > scoreManager.getScore(0)) {
                    scoreService.addScore(new Score(userController.getLoggedUser().getPlayer(), "pexeso", bot.getDifficulty() * scoreManager.getScore(1), new Date()));
                }
                String resultMessage = "";
                if (scoreManager.getScore(1) > scoreManager.getScore(0)) {
                    resultMessage = "You won!";
                }else if(scoreManager.getScore(0) > scoreManager.getScore(1)){
                    resultMessage = "You lost!";
                }else{
                    resultMessage = "It is a tie!";
                }
                model.addAttribute("resultMessage", resultMessage);
            }
        }
        model.addAttribute("currentScore", scoreManager.getScore(1));
        model.addAttribute("currentScoreBot", scoreManager.getScore(0));
        return "pexeso";
    }

    @PostMapping("/rating")
    public String addRating(@ModelAttribute("rate") Rating rating) {
        rating.setRatedOn(new Date());
        rating.setPlayer(userController.getLoggedUser().getPlayer());
        rating.setGame("pexeso");
        ratingService.setRating(rating);
        return "redirect:/pexeso";
    }

    @PostMapping("/comments")
    public String addComment(@ModelAttribute("newComment") Comment comment) {
        comment.setCommentedOn(new Date());
        comment.setPlayer(userController.getLoggedUser().getPlayer());
        comment.setGame("pexeso");
        commentService.addComment(comment);
        return "redirect:/pexeso";
    }

    @RequestMapping(value = "/new/chooseDiff", method = RequestMethod.GET)
    public String chooseDiff(Model model){
        return "chooseDiff";
    }

    @RequestMapping(value = "/new/chooseDiff", method = RequestMethod.POST)
    public String selectDifficulty(@RequestParam("difficulty") String difficulty, Model model) {
        resetGame();
        botsDifficulty = difficulty;
        switch (difficulty.toLowerCase()) {
            case "easy":
                bot.setQueueSize(2);
                bot.setDifficulty(1);
                break;
            case "medium":
                bot.setQueueSize(4);
                bot.setDifficulty(2);
                break;
            case "hard":
                bot.setQueueSize(6);
                bot.setDifficulty(3);
                break;
            case "impossible":
                bot.setQueueSize(100);
                bot.setDifficulty(4);
                break;
            default:
        }
        return "pexeso";
    }

   public String getHtmlField(){
        StringBuilder sb = new StringBuilder();
        sb.append("<table>\n");
        for(int row = 0; row<field.getRowCount(); row++){
            sb.append("<tr>\n");
            for(int column = 0; column<field.getColumnCount(); column++){
                var tile = field.getTile(row, column);
                sb.append("<td class='tile");
                if(tile.getState() == TileState.FLIPPED) {
                    sb.append(" flipped");
                }
                sb.append("'>\n");
                sb.append("<a href='/pexeso?row=" + row + "&column=" + column + "'>\n");
                sb.append("<img src='/images/pexeso/" + getImageName(tile) + ".png'>");
                sb.append("</a>\n");
                sb.append("</td>\n");
            }
            sb.append("</tr>\n");
        }
        sb.append("</table>\n");
        return sb.toString();
    }

    private String getImageName(Tile tile){
        if(tile.getState() == TileState.NOTFLIPPED){
            return "empty";
        } else{
            return String.valueOf(tile.getPairId());
        }
    }

    public void resetGame(){
        field = new Field(6,6);
        bot = new Bot();
        scoreManager = new ScoreManager();
        botsTurn = false;
        botsMoveFinished = false;
    }

    @ModelAttribute
    public void addCommonAttributes(Model model) {
        try {
            model.addAttribute("userRating",
                    ratingService.getRating("pexeso", userController.getLoggedUser().getPlayer()));
        } catch (RatingException e) {
            model.addAttribute("userRating", 0);
        }
        model.addAttribute("avgRating", ratingService.getAverageRating("pexeso"));
        model.addAttribute("rate", new Rating());
        model.addAttribute("comments", commentService.getComments("pexeso"));
        model.addAttribute("newComment", new Comment());
        model.addAttribute("scores", scoreService.getTopScores("pexeso"));
        model.addAttribute("gameMode", "Player vs Bot");
        model.addAttribute("botDiff", botsDifficulty);
    }
}
