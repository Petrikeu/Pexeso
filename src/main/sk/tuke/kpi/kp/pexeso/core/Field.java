package sk.tuke.kpi.kp.pexeso.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Field {
    private int rowCount;
    private int columnCount;
    private Tile[][] tiles;

    public Field(int columnCount, int rowCount) {
        this.columnCount = columnCount;
        this.rowCount = rowCount;
        this.tiles = new Tile[rowCount][columnCount];
        generate();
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
                this.tiles[i][j] = new Tile(values.get(index), TileState.NOTFLIPPED);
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
}
