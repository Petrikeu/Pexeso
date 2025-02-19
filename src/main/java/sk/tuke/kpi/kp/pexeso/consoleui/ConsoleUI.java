package sk.tuke.kpi.kp.pexeso.consoleui;

import sk.tuke.kpi.kp.pexeso.core.Field;
import sk.tuke.kpi.kp.pexeso.core.TileState;

import java.util.Scanner;

public class ConsoleUI {
    private int FirstInputRow = 0;
    private int FirstInputColumn = 0;
    private int SecondInputRow;
    private int SecondInputColumn;
    private Field field;
    private int rows = 3;
    private int columns = 2;
    private Scanner scanner = new Scanner(System.in);

    public ConsoleUI(){
    }
    public void play(){
        field = new Field(rows, columns);
        if(field.getRowCount()*field.getColumnCount()%2!=0) {
            System.out.println("Neparny pocet policok!");
            return;
        }
        field.generate();



        //HADZE CHYBU PRI NESPRAVNOM ZADANI ROW/COL V PRIEBEHU HRY



        while(!field.isSolved()){
            for(int m=0; m<2; m++) {
                handleInput();
                while (FirstInputRow < 0 || FirstInputColumn < 0 || FirstInputRow > rows || FirstInputColumn > columns) {
                    System.out.println("Zly riadok alebo stlpec!");
                    handleInput();
                }
                System.out.println("Rotating row/column: " + FirstInputRow + "/" + FirstInputColumn);
                field.getTiles()[FirstInputRow][FirstInputColumn].setState(TileState.FLIPPED);

                checkState(field);
                printPairId(field);
                printField(field);
                //pri neuspesnej dvojici vratit nazad do NOTFLIPPED
                if(m==1){
                    field.flippedToNotFlipped();
                }
            }
        }
    }
    public void handleInput(){
        System.out.print("Zadaj riadok a stlpec: ");
        FirstInputRow = scanner.nextInt()-1;
        FirstInputColumn = scanner.nextInt()-1;
    }
    public void printPairId(Field field){
        for(int i=0; i<field.getRowCount(); i++){
            for(int j=0; j<field.getColumnCount(); j++){
                System.out.print(field.getTiles()[i][j].getPairId() + " ");
            }
            System.out.println();
        }
        System.out.println();
    }
    public void printField(Field field){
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
    public void checkState(Field field){
        //NEDA SA JEDNODUCHSIE ?
        int firstIdFromPair = 0;
        int secondIdFromPair = 0;
        int tileRow1 = 0;
        int tileColumn1 = 0;
        int tileRow2 = 0;
        int tileColumn2 = 0;
        int countIndex = 0;

        for (int i = 0; i < field.getRowCount(); i++) {
            for (int j = 0; j < field.getColumnCount(); j++) {
                //only 2 are FLIPPED
                if(field.getTiles()[i][j].getState()==TileState.FLIPPED && countIndex==0){
                    firstIdFromPair = field.getTiles()[i][j].getPairId();
                    tileRow1 = i;
                    tileColumn1 = j;
                    countIndex++;
                }else if(field.getTiles()[i][j].getState()==TileState.FLIPPED && countIndex !=0){
                    secondIdFromPair = field.getTiles()[i][j].getPairId();
                    tileRow2 = i;
                    tileColumn2 = j;
                }
            }
        }
        if(firstIdFromPair==secondIdFromPair){
            field.getTiles()[tileRow1][tileColumn1].setState(TileState.GUESSED);
            field.getTiles()[tileRow2][tileColumn2].setState(TileState.GUESSED);
        }
    }
    public Scanner getScanner(){
        return scanner;
    }
}
