package app.model;

public class Grid{
    private final int size;
    private final CellState[][] cells;

    //------------------------------Constructor------------------------------

    public Grid(int size){
        this.size = size;
        this.cells = new CellState[size][size];

        for(int r = 0; r < size; r++){
            for(int c = 0; c < size; c++){
                cells[r][c] = CellState.EMPTY;
            }
        }
    }//Grid()

    //------------------------------setters and getters------------------------------

    public int getSize(){
        return size;
    }

    public CellState getCell(int row, int col){

        if(row < 0 || row >= size || col < 0 || col >= size){
            return null;
        }

        return cells[row][col];
    }

    public void setCell(int row, int col, CellState state){

        if(row < 0 || row >= size || col < 0 || col >= size){
            return;
        }

        cells[row][col] = state;
    }

    //------------------------------methods------------------------------

    public boolean isSafe(int row, int col){
        // check same column above
        for(int r = 0; r < row; r++){

            if(cells[r][col] == CellState.QUEEN){
                return false;
            }

        }

        // check upper-left diagonal
        for(int r = row - 1, c = col - 1; r >= 0 && c >= 0; r--, c--){

            if(cells[r][c] == CellState.QUEEN){
                return false;
            }

        }

        // check upper-right diagonal
        for(int r = row - 1, c = col + 1; r >= 0 && c < size; r--, c++){

            if(cells[r][c] == CellState.QUEEN){
                return false;
            }

        }

        return true;
    }//isSafe()

    public CellState[][] copyCells(){
        CellState[][] copy = new CellState[size][size];

        for(int r = 0; r < size; r++){

            for(int c = 0; c < size; c++){
                copy[r][c] = cells[r][c];
            }

        }

        return copy;
    }//copyCells()

    public void reset(){

        for(int r = 0; r < size; r++){

            for(int c = 0; c < size; c++){
                cells[r][c] = CellState.EMPTY;
            }
            
        }
        
    }//reset()

}//class Grid

