package sk.tuke.kpi.kp.pexeso.core;

public class Tile {
    private int pairId;
    private TileState state;
    public Tile(int pairId, TileState state){
        this.pairId = pairId;
        this.state = state;
        state = TileState.NOTFLIPPED;
    }
    public void setPairId(int pairId) {
        this.pairId = pairId;
    }
    public void setState(TileState state) {
        this.state = state;
    }
    public int getPairId() {
        return pairId;
    }
    public TileState getState() {
        return state;
    }
}
