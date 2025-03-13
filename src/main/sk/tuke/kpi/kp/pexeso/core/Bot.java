package sk.tuke.kpi.kp.pexeso.core;

import java.util.*;

public class Bot {
    private final Deque<Tile> botsQueue = new ArrayDeque<>();
    private int difficulty;

    public Bot(int difficulty) {
        this.difficulty = difficulty;}

    public void setDifficulty(int difficulty) {
        this.difficulty = difficulty;}

    public int getDifficulty() {
        return difficulty;}

    public void addToQueue(Deque<Tile> deque, Tile tile, int maxSize) {
        if(tile==null) {
            System.out.println("NULL TILE adding to botsQueue.");
            return;
        }
        if(botsQueue.contains(tile)) return;
        if (deque.size() >= maxSize) {
            deque.pollLast();
        }
        deque.addFirst(tile);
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
                        if (field.getTile(i, j).getState() == TileState.NOTFLIPPED && !botsQueue.contains(field.getTile(i, j))) {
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

    private Tile tileIdInQueue(Tile targetTile){
        for(Tile tile : botsQueue){
            if(tile.getPairId() == targetTile.getPairId()) return tile;
        }
        return null;
    }

    private List<Tile> lookForSameInQueue(){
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

    private void clearGuessedInQueue(){
        botsQueue.removeIf(tile -> tile.getState() == TileState.GUESSED);
    }

    public void botsTilesToFlip(Field field){
        clearGuessedInQueue();
        Tile flippedByBot1, flippedByBot2;
        List<Tile> twoSameInQueue = lookForSameInQueue();
        if(twoSameInQueue != null){
            flippedByBot1 = field.getTile(twoSameInQueue.getFirst().getRow(), twoSameInQueue.getFirst().getColumn());
            flippedByBot2 = field.getTile(twoSameInQueue.get(1).getRow(), twoSameInQueue.get(1).getColumn());
        }else{
            flippedByBot1 = botsTileToFlip(field);
            flippedByBot2 = flippedByBot1;
            while(flippedByBot1==flippedByBot2) {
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
        int botsDifficulty = difficulty;
        if(difficulty == 1) botsDifficulty = 2;
        else if(difficulty == 2) botsDifficulty = 5;
        else if(difficulty == 3) botsDifficulty = 7;
        else if(difficulty == 4) botsDifficulty = 100;
        return botsDifficulty;
    }

    public Deque<Tile> getBotsQueue(){
        return botsQueue;
    }
}