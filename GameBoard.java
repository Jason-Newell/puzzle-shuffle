package projects.PuzzleShuffle;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.awt.image.CropImageFilter;
import java.awt.image.FilteredImageSource;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;


/* A seperate class for the game board so that it can be saved to disk */
public class GameBoard extends JPanel {

    // consts
    private final EmptyBorder HEADER_PADDING = new EmptyBorder(10, 10, 10, 10);
    private static final long serialVersionUID = 1L;

    // settings
    private int NUM_OF_ROWS = 3, NUM_OF_COLS = 3;

    // JPanels
    private JPanel pnlBoard = new JPanel();
    private JPanel pnlHeader = new JPanel();
    private JLayeredPane lpBoardRoot = new JLayeredPane();

    // misc components
    private JButton btnResetGame = new JButton("Reset Game");
    private JButton btnShowSolution = new JButton("Show Solution");
    private JButton btnWinGame = new JButton("Win Game");  // is only shown if "Teacher Mode" is enabledq
    private JLabel lblMovesLabel = new JLabel("Moves: ");
    private JComponent bxHorizontalFiller = 
        (JComponent) Box.createHorizontalGlue(); // used to create filler space between components on a horizontal axis

    // games tiles
    private List<PuzzleTile> lstTiles = new ArrayList<PuzzleTile>();
    private List<PuzzleTile> lstSolution = new ArrayList<PuzzleTile>();

    // misc
    private int movesCount = 0;
    private int emptyTileIndex = 0;
    private WITAAImageComponent solution = null, snippet; // snippet will be used to expose the solution when the game is won
    private Timer solutionFadeTimer;                     
    private Color emptyTileBgColor = Color.LIGHT_GRAY;

    public GameBoard(Boolean teacherMode) {
        super();

        this.setLayout(new BoxLayout(this, BoxLayout.PAGE_AXIS));
        this.add(this.pnlHeader);
        this.add(this.lpBoardRoot);

        this.pnlHeader.setLayout(new BoxLayout(this.pnlHeader, BoxLayout.LINE_AXIS));
        this.pnlHeader.setBorder(HEADER_PADDING);
        this.pnlHeader.add(this.lblMovesLabel);
        this.pnlHeader.add(this.bxHorizontalFiller);
        this.pnlHeader.add(this.btnResetGame);
        this.pnlHeader.add(this.btnShowSolution);
        this.pnlHeader.add(this.btnWinGame);
        this.btnWinGame.setVisible(teacherMode);  // only show the "Win Game" button if teacher mode is enabled

        this.lpBoardRoot.add(this.pnlBoard, 150); // z-index = 150 (above the solution but below the snippet)
    }

    public void startGame(int cols, int rows, BufferedImage img) {
    // These are the settings/components that rely on information from the PuzzleShuffle class
    // Since their source info could change (based on menu selections from the JFrame), they are grouped together here
        this.NUM_OF_COLS = cols;
        this.NUM_OF_ROWS = rows;

        if (this.solution != null) {
            this.lpBoardRoot.remove(this.solution);  // remove solution component if it already exists
        }
        this.solution = new WITAAImageComponent(img);
        this.solution.setSize(img.getWidth(), img.getHeight());
        this.solution.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        this.lpBoardRoot.add(this.solution, JLayeredPane.DEFAULT_LAYER); // z-index 0 (we want it on the bottom of the stack)
        resetGame();
    }

    private void resetGame() {
    // These are the settings/components that may change internally (within this class)
        // reinit layered pane based on solution image
        int imgWidth = this.solution.getImage().getWidth();
        int imgHeight = this.solution.getImage().getHeight();

        // since a layered pane doesn't have a layout manager, we have to manually place it's components
        this.lpBoardRoot.setPreferredSize(new Dimension(imgWidth, imgHeight));
        this.pnlBoard.setBounds(0, 0, imgWidth, imgHeight);
        this.pnlBoard.setLocation(0, 0);
        this.solution.setLocation(0, 0);

        // make sure the tile board has the correct layout
        this.pnlBoard.setLayout(new GridLayout(NUM_OF_ROWS, NUM_OF_COLS));
      
        // reinit tiles/solution arrays. reset move counter and moves label
        this.lstTiles = new ArrayList<PuzzleTile>();
        this.lstSolution = new ArrayList<PuzzleTile>();
        this.movesCount = 0;
        this.lblMovesLabel.setText("Moves: " + this.movesCount);
        this.btnShowSolution.setEnabled(true);
        this.btnWinGame.setEnabled(true);

        createTiles();
        addActionListeners();

        // haven't quite figured out why yet, but the tile board must be hidden then set back to visible
        // or else it won't show when the reset button is clicked if no moves were made between resets
        this.pnlBoard.setVisible(false);
        this.pnlBoard.setVisible(true);
    }

    public void loadGame() { addActionListeners(); } // used by the PuzzleShuffle class after a saved game is loaded

    private void refreshBoard() {
    // Refreshes the tile positions based on the PuzzleTile List
        int i = 0;

        this.pnlBoard.removeAll();
        for (var tile : this.lstTiles) {
            updateTileLocation(i, tile);
            if (tile.isEmpty) {
                this.emptyTileIndex = i;
            }
            this.pnlBoard.add(tile);
            i++;

        }
        this.pnlBoard.repaint();
    }

    private void createTiles() {
    // Creates a List of PuzzleTiles based on the number of rows and columns set by the user
        int totalTiles = NUM_OF_COLS * NUM_OF_ROWS;
        for (int i = 0; i < totalTiles; i++) {
            PuzzleTile tile = new PuzzleTile(i % NUM_OF_COLS, i / NUM_OF_COLS);

            if (i != totalTiles - 1) {
                tile.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
                tile.setIcon(new ImageIcon(createTileBg(tile)));
            } else {
                tile.setBorder(BorderFactory.createLoweredBevelBorder());  // my attempt to make the empty tile stand out more
                tile.setOpaque(true);
                tile.setBackground(emptyTileBgColor);
                tile.isEmpty = true;
            }
            this.lstTiles.add(tile);
        }

        this.lstSolution = List.copyOf(this.lstTiles);
        shuffleTiles();
    }

    private void addActionListeners() {
    // attaches action listeners to various components. comes in handy when a saved game is loaded
    // since the ActionListeners aren't serialized. doesn't add a listener if one already exists

        // puzzle tiles
        for (PuzzleTile tile : this.lstTiles) {
            if (tile.getActionListeners().length == 0) {
                tile.addActionListener(e -> tileClickHandler(e));
            }
        }
        // buttons
        if (this.btnResetGame.getActionListeners().length  == 0) {
            this.btnResetGame.addActionListener(e -> buttonClickHandler(e));
        }
        if (this.btnShowSolution.getActionListeners().length  == 0) {
            this.btnShowSolution.addActionListener(e -> buttonClickHandler(e));
        }
        if (this.btnWinGame.getActionListeners().length == 0) {
            this.btnWinGame.addActionListener(e -> buttonClickHandler(e));
        }
    }

    private Image createTileBg(PuzzleTile tile) {
    // Uses CropImageFilter to get a snippet of the puzzle image based on the position of the tile
        int row = tile.getRow();
        int col = tile.getCol();
        int imgWidth = this.solution.getImage().getWidth();
        int imgHeight = this.solution.getImage().getHeight();

        return createImage(new FilteredImageSource(
                this.solution.getImage().getSource(),
                new CropImageFilter(
                        col * imgWidth / NUM_OF_COLS,
                        row * imgHeight / NUM_OF_ROWS,
                        imgWidth / NUM_OF_COLS,
                        imgHeight / NUM_OF_ROWS)));
    }

    private void updateTileLocation(int idx, PuzzleTile tile) {
    // updates the PuzzleTile instance with it's location.  This makes it a bit
    // easier to check if it's next to the empty tile 
        tile.setCol(idx % NUM_OF_COLS);
        tile.setRow(idx / NUM_OF_COLS);
    }

    private void shuffleTiles() {
        Collections.shuffle(this.lstTiles);
        refreshBoard();

    }

    public Color getEmptyTileColor() {
    // used by the PuzzleShuffle class to get the empty tile's background color
        return this.emptyTileBgColor;
    }

    public void setEmptyTileColor(Color tileClr) {
    // used by the PuzzleShuffle class to set the empty tile's background color based on player's choice
        PuzzleTile empty = lstTiles.get(this.emptyTileIndex);
        empty.setBackground(tileClr);
        this.emptyTileBgColor = tileClr;
    }

    private void tileClickHandler(ActionEvent e) {
    // performs actions when a tile is clicked
        PuzzleTile tile = (PuzzleTile) e.getSource();
        PuzzleTile emptyTile = this.lstTiles.get(this.emptyTileIndex);  // get the empty tile so we can compare it's location to the clicked tile
        int tileIdx = this.lstTiles.indexOf(tile);
        int tileCol = tile.getCol();
        int tileRow = tile.getRow();
        int emptyCol = emptyTile.getCol();
        int emptyRow = emptyTile.getRow();

        
        if ((tileCol == emptyCol && Math.abs(tileRow - emptyRow) == 1) ||
                (tileRow == emptyRow && Math.abs(tileCol - emptyCol) == 1)) {
            Collections.swap(this.lstTiles, tileIdx, this.emptyTileIndex);
            this.movesCount++;
            this.lblMovesLabel.setText("Moves: " + this.movesCount);
            animateTileSwap(tile, emptyTile);
            if (this.lstTiles.equals(this.lstSolution)) { gameOver(); }
        }
    }

    private void animateTileSwap(PuzzleTile tile, PuzzleTile emptyTile) {
    // adds animatation to the tile moving to the empty spot.  all made possible by my custom image commponent!
        Point tp = tile.getLocation();
        int tw = tile.getWidth();
        int th = tile.getHeight();
        WITAAImageComponent tilePic = createSnippet(tile);
        tilePic.setSize(tw, th);
        Point ep = emptyTile.getLocation();
        int ew = emptyTile.getWidth();
        int eh = emptyTile.getHeight();
        WITAAImageComponent emptyPic = createSnippet(emptyTile);
        emptyPic.setSize(ew, eh);
        this.lpBoardRoot.add(emptyPic, JLayeredPane.POPUP_LAYER);
        emptyPic.setLocation(ep);
        emptyPic.setVisible(true);
        this.lpBoardRoot.add(tilePic, JLayeredPane.DRAG_LAYER);
        tilePic.setLocation(tp);
        Boolean sameRow = tile.getRow() == emptyTile.getRow();
        
        refreshBoard();  // refresh the board while the faux tiles are on top so when the tile moves,
                         // the actual empty will appear underneath
        
        Timer flashSolution = new Timer(1, new ActionListener() {
            int speed  = 1;  // who would of thought that a speed of 1 pixel per 1ms would be the ideal ratio for a smooth transition?
            @Override
            public void actionPerformed(ActionEvent e) { 
                int x = tilePic.getX();
                int y = tilePic.getY();

                if (x == emptyPic.getX() && y == emptyPic.getY()) {
                    ((Timer) e.getSource()).stop();
                    System.out.println("Timer stopped"); // just making sure it stops
                    lpBoardRoot.remove(emptyPic);
                    lpBoardRoot.remove(tilePic);
                }

                if (sameRow) {
                    if (emptyPic.getX() > x) { 
                        tilePic.setLocation(x + speed, y);
                    } else {
                        tilePic.setLocation(x - speed, y);
                    }
                } else {
                    if (emptyPic.getY() > y) {
                        tilePic.setLocation(x, y + speed);
                    } else {
                        tilePic.setLocation(x, y - speed);
                    }
                }
                
            }
            
        });

        flashSolution.setRepeats(true);
        flashSolution.setInitialDelay(0);
        flashSolution.start();
    }

    private void buttonClickHandler(ActionEvent e) {
        JButton tgt = (JButton) e.getSource();
        switch (tgt.getText()) {
            case "Reset Game":
                resetGame();
                break;
            case "Show Solution":
                showSolutionPnl(1000);
                break;
            case "Win Game":
                gameOver();
                break;
        }
    }

    public void gameOver() {
        int w = pnlBoard.getWidth();
        int h = pnlBoard.getHeight();
        this.btnWinGame.setEnabled(false);
        this.snippet = createSnippet(this.pnlBoard);
        this.btnShowSolution.setEnabled(false);
        this.lpBoardRoot.add(this.snippet, JLayeredPane.POPUP_LAYER); // z-index = 300
        this.snippet.setSize(w, h);
        this.snippet.setLocation(0, 0);    // cover the tile board with our snippet
        this.snippet.setVisible(true);
        this.pnlBoard.setVisible(false); // hide the tile board so when we fade the snippet out, the solution image is exposed                            
        fadeInSolution();
        this.solutionFadeTimer.start();
    }

    private WITAAImageComponent createSnippet(JComponent component) {
    // creates a image snapshot of a given component 
        int w = component.getWidth();
        int h = component.getHeight();
        
        BufferedImage shellImg = new BufferedImage(  // prepare a shell the same dimensions as the component
            w, h, 
            BufferedImage.TYPE_INT_ARGB
        ); 
        Graphics2D g2 = shellImg.createGraphics();

        component.paintAll(g2); // paint the component into the shell
        g2.dispose();

        // use our snazy custom component to create a Image Component so that we can fade out and expose the solution
        return new WITAAImageComponent(shellImg); 
    }                                           

    private void showSolutionPnl(int delay) {
        this.btnShowSolution.setEnabled(false);
        this.pnlBoard.setVisible(false);
        
        // I find this solution of creating a delay clunkly, but all my attempts using Thread.sleep() or wait() were unsuccsessful
        Timer flashSolution = new Timer(0, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { hideSolutionPnl(); }
            
        });
        flashSolution.setRepeats(false);
        flashSolution.setInitialDelay(1000);
        flashSolution.start();
    }   

    private void hideSolutionPnl() {
        this.pnlBoard.setVisible(true);
        this.btnShowSolution.setEnabled(true);
    }

    private void fadeInSolution() {
    // set a timer to decrease the opacity of the faux tile board (the snippet) until it reaches 0
        this.solutionFadeTimer = new Timer(25, new ActionListener() {
            float alpha = 1f;

            @Override
            public void actionPerformed(ActionEvent e) {
                alpha = alpha - .010f;
                snippet.setOpacity(alpha);
                solution.setOpacity(1f - alpha);
                if (snippet.getOpacity() == 0f && solution.getOpacity() == 1f) {
                    ((Timer) e.getSource()).stop();
                    System.out.println("Timer stopped"); // just making sure it stops
                    JOptionPane.showMessageDialog(null, "You win!");
                }
            }
        });

        this.solutionFadeTimer.setInitialDelay(0);
        this.solutionFadeTimer.setRepeats(true);
    }
}

class PuzzleTile extends JButton {
    // relies on java.awt.event.MouseAdapter, ...MouseEvent
    private Color onEnterBorderColor;
    private int tileRow, tileCol;

    boolean isEmpty = false;

    public PuzzleTile(int tileCol, int tileRow) {
        this.tileCol = tileCol;
        this.tileRow = tileRow;

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                JButton tgt = (JButton) e.getSource();
                if (!isEmpty) {
                    onEnterBorderColor = ((LineBorder) tgt.getBorder()).getLineColor();
                    setBorder(BorderFactory.createLineBorder(Color.YELLOW));
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!isEmpty) {
                    setBorder(BorderFactory.createLineBorder(onEnterBorderColor));
                }
            }
        });

    }

    public int getRow() {
        return this.tileRow;
    }

    public void setRow(int row) {
        this.tileRow = row;
    }

    public int getCol() {
        return this.tileCol;
    }

    public void setCol(int col) {
        this.tileCol = col;
    }
}

