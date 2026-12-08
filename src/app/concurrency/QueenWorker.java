package app.concurrency;

import app.model.CellState;
import app.model.Grid;

import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

public class QueenWorker extends Thread{
    private final int workerId;
    private final int startCol;
    private final int n;
    private final Grid grid;
    private final Semaphore semaphore;
    private final ReentrantLock mutex;
    private final SearchMonitor monitor;
    private final List<CellState[][]> solutions;
    private final BoardListener listener;
    private volatile int delayMs;
    private int localSolutions = 0;

    //------------------------------Constructor------------------------------

    public QueenWorker(
            int workerId,
            int n,
            int startCol,
            Semaphore semaphore,
            ReentrantLock mutex,
            SearchMonitor monitor,
            List<CellState[][]> solutions,
            BoardListener listener,
            int delayMs
    ){
        this.workerId = workerId;
        this.n = n;
        this.startCol = startCol;
        this.grid = new Grid(n);
        this.semaphore = semaphore;
        this.mutex = mutex;
        this.monitor = monitor;
        this.solutions = solutions;
        this.listener = listener;
        this.delayMs = delayMs;
        setName("QueenWorker-" + workerId);
    }//QueenWorker()

    public void setDelayMs(int delayMs){
        this.delayMs = delayMs;
    }

    //------------------------------run------------------------------

    @Override
    public void run(){
        boolean acquired = false;
        try{
            notifyGui("Waiting for CPU slot...");
            semaphore.acquire();
            acquired = true;

            if(monitor.isStopped()){
                notifyGui("Stopped");
                return;
            }

            // Place the first queen in row 0 at startCol
            grid.setCell(0, startCol, CellState.QUEEN);
            notifyGui("Searching from col " + startCol);
            pauseStep();

            backtrack(1);

            if(monitor.isStopped()){
                notifyGui("Stopped (" + localSolutions + " found)");
            }
            else{
                grid.reset();
                grid.setCell(0, startCol, CellState.QUEEN);
                notifyGui("Done (" + localSolutions + " found)");
            }
        }
        catch(InterruptedException e){
            Thread.currentThread().interrupt();
            notifyGui("Interrupted");
        }
        finally{

            if(acquired){
                semaphore.release();
            }
            
            monitor.workerFinished();
        }
    }//run()

    private void backtrack(int row) throws InterruptedException{
        monitor.waitIfPaused();
        if(monitor.isStopped()){
            return;
        }

        if(row == n){
            CellState[][] snapshot = grid.copyCells();
            localSolutions++;

            // Mutex protects the shared solutions list
            mutex.lock();
            try{
                solutions.add(snapshot);
            }
            finally{
                mutex.unlock();
            }

            if(listener != null){
                listener.onSolutionFound(workerId, snapshot);
            }
            notifyGui("Solution! (" + localSolutions + " found)");
            pauseStep();
            return;
        }

        for(int col = 0; col < n; col++){
            monitor.waitIfPaused();
            if(monitor.isStopped()){
                return;
            }

            // Show the cell being tested
            grid.setCell(row, col, CellState.TRYING);
            notifyGui("Row " + row + ", Col " + col);
            pauseStep();

            if(grid.isSafe(row, col)){
                grid.setCell(row, col, CellState.QUEEN);
                notifyGui("Placed at (" + row + "," + col + ")");
                pauseStep();

                backtrack(row + 1);

                // Backtrack
                grid.setCell(row, col, CellState.EMPTY);
            }
            else{
                grid.setCell(row, col, CellState.EMPTY);
            }
        }
    }//backtrack()

    private void pauseStep() throws InterruptedException{
        if(delayMs > 0 && !monitor.isStopped()){
            Thread.sleep(delayMs);
        }
    }

    private void notifyGui(String status){
        if(listener != null){
            listener.onBoardUpdate(workerId, grid.copyCells(), status);
        }
    }

}//class QueenWorker

