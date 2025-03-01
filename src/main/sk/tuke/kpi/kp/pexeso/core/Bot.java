package sk.tuke.kpi.kp.pexeso.core;

import java.util.Deque;
import java.util.Random;

public class Bot {
    private Deque<Tile> botsQueue;
    private int difficulty = 5;

    public Bot(Deque<Tile> botsQueue) {
        this.botsQueue = botsQueue;
    }
    public int getDifficulty(){
        return difficulty;
    }
    public void addToQueue(Deque<Tile> deque, Tile tile, int maxSize) {
        if (deque.size() >= maxSize) {
            deque.pollLast();
        }
        deque.addFirst(tile);
    }
    public void botsflipTile(Field field, Bot bot, Tile first, Tile second) {
        Random random = new Random();
        int notFlipped = field.getNotFlipped();
        int tileCount = field.getRowCount() * field.getColumnCount();

        if (notFlipped == 0) {
            System.out.println("No more tiles to flip for BOT!");
            return;
        }

        boolean isFlipped = false;
        while (!isFlipped){
            int randomTile = random.nextInt(tileCount) + 1;
            for (int i = 0; i < field.getRowCount(); i++) {
                for (int j = 0; j < field.getColumnCount(); j++) {
                    randomTile--;
                    if (randomTile == 0) {
                        if (field.getTile(i, j).getState() == TileState.NOTFLIPPED) {
                            field.flipTile(i, j);
                            System.out.println("Flipping: "+(i+1)+" "+(j+1));
                            isFlipped = true;
                            break;
                        }
                    }
                }
                if(isFlipped) break;
            }
        }
    }
}