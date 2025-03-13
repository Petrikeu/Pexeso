package sk.tuke.kpi.kp.gamestudio.pexeso.core;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class FieldTest {
    private Field field;
    private final int rowCount = 4;
    private final int columnCount = 4;

    @Before
    public void setup(){
        field = new Field(rowCount, columnCount);
    }

    @Test
    public void flipTile() {
        boolean isFlipped;
        field.getTile(1, 2).setState(TileState.NOTFLIPPED);
        field.flipTile(1,2);
        isFlipped = field.getTile(1, 2).getState() == TileState.FLIPPED;
        assertTrue (isFlipped);
    }

    @Test
    public void checkNullInField(){
        int nullCount = 0;
        for(int i=0; i<rowCount; i++){
            for(int j=0; j<columnCount; j++){
                if(field.getTile(i, j)==null){
                    nullCount++;
                }
            }
        }
        assertEquals(0, nullCount);
    }

    @Test
    public void isSolved(){
        for(int i=0; i<rowCount; i++){
            for(int j=0; j<columnCount; j++){
                field.getTile(i, j).setState(TileState.GUESSED);
            }
        }
        assertTrue(field.isSolved());
    }

    @Test
    public void tilePairs(){
        int pairs = rowCount * columnCount / 2;

        List<Integer> values = new ArrayList<>();
        for (int i = 1; i < pairs+1; i++){
            values.add(i);
            values.add(i);
        }
        for(int m=0; m<rowCount; m++){
            for(int n=0; n<columnCount; n++){
                values.remove((Integer) field.getTile(m, n).getPairId());
            }
        }
        assertTrue(values.isEmpty());
    }

    @Test
    public void handleCoupleTiles() {
        assertEquals(rowCount*columnCount, field.notFlippedCount());
        field.getTile(1,1).setTileId(1000);
        field.flipTile(1,1);
        field.getTile(2,2).setTileId(1000);
        field.flipTile(2,2);
        field.handleCoupleTiles();
        assertEquals(TileState.GUESSED, field.getTile(1,1).getState());
        assertEquals( TileState.GUESSED, field.getTile(2,2).getState());
    }

    @Test
    public void handleScoreAndQueue() {
        Bot bot = new Bot();
        field.handleScoreAndQueue(true, bot, 1);
        assertEquals(1, field.getPlayerScore());
        assertEquals(0, field.getBotScore());
        field.handleScoreAndQueue(true, bot, 0);
        assertEquals(1, field.getPlayerScore());
        assertEquals(1, field.getBotScore());
        assertTrue(bot.getBotsQueue().isEmpty());
        field.addToFlippedTiles(new Tile(1, TileState.NOTFLIPPED, 1, 1), 0);
        field.addToFlippedTiles(new Tile(1, TileState.NOTFLIPPED, 1, 2), 1);
        field.handleScoreAndQueue(false, bot, 1);
        assertFalse(bot.getBotsQueue().isEmpty());
    }
}