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
        bot.setDifficulty(4);
    }

    @Test
    public void addToQueue(){
        assertTrue(bot.getMemory().isEmpty());
        bot.setDifficulty(1);
        Tile tile1 = field.getTile(1,1);
        Tile tile2 = field.getTile(1,2);
        bot.addToQueue(tile1, bot.getDifficulty());
        assertFalse(bot.getMemory().isEmpty());
        bot.addToQueue(tile2, bot.getDifficulty());
        assertEquals(1, bot.getMemory().size());
        assertEquals(bot.getMemory().getFirst(), tile2);
    }

    /*@Test
    public void botsTileToFlip() {
        Field newField = new Field(2, 3);
        bot.addToQueue(newField.getTile(0, 0), 9);
        bot.addToQueue(newField.getTile(0, 1), 9);
        bot.addToQueue(newField.getTile(0, 2), 9);
        bot.addToQueue(newField.getTile(1, 0), 9);
        bot.addToQueue(newField.getTile(1, 1), 9);
        Tile botsTile = bot.botsTileToFlip(newField);
        assertEquals(newField.getTile(1, 2), botsTile);

        while (!bot.getBotsQueue().isEmpty()) {
            bot.getBotsQueue().poll();
        }
        assertTrue(bot.getBotsQueue().isEmpty());
    }*/


}
