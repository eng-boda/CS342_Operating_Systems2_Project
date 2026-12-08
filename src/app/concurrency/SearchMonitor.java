package app.concurrency;

public class SearchMonitor{
    private boolean paused = false;
    private boolean stopped = false;
    private int activeWorkers = 0;

    public synchronized void workerStarted(){
        activeWorkers++;
    }

    public synchronized void workerFinished(){
        activeWorkers--;
        if(activeWorkers <= 0){
            activeWorkers = 0;
            notifyAll();
        }
    }

    public synchronized void waitIfPaused() throws InterruptedException{
        while(paused && !stopped){
            wait();
        }
    }

    public synchronized void pause(){
        paused = true;
    }

    public synchronized void resume(){
        paused = false;
        notifyAll();
    }

    public synchronized void stop(){
        stopped = true;
        paused = false;
        notifyAll();
    }

    public synchronized boolean isStopped(){
        return stopped;
    }

    public synchronized boolean isPaused(){
        return paused;
    }

    public synchronized int getActiveWorkers(){
        return activeWorkers;
    }

    public synchronized void waitForAllWorkers() throws InterruptedException{
        while(activeWorkers > 0){
            wait();
        }
    }

}//class SearchMonitor

