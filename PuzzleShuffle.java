package projects.PuzzleShuffle;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectInputStream;

import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JSeparator;
import javax.swing.Popup;
import javax.swing.PopupFactory;


public class PuzzleShuffle extends JFrame {

    // consts
    private final int WINDOW_WIDTH = 500;   // window height is scaled based on this width (via scaling of the puzzle image)
    private String CURRENT_PATH = System.getProperty("user.dir");
    private final String SAVED_PUZZLES_PATH = CURRENT_PATH + "/saved/";
    private final String DEFAULT__PUZZLE_IMG_PATH = CURRENT_PATH+ "/img/";
    private final String DEFAULT__PUZZLE_IMG_FILENAME = "Car.jpg";
    private final int GRID_SIZE_OPTIONS[] = { 2, 3, 4, 5, 6, 7, 8, 9 };
    
    private final JFileChooser fc = new JFileChooser();

    // settings
    private int WINDOW_HEIGHT = 400;  // scales based on the puzzle image's height (which is scaled based on the window width)
    private int NUM_OF_ROWS = 3, NUM_OF_COLS = 3;
    
    private String PUZZLE_IMG_PATH = DEFAULT__PUZZLE_IMG_PATH;
    private String PUZZLE_IMG_FILENAME = DEFAULT__PUZZLE_IMG_FILENAME;

    // JPanels
    private JPanel pnlRoot = new JPanel();
    private GameBoard pnlBoard;  // custom JPanel which implements serialization so we can save the game to disk

    // the menu
    private JMenuBar menuBar = new JMenuBar();
    private JMenu menuFile = new JMenu("File"); // save game | load game | quit
    private JMenu menuView = new JMenu("View"); // puzzle image | grid size | empty tile color
    private ButtonGroup grpPuzzleImgs = new ButtonGroup();
    private ButtonGroup grpGridCols = new ButtonGroup();
    private ButtonGroup grpGridRows = new ButtonGroup();
    private JMenuItem menuItem;
    private JRadioButtonMenuItem gridOptionMenuItem, puzzleImgMenuItem;
    private JMenuItem miSavedGame;  // will need to reference this menu item later

    // variable variables
    private List<String> puzzleImgFilenames = new ArrayList<String>();
    private BufferedImage puzzleImg;
    

    public PuzzleShuffle(boolean teacherMode) {
        super("Puzzle Shuffle");
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.setContentPane(pnlRoot);
        this.setJMenuBar(this.menuBar);
        this.setLocationRelativeTo(null);
        this.setResizable(false);
        buildMenu();
        buildWindowLayout(teacherMode);
        
        initGame();
        
        this.setVisible(true);
    }

    private void buildMenu() {
        getDefaultPuzzleNames();   // scan the images folder for image names to add to the menu

        // menu bar
        this.menuBar.add(this.menuFile);
        this.menuBar.add(this.menuView);

        // file menu items
        this.miSavedGame = new JMenuItem("Open Saved Game");  // TODO: Disable menu item if there is no saved data to load
        this.miSavedGame.setEnabled(hasSavedGame());  // disable menu item if there are no saved games
        this.miSavedGame.addActionListener(e -> loadGame());
        this.menuFile.add(this.miSavedGame);
        
        menuItem = new JMenuItem("Save Current Game");
        menuItem.addActionListener(e -> saveGame());
        this.menuFile.add(menuItem);
        this.menuFile.add(new JSeparator());
        menuItem = new JMenuItem("Quit");
        menuItem.addActionListener(e -> quitGame()); 
        this.menuFile.add(menuItem);

        // view menu items
        JMenu subMenu = new JMenu("Puzzle Image");
        this.menuView.add(subMenu);
        
        // view -> Puzzle Image
        for (String filename : this.puzzleImgFilenames) {
            String fname = filename;
            String puzzleName = fname.substring(0, fname.indexOf("."));
            puzzleImgMenuItem = new JRadioButtonMenuItem(puzzleName);
            if (fname.equals(PUZZLE_IMG_FILENAME)) {
                puzzleImgMenuItem.setSelected(true);
            }
            puzzleImgMenuItem.addActionListener(e -> puzzleImgOptionClickHandler(e));
            this.grpPuzzleImgs.add(puzzleImgMenuItem);
            subMenu.add(puzzleImgMenuItem);
        }
        // add an "other" option to list of puzzle images so user can select own image
        puzzleImgMenuItem = new JRadioButtonMenuItem("Other...");
        puzzleImgMenuItem.addActionListener(e -> puzzleImgOptionClickHandler(e));
        this.grpPuzzleImgs.add(puzzleImgMenuItem);
        subMenu.add(puzzleImgMenuItem);
        
        // view -> Grid Columns
        this.menuView.add(new JSeparator());
        subMenu = new JMenu("Grid Columns");
        this.menuView.add(subMenu);
        for (int i = 0; i < this.GRID_SIZE_OPTIONS.length; i++) {
            int size = this.GRID_SIZE_OPTIONS[i];
            gridOptionMenuItem = new JRadioButtonMenuItem("" + size);
            if (size == NUM_OF_COLS) {
                gridOptionMenuItem.setSelected(true);
            }
            gridOptionMenuItem.setName("Column Option"); // set name so we can use determine which property to change in the action listener
            gridOptionMenuItem.addActionListener(e -> gridSizeOptionClickHandler(e));
            this.grpGridCols.add(gridOptionMenuItem);
            subMenu.add(gridOptionMenuItem);
        }

        // view -> Grid Rows
        subMenu = new JMenu("Grid Rows");
        this.menuView.add(subMenu);
        for (int i = 0; i < this.GRID_SIZE_OPTIONS.length; i++) {
            int size = this.GRID_SIZE_OPTIONS[i];
            gridOptionMenuItem = new JRadioButtonMenuItem("" + size);
            if (size == NUM_OF_ROWS) {
                gridOptionMenuItem.setSelected(true);
            }
            gridOptionMenuItem.setName("Row Option"); 
            gridOptionMenuItem.addActionListener(e -> gridSizeOptionClickHandler(e));
            this.grpGridRows.add(gridOptionMenuItem);
            subMenu.add(gridOptionMenuItem);
        }

        // view -> Empty Tile Color...
        this.menuView.add(new JSeparator());
        menuItem = new JMenuItem("Empty Tile Color...");
        menuItem.addActionListener(e -> showColorPicker());
        this.menuView.add(menuItem);
    }

    private void buildWindowLayout(Boolean teacherMode) {
        this.pnlRoot.setLayout(new BoxLayout(this.pnlRoot, BoxLayout.PAGE_AXIS));
        this.pnlBoard = new GameBoard(teacherMode);
        this.pnlRoot.add(this.pnlBoard);

    }

    private void initGame() {
    // initializes the game based on the settings that we set prior to calling this method
    // gets called if the puzzle image changes or a saved game is loaded
        loadPuzzleImg();
        resetGameBoard();
        this.pack(); // use .pack() instead of .setSize() to let the layout manager dictate window size based on content
    }

    private void resetGameBoard() {
    // reset the board based on grid size settings.  it is put in a separate method so it can be
    // called if a grid size setting is changed without reloading the puzzle image
        this.pnlBoard.startGame(NUM_OF_COLS, NUM_OF_ROWS, this.puzzleImg);
    }

    private void loadPuzzleImg() {
    // attempts to read an image from disk, scale it based on WINDOW_WIDTH, and keep it for creating the tiles
        try {
            BufferedImage ogImg = ImageIO.read(
                new File(PUZZLE_IMG_PATH + PUZZLE_IMG_FILENAME)
            );

            // scale puzzle image based on window width
            int ogWidth = ogImg.getWidth();
            int ogHeight = ogImg.getHeight();
            this.WINDOW_HEIGHT = (int) ((double) ogHeight / ogWidth * WINDOW_WIDTH);
            this.puzzleImg = new BufferedImage( // create empty shell with scaled dimensions
                WINDOW_WIDTH, WINDOW_HEIGHT, BufferedImage.TYPE_INT_ARGB
            );
            var g = this.puzzleImg.createGraphics();
            // draw the original image to the shell with scaled proportions 
            g.drawImage(ogImg, 0, 0, WINDOW_WIDTH, WINDOW_HEIGHT, null);
            g.dispose();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "ERROR: " + e.getMessage());
        }
    }

    private void gridSizeOptionClickHandler(ActionEvent e) {
        JRadioButtonMenuItem tgt = (JRadioButtonMenuItem) e.getSource();
        String val = tgt.getText();
        String name = tgt.getName();
        if (name == "Column Option") {
            NUM_OF_COLS = Integer.parseInt(val);
            resetGameBoard();
        } else if (name == "Row Option") {
            NUM_OF_ROWS = Integer.parseInt(val);
            resetGameBoard();
        }
    }

    private void puzzleImgOptionClickHandler(ActionEvent e) {
        JRadioButtonMenuItem tgt = (JRadioButtonMenuItem) e.getSource();
        String val = tgt.getText();
        if (!val.equals("Other...")) {
            this.PUZZLE_IMG_PATH = this.DEFAULT__PUZZLE_IMG_PATH;
            this.PUZZLE_IMG_FILENAME = tgt.getText() + ".jpg"; // we're assuming this is a jpg... will need to refactor
            initGame();
        } else {
            int returnVal = this.fc.showOpenDialog(this);

            if (returnVal == JFileChooser.APPROVE_OPTION) {
                File file = fc.getSelectedFile();
                PUZZLE_IMG_FILENAME = file.getName();
                String path = file.getPath();
                PUZZLE_IMG_PATH = path.substring(0, path.indexOf(PUZZLE_IMG_FILENAME));
                initGame();
            }
        }
    }

    private void getDefaultPuzzleNames() {
    // reads the the default puzzle image directory for all the file names
        // https://stackoverflow.com/questions/1844688/how-to-read-all-files-in-a-folder-from-java
        File folder = new File(PUZZLE_IMG_PATH);
        File[] files = folder.listFiles();

        for (File file : files) {
            if (file.isFile()) {
                this.puzzleImgFilenames.add(file.getName());  // TODO: only grab compatible image files
            }
        }

    }

    private void quitGame() {
        String msg = "Do you wish to save your game?";
        String title = "Quit Game";
        
        int option = JOptionPane.showConfirmDialog(this, msg, title, JOptionPane.YES_NO_OPTION);
        if (option == JOptionPane.YES_OPTION) { saveGame(); }
        System.exit(0);

        
    }

    private void saveGame() {
        try {
            FileOutputStream saveFile = new FileOutputStream(SAVED_PUZZLES_PATH + "saved.dat");
            ObjectOutputStream saveObj = new ObjectOutputStream(saveFile);
            saveObj.writeObject(this.pnlBoard);
            saveObj.close();
            this.miSavedGame.setEnabled(true);
        } catch (Exception err) {
            err.printStackTrace();
        }
    }

    private void loadGame() {
        try {
            FileInputStream savedFile = new FileInputStream(SAVED_PUZZLES_PATH + "saved.dat");
            ObjectInputStream savedObj = new ObjectInputStream(savedFile);
            GameBoard gb = (GameBoard) savedObj.readObject();

            this.pnlBoard = gb;
            savedObj.close();
            this.pnlRoot.removeAll();
            this.pnlRoot.add(this.pnlBoard);
            this.pnlRoot.revalidate();
            this.pnlRoot.repaint();
            this.pnlBoard.loadGame();
            this.pack();

        } catch (Exception err) {
            err.printStackTrace();
        }
    }

    private boolean hasSavedGame() {
    // checks if there is a saved game already
        File folder = new File(SAVED_PUZZLES_PATH);
        File[] files = folder.listFiles(new FilenameFilter() {
            public boolean accept(File dir, String name) {
                return name.toLowerCase().endsWith(".dat");  // ensure we check only for files that end with .dat
            }
        });
        
        return (files.length > 0 && files != null);
    }

    private void showColorPicker() {
    // displays popup where user can change the color of the empty tile
    // save "recent colors" from the color chooser on popup close
        Color ogColor = this.pnlBoard.getEmptyTileColor();
        JColorChooser cc = new JColorChooser(ogColor);
        JPanel pnlParent = new JPanel(new BorderLayout());
        JButton btnOk = new JButton("Ok");
        JButton btnCancel = new JButton("Cancel");
        JPanel pnlFooter = new JPanel(new FlowLayout());
        PopupFactory pf = PopupFactory.getSharedInstance();
        Popup cpPopup = pf.getPopup(this, pnlParent, 20, 20);
        
        pnlParent.add(cc, BorderLayout.CENTER);
        pnlFooter.add(btnCancel);
        pnlFooter.add(btnOk);
        pnlParent.add(pnlFooter, BorderLayout.SOUTH);

        cc.getSelectionModel().addChangeListener(e -> {
            // change the empty tile color every time the user clicks on a color
            // so that they can preview the color
            pnlBoard.setEmptyTileColor(cc.getColor());
        });

        btnCancel.addActionListener(e -> {
            // since we cancel, revert back to the original color
            pnlBoard.setEmptyTileColor(ogColor);
            cpPopup.hide();
        });

         // just close the popup since we already changed the color in the change listener
        btnOk.addActionListener(e -> { cpPopup.hide(); });

        cpPopup.show();

    }
}

