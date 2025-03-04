package sk.tuke.kpi.kp.pexeso.core;

import java.util.*;

public class Bot {
    private final Deque<Tile> botsQueue = new ArrayDeque<>();
    private final int difficulty;

    public Bot(int difficulty) {
        this.difficulty = difficulty;
    }
    public int getDifficulty(){
        return difficulty;
    }
    public void addToQueue(Deque<Tile> deque, Tile tile, int maxSize) {
        if(tile==null) {
            System.out.println("NULL TILE adding to botsQueue.");
            return;
        }
        if(isInQueue(tile)) return;
        if (deque.size() >= maxSize) {
            deque.pollLast();
        }
        deque.addFirst(tile);
    }
    public Tile botsFlipTile(Field field, List<Tile> playerTiles, int turn) {
        Random random = new Random();
        int notFlipped = field.notFlippedCount();
        int tileCount = field.getRowCount() * field.getColumnCount();

        if (notFlipped == 0) {
            System.out.println("No more tiles to flip for BOT!");
            return null;
        }
        Tile flippedByBot = null;
        boolean isFlipped = false;
        while (!isFlipped){
            int randomTile = random.nextInt(tileCount) + 1;
            for (int i = 0; i < field.getRowCount(); i++) {
                for (int j = 0; j < field.getColumnCount(); j++) {
                    randomTile--;
                    if (randomTile == 0) {
                        if (field.getTile(i, j).getState() == TileState.NOTFLIPPED) {
                            if(isInQueue(field.getTile(i, j)) && turn==1) continue;
                            field.flipTile(i, j);
                            flippedByBot = field.getTile(i, j);
                            System.out.println("Flipping: " + (i + 1) + " " + (j + 1));
                            isFlipped = true;
                            break;
                        }
                    }
                }
                if(isFlipped) break;
            }
        }
        return flippedByBot;
    }
    public Deque<Tile> getBotsQueue(){
        return botsQueue;
    }
    public boolean isInQueue(Tile targetTile){
        for(Tile tile : botsQueue){
            if(tile == targetTile) return true;
        }
        return false;
    }
    public Tile isIdInQueue(Tile targetTile){
        for(Tile tile : botsQueue){
            if(tile.getPairId() == targetTile.getPairId()) return tile;
        }
        return null;
    }
    public List<Tile> lookForSameInQueue(){
        List<Tile> twoSameTiles = new ArrayList<>();
        List<Tile> queueAsList = new ArrayList<>(botsQueue);

        for (int i = 0; i < queueAsList.size(); i++) {
            for (int j = i + 1; j < queueAsList.size(); j++) {
                Tile tile1 = queueAsList.get(i);
                Tile tile2 = queueAsList.get(j);
                if (tile1.getPairId() == tile2.getPairId()) {
                    twoSameTiles.add(tile1);
                    twoSameTiles.add(tile2);
                    return twoSameTiles;
                }
            }
        }
        return null;
    }
    public void clearGuessedInQueue(){
        botsQueue.removeIf(tile -> tile.getState() == TileState.GUESSED);
    }
}