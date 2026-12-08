package app.concurrency;

import app.model.CellState;

public interface BoardListener{
    void onBoardUpdate(int workerId, CellState[][] cells, String status);
    void onSolutionFound(int workerId, CellState[][] solution);
    void onAllFinished(int totalSolutions, long elapsedMs);
}

