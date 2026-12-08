package app.gui;

import app.concurrency.BoardListener;
import app.concurrency.NQueenCoordinator;
import app.model.CellState;

import javax.swing.ImageIcon;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame implements BoardListener{
    private JSpinner nSpinner;
    private JSlider delaySlider;
    private JLabel delayValueLabel;
    private JButton startButton;
    private JButton pauseButton;
    private JButton resetButton;

    private JPanel boardsContainer;
    private BoardPanel[] workerBoards;
    private JLabel[] workerStatusLabels;

    private DefaultListModel<String> solutionListModel;
    private JList<String> solutionList;
    private BoardPanel solutionPreviewBoard;
    private final List<CellState[][]> foundSolutions = new ArrayList<>();

    private JLabel statusBarLabel;
    private NQueenCoordinator coordinator;
    private int currentN = 6;

    //------------------------------Constructor------------------------------

    public MainFrame(){
        setIconImage(
            new ImageIcon("resources/imgs/cpu2.png").getImage()
        );

        setTitle("N-Queens Multi-Threaded Solver (OS2 Project #4)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        initTopPanel();
        initCenterPanel();
        initRightPanel();
        initBottomPanel();

        buildWorkerBoards(currentN);
    }//MainFrame()

    //------------------------------UI Setup------------------------------

    private void initTopPanel(){
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        topPanel.setBorder(BorderFactory.createTitledBorder("Controls"));

        topPanel.add(new JLabel("Board Size (N):"));
        nSpinner = new JSpinner(new SpinnerNumberModel(currentN, 1, 12, 1));
        topPanel.add(nSpinner);

        topPanel.add(new JLabel("Delay (ms):"));
        delaySlider = new JSlider(0, 300, 60);
        delaySlider.setPreferredSize(new Dimension(130, 24));
        delayValueLabel = new JLabel("60 ms");
        delaySlider.addChangeListener(e -> {
            int val = delaySlider.getValue();
            delayValueLabel.setText(val + " ms");
            if(coordinator != null){
                coordinator.setDelayMs(val);
            }
        });
        topPanel.add(delaySlider);
        topPanel.add(delayValueLabel);

        startButton = new JButton("Start");
        pauseButton = new JButton("Pause");
        resetButton = new JButton("Reset");

        pauseButton.setEnabled(false);

        startButton.addActionListener(e -> startSolving());
        pauseButton.addActionListener(e -> togglePause());
        resetButton.addActionListener(e -> resetSolver());

        topPanel.add(startButton);
        topPanel.add(pauseButton);
        topPanel.add(resetButton);

        add(topPanel, BorderLayout.NORTH);
    }//initTopPanel()

    private void initCenterPanel(){
        boardsContainer = new JPanel();
        JScrollPane scrollPane = new JScrollPane(boardsContainer);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Thread Search Space Exploration (Real-Time)"));
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }//initCenterPanel()

    private void initRightPanel(){
        JPanel rightPanel = new JPanel(new BorderLayout(6, 6));
        rightPanel.setPreferredSize(new Dimension(260, 0));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Found Solutions"));

        solutionListModel = new DefaultListModel<>();
        solutionList = new JList<>(solutionListModel);
        solutionList.addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting()){
                int idx = solutionList.getSelectedIndex();
                if(idx >= 0 && idx < foundSolutions.size()){
                    solutionPreviewBoard.updateBoard(foundSolutions.get(idx));
                }
            }
        });

        JScrollPane listScroll = new JScrollPane(solutionList);
        rightPanel.add(listScroll, BorderLayout.CENTER);

        solutionPreviewBoard = new BoardPanel(currentN, 220);
        JPanel previewWrapper = new JPanel(new BorderLayout());
        previewWrapper.setBorder(BorderFactory.createTitledBorder("Selected Solution"));
        previewWrapper.add(solutionPreviewBoard, BorderLayout.CENTER);
        rightPanel.add(previewWrapper, BorderLayout.SOUTH);

        add(rightPanel, BorderLayout.EAST);
    }//initRightPanel()

    private void initBottomPanel(){
        int cores = Runtime.getRuntime().availableProcessors();
        statusBarLabel = new JLabel("Ready | Available CPU cores (Semaphore permits): " + cores);
        statusBarLabel.setBorder(BorderFactory.createEmptyBorder(4, 10, 6, 10));
        add(statusBarLabel, BorderLayout.SOUTH);
    }//initBottomPanel()

    private void buildWorkerBoards(int n){
        boardsContainer.removeAll();

        int cols = Math.min(n, 3);
        int rows = (int) Math.ceil((double) n / cols);
        boardsContainer.setLayout(new GridLayout(rows, cols, 10, 10));
        boardsContainer.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        workerBoards = new BoardPanel[n];
        workerStatusLabels = new JLabel[n];

        for(int i = 0; i < n; i++){
            JPanel card = new JPanel(new BorderLayout(4, 4));
            card.setBorder(BorderFactory.createTitledBorder("Thread " + (i + 1) + " (Start Col " + i + ")"));

            BoardPanel bp = new BoardPanel(n, 180);
            JLabel statusLbl = new JLabel("Idle");
            statusLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
            statusLbl.setHorizontalAlignment(JLabel.CENTER);

            workerBoards[i] = bp;
            workerStatusLabels[i] = statusLbl;

            card.add(bp, BorderLayout.CENTER);
            card.add(statusLbl, BorderLayout.SOUTH);
            boardsContainer.add(card);
        }

        boardsContainer.revalidate();
        boardsContainer.repaint();
    }//buildWorkerBoards()

    //------------------------------Actions------------------------------

    private void startSolving(){
        if(coordinator != null){
            coordinator.stop();
        }

        currentN = (Integer) nSpinner.getValue();
        foundSolutions.clear();
        solutionListModel.clear();
        solutionPreviewBoard.resetBoard(currentN);

        buildWorkerBoards(currentN);

        int cores = Runtime.getRuntime().availableProcessors();
        int delay = delaySlider.getValue();

        nSpinner.setEnabled(false);
        startButton.setEnabled(false);
        pauseButton.setEnabled(true);
        pauseButton.setText("Pause");

        statusBarLabel.setText("Running " + currentN + " threads (max " + cores + " active via Semaphore)...");

        coordinator = new NQueenCoordinator(currentN, cores, delay, this);
        coordinator.start();
    }//startSolving()

    private void togglePause(){
        if(coordinator == null){
            return;
        }
        if(coordinator.isPaused()){
            coordinator.resume();
            pauseButton.setText("Pause");
            statusBarLabel.setText("Resumed | Solutions found: " + foundSolutions.size());
        }
        else{
            coordinator.pause();
            pauseButton.setText("Resume");
            statusBarLabel.setText("Paused | Solutions found: " + foundSolutions.size());
        }
    }//togglePause()

    private void resetSolver(){
        if(coordinator != null){
            coordinator.stop();
            coordinator = null;
        }

        currentN = (Integer) nSpinner.getValue();
        foundSolutions.clear();
        solutionListModel.clear();
        solutionPreviewBoard.resetBoard(currentN);
        buildWorkerBoards(currentN);

        nSpinner.setEnabled(true);
        startButton.setEnabled(true);
        pauseButton.setEnabled(false);
        pauseButton.setText("Pause");

        int cores = Runtime.getRuntime().availableProcessors();
        statusBarLabel.setText("Ready | Available CPU cores (Semaphore permits): " + cores);
    }//resetSolver()

    //------------------------------BoardListener------------------------------

    @Override
    public void onBoardUpdate(int workerId, CellState[][] cells, String status){
        SwingUtilities.invokeLater(() -> {
            if(workerBoards != null && workerId >= 0 && workerId < workerBoards.length){
                workerBoards[workerId].updateBoard(cells);
                workerStatusLabels[workerId].setText(status);
            }
        });
    }

    @Override
    public void onSolutionFound(int workerId, CellState[][] solution){
        SwingUtilities.invokeLater(() -> {
            foundSolutions.add(solution);
            int num = foundSolutions.size();
            solutionListModel.addElement("Solution #" + num + " (Thread " + (workerId + 1) + ")");
            if(num == 1){
                solutionList.setSelectedIndex(0);
                solutionPreviewBoard.updateBoard(solution);
            }
            statusBarLabel.setText("Searching... | Solutions found: " + num);
        });
    }

    @Override
    public void onAllFinished(int totalSolutions, long elapsedMs){
        SwingUtilities.invokeLater(() -> {
            nSpinner.setEnabled(true);
            startButton.setEnabled(true);
            pauseButton.setEnabled(false);
            pauseButton.setText("Pause");
            statusBarLabel.setText("Finished! Total solutions: " + totalSolutions + " | Time: " + elapsedMs + " ms");
        });
    }

}//class MainFrame

