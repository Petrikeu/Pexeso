package sk.tuke.kpi.kp.pexeso.tests;

import org.junit.Before;
import org.junit.Test;
import sk.tuke.kpi.kp.pexeso.core.Field;
import sk.tuke.kpi.kp.pexeso.core.TileState;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class FieldTest {
    private Field field;
    private int rowCount = 4;
    private int columnCount = 4;

    @Before
    public void setup(){
        field = new Field(rowCount, columnCount);
    }
    @Test
    public void checkNullInField(){
        int nullCount = 0;
        for(int i=0; i<rowCount; i++){
            for(int j=0; j<columnCount; j++){
                if(field.getTiles()[i][j]==null){
                    nullCount++;
                }
            }
        }
        assertEquals("Null Tile was found in the field", 0, nullCount);
    }
    @Test
    public void checkIfIsOddField(){
        boolean isOdd;
        if(rowCount*columnCount % 2 == 0) isOdd = true;
        else isOdd = false;
        assertTrue("Field has odd number of tiles.", isOdd);
    }
    @Test
    public void checkFlipTile(){
        boolean isFlipped;
        field.getTiles()[1][2].setState(TileState.NOTFLIPPED);
        field.flipTile(1,2);
        if(field.getTiles()[1][2].getState()==TileState.FLIPPED){
            isFlipped = true;
        }else{
            isFlipped = false;
        }
        assertTrue("function flipTile did not flipped the tile.", isFlipped);

    }
    @Test
    public void checkIsSolved(){
        for(int i=0; i<rowCount; i++){
            for(int j=0; j<columnCount; j++){
                field.getTiles()[i][j].setState(TileState.GUESSED);
            }
        }
        assertTrue("The function isSolved is not working properly.", field.isSolved());
    }
    @Test
    public void checkTilePairs(){
        int pairs = rowCount * columnCount / 2;

        List<Integer> values = new ArrayList<>();
        for (int i = 1; i < pairs+1; i++){
            values.add(i);
            values.add(i);
        }
        for(int m=0; m<rowCount; m++){
            for(int n=0; n<columnCount; n++){
                values.remove((Integer) field.getTiles()[m][n].getPairId());
            }
        }
        assertTrue("Not every tile has pair.", values.isEmpty());
    }
    @Test
    public void checkIfAreNOTFLIPPED(){
        int flippedCounter = 0;
        for(int i=0; i<rowCount; i++){
            for(int j=0; j<columnCount; j++){
                if(field.getTiles()[i][j].getState() != TileState.NOTFLIPPED){
                    flippedCounter++;
                }
            }
        }
        assertEquals("Not flipped tile was found in the field.", 0, flippedCounter);
    }
}
