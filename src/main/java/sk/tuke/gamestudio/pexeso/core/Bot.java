package sk.tuke.gamestudio.pexeso.core;

import java.util.*;

public class Bot {
    private final Deque<Tile> memory = new ArrayDeque<>();
    private int queueSize;
    private int difficulty;

    public Bot() {
    }

    private Tile tileIdInQueue(Tile targetTile){
        for(Tile tile : memory){
            if(tile.getPairId() == targetTile.getPairId()) return tile;
        }
        return null;
    }

    private List<Tile> findMatchingPairInMemory(){
        List<Tile> twoSameTiles = new ArrayList<>();
        List<Tile> queueAsList = new ArrayList<>(memory);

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

    private void clearGuessedInQueue(){
        memory.removeIf(tile -> tile.getState() == TileState.GUESSED);
    }

    private Tile botsTileToFlip(Field field) {
        Random random = new Random();
        int notFlipped = field.notFlippedCount();
        int tileCount = field.getRowCount() * field.getColumnCount();

        if (notFlipped == 0) return null;

        Tile flippedByBot = null;
        boolean isFlipped = false;
        while (!isFlipped){
            int randomTile = random.nextInt(tileCount) + 1;
            for (int i = 0; i < field.getRowCount(); i++) {
                for (int j = 0; j < field.getColumnCount(); j++) {
                    randomTile--;
                    if (randomTile == 0) {
                        if (field.getTile(i, j).getState() == TileState.NOTFLIPPED && !memory.contains(field.getTile(i, j))) {
                            flippedByBot = field.getTile(i, j);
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

    public void addToQueue(Tile tile, int maxSize) {
        if(tile==null) {
            System.out.println("NULL TILE adding to botsQueue.");
            return;
        }
        if(memory.contains(tile)) return;
        if (memory.size() >= maxSize) {
            memory.pollLast();
        }
        memory.addFirst(tile);
    }

    public void botsTilesToFlip(Field field){
        clearGuessedInQueue();
        Tile flippedByBot1, flippedByBot2;
        List<Tile> twoSameInQueue = findMatchingPairInMemory();
        if(twoSameInQueue != null){
            flippedByBot1 = field.getTile(twoSameInQueue.get(0).getRow(), twoSameInQueue.get(0).getColumn());
            flippedByBot2 = field.getTile(twoSameInQueue.get(1).getRow(), twoSameInQueue.get(1).getColumn());
        }else{
            flippedByBot1 = botsTileToFlip(field);
            flippedByBot2 = flippedByBot1;
            while(flippedByBot1 == flippedByBot2) {
                if (tileIdInQueue(flippedByBot1) != null) {
                    flippedByBot2 = tileIdInQueue(flippedByBot1);
                } else {
                    flippedByBot2 = botsTileToFlip(field);
                }
            }
        }
        field.addToFlippedTiles(flippedByBot1, 0);
        field.addToFlippedTiles(flippedByBot2, 1);
    }

    public int handleBotDifficulty(int difficulty){
        this.difficulty = difficulty;
        int botsDifficulty = difficulty;
        if(difficulty == 1) botsDifficulty = 2;
        else if(difficulty == 2) botsDifficulty = 4;
        else if(difficulty == 3) botsDifficulty = 6;
        else if(difficulty == 4) botsDifficulty = 100;
        return botsDifficulty;
    }

    public void handleQueue(Field field, boolean guessed){
        if(!guessed){
            addToQueue(field.getFlippedTile(0), queueSize);
            addToQueue(field.getFlippedTile(1), queueSize);
        }
    }

    public Deque<Tile> getMemory(){
        return memory;
    }

    public void setQueueSize(int size) {
        this.queueSize = size;}

    public int getQueueSize() {
        return queueSize;}

    public int getDifficulty(){
        return difficulty;}

    public void setDifficulty(int difficulty){
        this.difficulty = difficulty;
    }
}
