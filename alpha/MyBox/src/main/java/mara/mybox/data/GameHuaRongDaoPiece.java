package mara.mybox.data;

import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import static mara.mybox.data.GameHuaRongDaoLayout.COL;
import static mara.mybox.data.GameHuaRongDaoLayout.ROW;
import mara.mybox.value.Languages;
import static mara.mybox.value.Languages.message;

/**
 * @Author Mara
 * @CreateDate 2026-11-25
 * @License Apache License Version 2.0
 *
 * Assisted by DouBao
 */
public class GameHuaRongDaoPiece {

    public static final double PIECE_GAP = 6.0, BOARD_INSET = 8.0;
    public static final int MIN_CELL = 32, MAX_CELL = 240, DEFAULT_CELL = 100;

    final private String name;
    final private int id;
    final private Color defaultColor;
    private StackPane pane;
    private Rectangle rect;
    private Text label;
    private Color color;
    private int height, width, initRow, initCol, currentRow = -1, currentCol = -1, cellSize;

    public GameHuaRongDaoPiece(int id, String name, int width, int height, Color color) {
        this.id = id;
        this.name = name;
        this.width = width;
        this.height = height;
        this.defaultColor = color;
    }

    public final GameHuaRongDaoPiece setCellSize(int size) {
        if (width < 1 || height < 1) {
            return null;
        }
        if (rect == null) {
            rect = new Rectangle(width, height);
            rect.setStrokeWidth(2);
            rect.setFill(color);
        }
        if (color == null) {
            color = defaultColor;
        }
        if (label == null) {
            label = new Text(name);
            label.setFill(Color.WHITE);
        }

        if (pane == null) {
            pane = new StackPane(rect, label);
        }

        if (currentCol < 0) {
            currentCol = initCol;
        }
        if (currentRow < 0) {
            currentRow = initRow;
        }

        cellSize = fixSize(size);
        double stackW = width * cellSize;
        double stackH = height * cellSize;
        double rectW = stackW - PIECE_GAP;
        double rectH = stackH - PIECE_GAP;

        rect.setWidth(rectW);
        rect.setHeight(rectH);

        double fontSize;
        if (Languages.isChinese()) {
            fontSize = Math.max(14, cellSize * 0.22);
        } else {
            fontSize = Math.max(4, cellSize * 0.12);
        }
        label.setFont(Font.font(fontSize));

        pane.setPrefSize(stackW, stackH);
        pane.setLayoutX(currentCol * cellSize + BOARD_INSET);
        pane.setLayoutY(currentRow * cellSize + BOARD_INSET);

        return this;
    }

    public GameHuaRongDaoPiece setColor(Color color) {
        this.color = color;
        if (rect != null) {
            rect.setFill(color);
        }
        return this;
    }

    public GameHuaRongDaoPiece copy(boolean init) {
        GameHuaRongDaoPiece np = new GameHuaRongDaoPiece(id, name, width, height, defaultColor)
                .setColor(color).setInitRow(initRow).setInitCol(initCol);
        if (init) {
            np.setCurrentCol(initCol);
            np.setCurrentRow(initRow);
        } else {
            np.setCurrentCol(currentCol);
            np.setCurrentRow(currentRow);
        }
        return np;
    }

    public GameHuaRongDaoPiece currentStatus() {
        GameHuaRongDaoPiece np = copy(false);
        if (currentCol >= 0) {
            np.setInitCol(currentCol);
        }
        if (currentRow >= 0) {
            np.setInitRow(currentRow);
        }
        return np;
    }

    public GameHuaRongDaoPiece reset() {
        currentRow = initRow;
        currentCol = initCol;
        snapToGrid();
        return this;
    }

    public void setSelected(boolean selected) {
        if (rect == null) {
            return;
        }
        rect.setStroke(selected ? Color.YELLOW : Color.BLACK);
        rect.setStrokeWidth(selected ? 4 : 2);
    }

    public void moveTo(int newRow, int newCol) {
        currentRow = newRow;
        currentCol = newCol;
        snapToGrid();
    }

    public void snapToGrid() {
        if (pane == null) {
            return;
        }
        pane.setLayoutX(currentCol * cellSize + BOARD_INSET);
        pane.setLayoutY(currentRow * cellSize + BOARD_INSET);
    }

    public GameHuaRongDaoStep stepRecord(int step, int hand, int toRow, int toCol) {
        GameHuaRongDaoStep record = new GameHuaRongDaoStep()
                .setPieceId(id).setName(name)
                .setStepNumber(step).setHandNumber(hand)
                .setFromRow(currentRow).setFromCol(currentCol)
                .setToRow(toRow).setToCol(toCol)
                .setFrom(currentRow + "," + currentCol)
                .setTo(toRow + "," + toCol)
                .setDirection(directionText(toRow - currentRow, toCol - currentCol));
        return record;
    }

    @Override
    public String toString() {
        return name;
    }

    public boolean isOutOfBoard() {
        return isOutOfBoard(width, height, currentRow, currentCol);
    }

    /*
        static
     */
    public static GameHuaRongDaoPiece[] defaultPieces() {
        GameHuaRongDaoPiece[] pieces = new GameHuaRongDaoPiece[10];
        pieces[0] = new GameHuaRongDaoPiece(0, message("CaoCao"), 2, 2, Color.web("#C32136"));
        pieces[1] = new GameHuaRongDaoPiece(1, message("GuanYu"), 2, 1, Color.web("#0D3928"));
        pieces[2] = new GameHuaRongDaoPiece(2, message("ZhangFei"), 1, 2, Color.BLACK);
        pieces[3] = new GameHuaRongDaoPiece(3, message("ZhaoYun"), 1, 2, Color.web("#003472"));
        pieces[4] = new GameHuaRongDaoPiece(4, message("MaChao"), 1, 2, Color.web("#8B008B"));
        pieces[5] = new GameHuaRongDaoPiece(5, message("HuangZhong"), 1, 2, Color.web("#622A1D"));
        pieces[6] = new GameHuaRongDaoPiece(6, message("SoldierJia"), 1, 1, Color.web("#4C8DAE"));
        pieces[7] = new GameHuaRongDaoPiece(7, message("SoldierYi"), 1, 1, Color.web("#4C8DAE"));
        pieces[8] = new GameHuaRongDaoPiece(8, message("SoldierBing"), 1, 1, Color.web("#4C8DAE"));
        pieces[9] = new GameHuaRongDaoPiece(9, message("SoldierDing"), 1, 1, Color.web("#4C8DAE"));
        return pieces;
    }

    public static int fixSize(int cellSize) {
        return Math.clamp(cellSize, MIN_CELL, MAX_CELL);
    }

    public static String directionText(int dr, int dc) {
        if (dr == -1) {
            return message("MoveUp");
        }
        if (dr == 1) {
            return message("MoveDown");
        }
        if (dc == -1) {
            return message("MoveLeft");
        }
        if (dc == 1) {
            return message("MoveRight");
        }
        return message("Unknown");
    }

    public static boolean isOverlap(GameHuaRongDaoPiece piece1, GameHuaRongDaoPiece piece2) {
        if (piece1 == null || piece2 == null) {
            return false;
        }
        return isOverlap(piece1.getWidth(), piece1.getHeight(), piece1.getCurrentRow(), piece1.getCurrentCol(),
                piece2.getWidth(), piece2.getHeight(), piece2.getCurrentRow(), piece2.getCurrentCol());
    }

    public static boolean isOverlap(int w1, int h1, int r1, int c1, int w2, int h2, int r2, int c2) {
        return r1 + h1 > r2 && r2 + h2 > r1 && c1 + w1 > c2 && c2 + w2 > c1;
    }

    public static boolean isOutOfBoard(GameHuaRongDaoPiece p) {
        return isOutOfBoard(p.getWidth(), p.getHeight(), p.getCurrentRow(), p.getCurrentCol());
    }

    public static boolean isOutOfBoard(int w, int h, int r, int c) {
        return r < 0 || c < 0 || r + h > ROW || c + w > COL;
    }

    /*
        get/set
     */
    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public int getHeight() {
        return height;
    }

    public GameHuaRongDaoPiece setHeight(int height) {
        this.height = height;
        return this;
    }

    public int getWidth() {
        return width;
    }

    public GameHuaRongDaoPiece setWidth(int width) {
        this.width = width;
        return this;
    }

    public StackPane getPane() {
        return pane;
    }

    public Rectangle getRect() {
        return rect;
    }

    public Text getLabel() {
        return label;
    }

    public Color getColor() {
        return color;
    }

    public Color getDefaultColor() {
        return defaultColor;
    }

    public int getCellSize() {
        return cellSize;
    }

    public int getInitRow() {
        return initRow;
    }

    public GameHuaRongDaoPiece setInitRow(int initRow) {
        this.initRow = initRow;
        return this;
    }

    public int getInitCol() {
        return initCol;
    }

    public GameHuaRongDaoPiece setInitCol(int initCol) {
        this.initCol = initCol;
        return this;
    }

    public int getCurrentRow() {
        return currentRow;
    }

    public GameHuaRongDaoPiece setCurrentRow(int currentRow) {
        this.currentRow = currentRow;
        return this;
    }

    public int getCurrentCol() {
        return currentCol;
    }

    public GameHuaRongDaoPiece setCurrentCol(int currentCol) {
        this.currentCol = currentCol;
        return this;
    }

}
