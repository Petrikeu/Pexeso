package sk.tuke.kpi.kp.pexeso.core;

import org.junit.Test;

public class Tile {
    private final int pairId;
    private TileState state;
    private int row;
    private int column;

    public Tile(int pairId, TileState state, int row, int column) {
        this.pairId = pairId;
        this.state = state;
        this.row = row;
        this.column = column;
    }
    public int getPairId(){
        return pairId;
    }
    public TileState getState(){
        return state;
    }
    public void setState(TileState state){
        this.state = state;
    }
    public int getRow(){
        return row;
    }
    public int getColumn(){
        return column;
    }
}
