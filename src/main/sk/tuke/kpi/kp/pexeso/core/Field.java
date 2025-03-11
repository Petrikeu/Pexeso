package sk.tuke.kpi.kp.pexeso.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Field {
    private final int rowCount;
    private final int columnCount;
    private final Tile[][] tiles;
    private int botScore = 0;
    private int playerScore = 0;


    public Field(int rowCount, int columnCount) {
        this.columnCount = columnCount;
        this.rowCount = rowCount;
        this.tiles = new Tile[rowCount][columnCount];
        generate();
    }
    public int getPlayerScore(){return playerScore;}
    public int getBotScore(){return botScore;}
    public int getRowCount() { return rowCount;}
    public int getColumnCount() { return columnCount;}
    public Tile getTile(int row, int column){ return tiles[row][column];}
    private void generate(){
        int pairs = rowCount * columnCount / 2;

        List<Integer> values = new ArrayList<>();
        for (int i = 1; i < pairs + 1; i++) {
            values.add(i);
            values.add(i);
        }
        Collections.shuffle(values);

        int index = 0;
        for (int i = 0; i<rowCount; i++){
            for (int j = 0; j<columnCount; j++){
                this.tiles[i][j] = new Tile(values.get(index), TileState.NOTFLIPPED, i, j);
                index++;
            }
        }
    }
    public boolean isSolved(){
        for(int i=0; i<rowCount; i++){
            for(int j=0; j<columnCount; j++){
                if(tiles[i][j].getState() != TileState.GUESSED) return false;
            }
        }
        return true;
    }
    public void flipTile(int row, int column){
        if(tiles[row][column].getState()==TileState.FLIPPED){
            tiles[row][column].setState(TileState.NOTFLIPPED);
        }else if(tiles[row][column].getState()==TileState.NOTFLIPPED){
            tiles[row][column].setState(TileState.FLIPPED);
        }
    }
    public boolean handleCoupleTiles(){
        Tile firstFlippedTile = null;
        Tile secondFlippedTile = null;
        int flippedTiles = 0;
        boolean guessed = false;
        for(int i=0; i<rowCount; i++){
            for(int j=0; j<columnCount; j++){
                if(tiles[i][j].getState()==TileState.FLIPPED){
                    flippedTiles++;
                    if(flippedTiles==1){
                        firstFlippedTile = tiles[i][j];
                    }else secondFlippedTile = tiles[i][j];
                }
            }
        }
        if(flippedTiles==2){
            if(firstFlippedTile.getPairId() == secondFlippedTile.getPairId()){
                firstFlippedTile.setState(TileState.GUESSED);
                secondFlippedTile.setState(TileState.GUESSED);
                guessed = true;
            }else{
                firstFlippedTile.setState(TileState.NOTFLIPPED);
                secondFlippedTile.setState(TileState.NOTFLIPPED);
            }
        }
        return guessed;
    }
    public int notFlippedCount(){
        int count = 0;
        for(int i=0; i<rowCount; i++) {
            for (int j = 0; j < columnCount; j++) {
                if(tiles[i][j].getState() == TileState.NOTFLIPPED) count++;
            }
        }
        return count;
    }
    public void handleScoreAndQueue(boolean guessed, Bot bot, Tile firstFlipped, Tile secondFlipped, int id){
        if(guessed){
            if(id==1)playerScore++;
            else if(id==0) botScore++;
        }
        else{
            bot.addToQueue(bot.getBotsQueue(), firstFlipped, bot.getDifficulty());
            bot.addToQueue(bot.getBotsQueue(), secondFlipped, bot.getDifficulty());
        }
    }
}
