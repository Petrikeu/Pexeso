package sk.tuke.kpi.kp.gamestudio.pexeso.core;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
public class BotTest {
    private Field field;
    private Bot bot;

    @Before
    public void setup(){
        field = new Field(4,4);
        bot = new Bot();
        bot.setQueueSize(4);
    }

    @Test
    public void addToQueue(){
        assertTrue(bot.getMemory().isEmpty());
        bot.setQueueSize(1);
        Tile tile1 = field.getTile(1,1);
        Tile tile2 = field.getTile(1,2);
        bot.addToQueue(tile1, bot.getQueueSize());
        assertFalse(bot.getMemory().isEmpty());
        bot.addToQueue(tile2, bot.getQueueSize());
        assertEquals(1, bot.getMemory().size());
        assertEquals(bot.getMemory().getFirst(), tile2);
    }

    @Test
    public void botsSameTilesInQueueToFlip(){
        //two same in queue
        field.getTile(0,0).setTileId(1);
        field.getTile(0, 1).setTileId(1);
        bot.addToQueue(field.getTile(0, 1), 2);
        bot.addToQueue(field.getTile(0, 0), 2);
        bot.botsTilesToFlip(field);
        assertEquals(field.getTile(0, 0), bot.getMemory().getFirst());
        assertEquals(field.getTile(0, 1), bot.getMemory().getLast());

        assertEquals(field.getFlippedTile(0), bot.getMemory().getFirst());
        assertEquals(field.getFlippedTile(1), bot.getMemory().getLast());
    }
}
