package sk.tuke.kpi.kp.gamestudio.pexeso.core;

public class Tile {
    private int pairId;
    private TileState state;
    private final int row;
    private final int column;

    public Tile(int pairId, TileState state, int row, int column) {
        this.pairId = pairId;
        this.state = state;
        this.row = row;
        this.column = column;
    }

    public int getPairId() {
        return this.pairId;}

    public TileState getState() {
        return this.state;}

    public void setTileId(int id) {
        this.pairId = id;}

    public void setState(TileState state) {
        this.state = state;}

    public int getRow() {
        return this.row;}

    public int getColumn() {
        return this.column;}
}
