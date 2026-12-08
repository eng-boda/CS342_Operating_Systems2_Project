package app.concurrency;

import app.model.CellState;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.ReentrantLock;

public class NQueenCoordinator{
    private final int n;
    private final int maxConcurrentThreads;
    private final Semaphore semaphore;
    private final ReentrantLock mutex;
    private final SearchMonitor monitor;
    private final List<CellState[][]> solutions;
    private final QueenWorker[] workers;
    private final BoardListener listener;
    private long startTimeMs;

    //------------------------------Constructor------------------------------

    public NQueenCoordinator(int n, int maxConcurrentThreads, int delayMs, BoardListener listener){
        this.n = n;
        this.maxConcurrentThreads = Math.max(1, maxConcurrentThreads);
        this.semaphore = new Semaphore(this.maxConcurrentThreads);
        this.mutex = new ReentrantLock();
        this.monitor = new SearchMonitor();
        this.solutions = new ArrayList<>();
        this.workers = new QueenWorker[n];
        this.listener = listener;

        for(int col = 0; col < n; col++){
            workers[col] = new QueenWorker(
                    col,
                    n,
                    col,
                    semaphore,
                    mutex,
                    monitor,
                    solutions,
                    listener,
                    delayMs
            );
        }
    }//NQueenCoordinator()

    //------------------------------methods------------------------------

    public void start(){
        startTimeMs = System.currentTimeMillis();

        for(int i = 0; i < n; i++){
            monitor.workerStarted();
        }

        for(int i = 0; i < n; i++){
            workers[i].start();
        }

        // Wait for all workers in a background thread so GUI stays responsive
        Thread waiter = new Thread(() -> {
            try{
                monitor.waitForAllWorkers();
                long elapsed = System.currentTimeMillis() - startTimeMs;
                int count;
                mutex.lock();
                try{
                    count = solutions.size();
                }
                finally{
                    mutex.unlock();
                }
                if(listener != null){
                    listener.onAllFinished(count, elapsed);
                }
            }
            catch(InterruptedException e){
                Thread.currentThread().interrupt();
            }
        });
        waiter.setName("Coordinator-Waiter");
        waiter.start();
    }//start()

    public void pause(){
        monitor.pause();
    }

    public void resume(){
        monitor.resume();
    }

    public void stop(){
        monitor.stop();
        for(QueenWorker worker : workers){
            worker.interrupt();
        }
    }

    public void setDelayMs(int delayMs){
        for(QueenWorker worker : workers){
            worker.setDelayMs(delayMs);
        }
    }

    public boolean isPaused(){
        return monitor.isPaused();
    }

    public int getMaxConcurrentThreads(){
        return maxConcurrentThreads;
    }

}//class NQueenCoordinator

