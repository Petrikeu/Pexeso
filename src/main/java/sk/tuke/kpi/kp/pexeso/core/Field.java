package sk.tuke.kpi.kp.pexeso.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Field {
    private Tile[][] tiles;
    private int rowCount;
    private int columnCount;

    public Field(int rowCount, int columnCount){
    this.rowCount = rowCount;
    this.columnCount = columnCount;
    this.tiles = new Tile[rowCount][columnCount];
    }
    public void generate(){
        int pairs = rowCount*columnCount/2;

        List<Integer> values = new ArrayList<>();
        for(int i=1; i<pairs+1; i++){
                values.add(i);
                values.add(i);
            }
        Collections.shuffle(values);

        int index = 0;
        for(int i=0; i<rowCount; i++){
            for(int j=0; j<columnCount; j++){
                tiles[i][j] = new Tile(values.get(index), TileState.NOTFLIPPED);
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
    public int getRowCount() {
        return rowCount;
    }
    public int getColumnCount() {
        return columnCount;
    }
    public Tile[][] getTiles() {
        return tiles;
    }
    public void flippedToNotFlipped(){
        for (int i = 0; i < rowCount; i++) {
            for (int j = 0; j < columnCount; j++) {
                if(tiles[i][j].getState()==TileState.FLIPPED){
                    tiles[i][j].setState(TileState.NOTFLIPPED);
                }
            }
        }
    }
}
