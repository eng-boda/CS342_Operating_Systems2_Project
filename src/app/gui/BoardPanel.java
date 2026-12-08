package app.gui;

import app.model.CellState;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;

public class BoardPanel extends JPanel{
    private CellState[][] cells;

    private static final Color LIGHT_SQUARE = new Color(240, 217, 181);
    private static final Color DARK_SQUARE = new Color(181, 136, 99);
    private static final Color TRYING_COLOR = new Color(255, 220, 90);
    private static final Color QUEEN_COLOR = new Color(30, 30, 30);

    //------------------------------Constructor------------------------------

    public BoardPanel(int n, int preferredPixelSize){
        this.cells = createEmptyBoard(n);
        setPreferredSize(new Dimension(preferredPixelSize, preferredPixelSize));
    }//BoardPanel()

    private CellState[][] createEmptyBoard(int n){
        CellState[][] empty = new CellState[n][n];
        for(int r = 0; r < n; r++){
            for(int c = 0; c < n; c++){
                empty[r][c] = CellState.EMPTY;
            }
        }
        return empty;
    }

    public void updateBoard(CellState[][] newCells){
        this.cells = newCells;
        repaint();
    }

    public void resetBoard(int n){
        this.cells = createEmptyBoard(n);
        repaint();
    }

    //------------------------------paint------------------------------

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);

        if(cells == null || cells.length == 0){
            return;
        }

        int n = cells.length;
        int panelWidth = getWidth();
        int panelHeight = getHeight();
        int boardSize = Math.min(panelWidth, panelHeight);
        int cellSize = Math.max(1, boardSize / n);

        int offsetX = (panelWidth - cellSize * n) / 2;
        int offsetY = (panelHeight - cellSize * n) / 2;

        Font queenFont = new Font("SansSerif", Font.BOLD, Math.max(10, cellSize * 2 / 3));
        g.setFont(queenFont);
        FontMetrics fm = g.getFontMetrics();

        for(int r = 0; r < n; r++){
            for(int c = 0; c < n; c++){
                int x = offsetX + c * cellSize;
                int y = offsetY + r * cellSize;

                boolean isLight = (r + c) % 2 == 0;
                g.setColor(isLight ? LIGHT_SQUARE : DARK_SQUARE);
                g.fillRect(x, y, cellSize, cellSize);

                CellState state = cells[r][c];
                if(state == CellState.TRYING){
                    g.setColor(TRYING_COLOR);
                    g.fillRect(x + 2, y + 2, Math.max(1, cellSize - 4), Math.max(1, cellSize - 4));
                }
                else if(state == CellState.QUEEN){
                    g.setColor(QUEEN_COLOR);
                    String text = "Q";
                    int textX = x + (cellSize - fm.stringWidth(text)) / 2;
                    int textY = y + ((cellSize - fm.getHeight()) / 2) + fm.getAscent();
                    g.drawString(text, textX, textY);
                }

                g.setColor(Color.GRAY);
                g.drawRect(x, y, cellSize, cellSize);
            }
        }
    }//paintComponent()

}//class BoardPanel

