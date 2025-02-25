package sk.tuke.kpi.kp.pexeso.consoleui;

import sk.tuke.kpi.kp.pexeso.core.Field;
import sk.tuke.kpi.kp.pexeso.core.Tile;
import sk.tuke.kpi.kp.pexeso.core.TileState;

import java.util.Scanner;

public class ConsoleUI {
    public ConsoleUI(){
    }
    public void play(Field field){
        printField(field);
        while(!field.isSolved()){
            System.out.println("Write to flip the tile (ROW COLUMN): ");
            handleInput(field);
            printField(field);
            handleCoupleTiles(field);
        }
    }
    private void handleInput(Field field){
        Scanner scanner = new Scanner(System.in);
        boolean isCorrect = false;
        int inputRow = 0;
        int inputColumn = 0;
        int rows = field.getRowCount();
        int columns = field.getColumnCount();

        while(!isCorrect){
            inputRow = scanner.nextInt()-1;
            inputColumn = scanner.nextInt()-1;
            if(inputRow>=0 && inputColumn>=0 && inputRow<=rows && inputColumn<=columns){
                isCorrect = true;
            }else{
                System.out.println("Row should be "+1+"-"+rows+", and column "+1+"-"+columns+".");
                System.out.println("Try again: ");
            }
        }
        field.flipTile(inputRow, inputColumn);
    }
    private void handleCoupleTiles(Field field){
        Tile firstFlippedTile = null;
        Tile secondFlippedTile = null;
        int flippedTiles = 0;

        for(int i=0; i<field.getRowCount(); i++){
            for(int j=0; j<field.getColumnCount(); j++){
                if(field.getTiles()[i][j].getState()==TileState.FLIPPED){
                    flippedTiles++;
                    if(flippedTiles==1){
                        firstFlippedTile = field.getTiles()[i][j];
                    }else secondFlippedTile = field.getTiles()[i][j];
                }
            }
        }
        if(flippedTiles==2){
            if(firstFlippedTile.getPairId() == secondFlippedTile.getPairId()){
                firstFlippedTile.setState(TileState.GUESSED);
                secondFlippedTile.setState(TileState.GUESSED);
            }else{
                firstFlippedTile.setState(TileState.NOTFLIPPED);
                secondFlippedTile.setState(TileState.NOTFLIPPED);
            }
        }
    }
    private void printPairId(Field field){
        for(int i=0; i<field.getRowCount(); i++){
            for(int j=0; j<field.getColumnCount(); j++){
                System.out.print(field.getTiles()[i][j].getPairId() + " ");
            }
            System.out.println();
        }
        System.out.println();
    }
    private void printField(Field field){
        for (int i = 0; i < field.getRowCount(); i++) {
            for (int j = 0; j < field.getColumnCount(); j++) {
                if (field.getTiles()[i][j].getState() == TileState.NOTFLIPPED) {
                    System.out.print("x ");
                } else {
                    System.out.print(field.getTiles()[i][j].getPairId() + " ");
                }
            }
            System.out.println();
        }
    }
}