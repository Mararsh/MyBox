package mara.mybox.controller;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javafx.animation.TranslateTransition;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.ComboBox;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Transform;
import javafx.util.Callback;
import javafx.util.Duration;
import mara.mybox.data.GameHuaRongDaoLayout;
import static mara.mybox.data.GameHuaRongDaoLayout.CLASSIC;
import static mara.mybox.data.GameHuaRongDaoLayout.COL;
import static mara.mybox.data.GameHuaRongDaoLayout.NO_SOLUTION;
import static mara.mybox.data.GameHuaRongDaoLayout.ROW;
import mara.mybox.data.GameHuaRongDaoPiece;
import static mara.mybox.data.GameHuaRongDaoPiece.BOARD_INSET;
import static mara.mybox.data.GameHuaRongDaoPiece.isOutOfBoard;
import static mara.mybox.data.GameHuaRongDaoPiece.isOverlap;
import mara.mybox.data.GameHuaRongDaoStep;
import mara.mybox.dev.MyBoxLog;
import mara.mybox.fxml.FxSingletonTask;
import mara.mybox.fxml.FxTask;
import mara.mybox.fxml.NodeTools;
import mara.mybox.fxml.PopTools;
import mara.mybox.fxml.image.FxColorTools;
import mara.mybox.tools.FileTmpTools;
import static mara.mybox.value.Languages.message;
import mara.mybox.value.UserConfig;

/**
 * @Author Mara
 * @CreateDate 2026-11-22
 * @License Apache License Version 2.0
 *
 * Assisted by DouBao
 */
public class GameHuaRongDaoController extends BaseGameController {

    protected GameHuaRongDaoLayout layout;
    protected GameHuaRongDaoPiece[] pieces;
    protected int cellSize, stepCount, handCount;
    private GameHuaRongDaoPiece selectedPiece;
    private boolean isDragging;
    private double dragStartX, dragStartY;
    private int originR, originC, targetR, targetC;
    private String lastName;
    protected ObservableList<GameHuaRongDaoStep> stepRecords;

    @FXML
    protected StackPane stackPane;
    @FXML
    protected TableView<GameHuaRongDaoLayout> classicTableView, customizedTableView;
    @FXML
    protected TableColumn<GameHuaRongDaoLayout, Integer> classicIdColumn, customIdColumn;
    @FXML
    protected TableColumn<GameHuaRongDaoLayout, String> classicNameColumn, customNameColumn;
    @FXML
    protected TableColumn<GameHuaRongDaoLayout, Integer> classsicStepsColumn, customStepColumn;
    @FXML
    protected TableView<GameHuaRongDaoStep> stepsTableView;
    @FXML
    protected TableColumn<GameHuaRongDaoStep, Integer> stepColumn, handColumn;
    @FXML
    protected TableColumn<GameHuaRongDaoStep, String> nameColumn, directionColumn, fromColumn, toColumn;
    @FXML
    protected ComboBox<String> sizeSelector;
    @FXML
    protected ControlColorSet caoCaoColorController, guanYuColorController, zhangFeiColorController,
            zhaoYunColorController, maChaoColorController, huangZhongColorController, soldierColorController;

    public GameHuaRongDaoController() {
        baseTitle = message("GameHuaRongDao");
        TipsLabelKey = "GameHuaRongDaoTips";
    }

    /*
        init
     */
    @Override
    public void initControls() {
        try {
            super.initControls();
            initSize();
            initColors();
            initSound();
            initSteps();
            initClassicLayouts();
            initCustomzedLayouts();

        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    class StepsCell<GameHuaRongDaoLayout> extends TableCell<GameHuaRongDaoLayout, Integer>
            implements
            Callback<TableColumn<GameHuaRongDaoLayout, Integer>, TableCell<GameHuaRongDaoLayout, Integer>> {

        @Override
        public TableCell<GameHuaRongDaoLayout, Integer> call(TableColumn<GameHuaRongDaoLayout, Integer> param) {

            TableCell<GameHuaRongDaoLayout, Integer> cell = new TableCell<GameHuaRongDaoLayout, Integer>() {
                @Override
                public void updateItem(Integer item, boolean empty) {
                    super.updateItem(item, empty);
                    setGraphic(null);
                    setStyle(null);
                    setText(null);
                    if (empty || item == null) {
                        return;
                    }
                    if (item == NO_SOLUTION) {
                        setText(message("NoSolution"));
                    } else if (item > 0) {
                        setText(item + "");
                    } else {
                        setText("");
                    }
                }
            };
            return cell;
        }
    }

    protected void initClassicLayouts() {
        try {
            if (classicTableView == null) {
                return;
            }

            classicIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
            classicNameColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
            classsicStepsColumn.setCellValueFactory(new PropertyValueFactory<>("steps"));

            classsicStepsColumn.setCellFactory(new StepsCell());

            classicTableView.getItems().clear();

            classicTableView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
            classicTableView.getSelectionModel().selectedItemProperty().addListener(new ChangeListener() {
                @Override
                public void changed(ObservableValue ov, Object t, Object t1) {
                    GameHuaRongDaoLayout selected = classicTableView.getSelectionModel().getSelectedItem();
                    if (selected == null) {
                        return;
                    }
                    UserConfig.setInt(baseName + "LayoutIndex", classicTableView.getItems().indexOf(selected));
                    customizedTableView.getSelectionModel().clearSelection();
                    layout = selected;
                    pieces = layout.getPieces();
                    resetGame();
                }
            });

        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    protected void initCustomzedLayouts() {
        try {
            if (customizedTableView == null) {
                return;
            }
            customIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
            customNameColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
            customStepColumn.setCellValueFactory(new PropertyValueFactory<>("steps"));

            customStepColumn.setCellFactory(new StepsCell());

            customizedTableView.getItems().clear();

            customizedTableView.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
            customizedTableView.getSelectionModel().selectedItemProperty().addListener(new ChangeListener() {
                @Override
                public void changed(ObservableValue ov, Object t, Object t1) {
                    GameHuaRongDaoLayout selected = customizedTableView.getSelectionModel().getSelectedItem();
                    if (selected == null) {
                        deleteButton.setDisable(true);
                        editButton.setDisable(true);
                        return;
                    }
                    UserConfig.setInt(baseName + "LayoutIndex", customizedTableView.getItems().indexOf(selected) + CLASSIC);
                    classicTableView.getSelectionModel().clearSelection();
                    layout = selected;
                    pieces = layout.getPieces();
                    resetGame();
                    deleteButton.setDisable(false);
                    editButton.setDisable(false);
                }
            });

        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    protected void initSteps() {
        try {
            if (stepsTableView == null) {
                return;
            }
            stepsTableView.setOnMouseClicked(new EventHandler<MouseEvent>() {
                @Override
                public void handle(MouseEvent event) {
                    if (event.getClickCount() < 2) {
                        return;
                    }
                    jumpTo(stepsTableView.getSelectionModel().getSelectedIndex());
                }
            });

            stepColumn.setCellValueFactory(new PropertyValueFactory<>("stepNumber"));
            handColumn.setCellValueFactory(new PropertyValueFactory<>("handNumber"));
            nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
            directionColumn.setCellValueFactory(new PropertyValueFactory<>("direction"));
            fromColumn.setCellValueFactory(new PropertyValueFactory<>("from"));
            toColumn.setCellValueFactory(new PropertyValueFactory<>("to"));

            nameColumn.setCellFactory(new Callback<TableColumn<GameHuaRongDaoStep, String>, TableCell<GameHuaRongDaoStep, String>>() {
                @Override
                public TableCell<GameHuaRongDaoStep, String> call(TableColumn<GameHuaRongDaoStep, String> param) {
                    TableCell<GameHuaRongDaoStep, String> cell = new TableCell<GameHuaRongDaoStep, String>() {
                        @Override
                        public void updateItem(String item, boolean empty) {
                            super.updateItem(item, empty);
                            setGraphic(null);
                            setStyle(null);
                            setText(item);
                            if (empty || item == null) {
                                return;
                            }
                            try {
                                Color color = pieces[stepRecords.get(getIndex()).getPieceId()].getColor();
                                setStyle("-fx-text-fill: " + FxColorTools.color2rgb(color) + ";  -fx-font-weight: bolder;");
                            } catch (Exception e) {
                            }
                        }
                    };
                    return cell;
                }
            });

            stepRecords = FXCollections.observableArrayList();
            stepsTableView.setItems(stepRecords);

        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    protected void initSize() {
        try {
            if (sizeSelector == null) {
                return;
            }
            cellSize = UserConfig.getInt(baseName + "CellSize", GameHuaRongDaoPiece.DEFAULT_CELL);
            cellSize = GameHuaRongDaoPiece.fixSize(cellSize);

            sizeSelector.getItems().addAll(
                    "40", "50", "60", "70", "80", "90", "100", "110", "120",
                    "140", "160", "180", "200", "220");
            sizeSelector.setValue(cellSize + "");
            sizeSelector.valueProperty().addListener(new ChangeListener<String>() {
                @Override
                public void changed(ObservableValue sv, String ov, String nv) {
                    try {
                        cellSize = GameHuaRongDaoPiece.fixSize(Integer.parseInt(nv));
                        UserConfig.setInt(baseName + "CellSize", cellSize);
                        refreshBoard();
                    } catch (Exception e) {
                    }
                }
            });

        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    @Override
    protected void initColors() {
        try {
            if (caoCaoColorController == null) {
                return;
            }
            GameHuaRongDaoPiece[] defaultPieces = GameHuaRongDaoPiece.defaultPieces();
            caoCaoColorController.init(this, baseName + "CaoCaoColor", defaultPieces[0].getDefaultColor());
            caoCaoColorController.setNotify.addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue sv, Boolean ov, Boolean nv) {
                    if (pieces != null) {
                        pieces[0].setColor(caoCaoColorController.color());
                    }
                }
            });

            guanYuColorController.init(this, baseName + "GuanYuColor", defaultPieces[1].getDefaultColor());
            guanYuColorController.setNotify.addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue sv, Boolean ov, Boolean nv) {
                    if (pieces != null) {
                        pieces[1].setColor(guanYuColorController.color());
                    }
                }
            });

            zhangFeiColorController.init(this, baseName + "ZhangFeiColor", defaultPieces[2].getDefaultColor());
            zhangFeiColorController.setNotify.addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue sv, Boolean ov, Boolean nv) {
                    if (pieces != null) {
                        pieces[2].setColor(zhangFeiColorController.color());
                    }
                }
            });

            zhaoYunColorController.init(this, baseName + "ZhaoYunColor", defaultPieces[3].getDefaultColor());
            zhaoYunColorController.setNotify.addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue sv, Boolean ov, Boolean nv) {
                    if (pieces != null) {
                        pieces[3].setColor(zhaoYunColorController.color());
                    }
                }
            });

            maChaoColorController.init(this, baseName + "MaChaoColor", defaultPieces[4].getDefaultColor());
            maChaoColorController.setNotify.addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue sv, Boolean ov, Boolean nv) {
                    if (pieces != null) {
                        pieces[4].setColor(maChaoColorController.color());
                    }
                }
            });

            huangZhongColorController.init(this, baseName + "HuangZhongColor", defaultPieces[5].getDefaultColor());
            huangZhongColorController.setNotify.addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue sv, Boolean ov, Boolean nv) {
                    if (pieces != null) {
                        pieces[5].setColor(huangZhongColorController.color());
                    }
                }
            });

            soldierColorController.init(this, baseName + "SoldierColor", defaultPieces[6].getDefaultColor());
            soldierColorController.setNotify.addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue sv, Boolean ov, Boolean nv) {
                    if (pieces != null) {
                        pieces[6].setColor(soldierColorController.color());
                        pieces[7].setColor(soldierColorController.color());
                        pieces[8].setColor(soldierColorController.color());
                        pieces[9].setColor(soldierColorController.color());
                    }
                }
            });

        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }


    /*
        game board
     */
    @Override
    public boolean afterSceneLoaded() {
        super.afterSceneLoaded();
        if (classicTableView != null) {
            task = new FxSingletonTask<Void>(this) {
                private List<GameHuaRongDaoLayout> classicLayouts, customziedLayouts;

                @Override
                protected boolean handle() {
                    try {
                        classicLayouts = GameHuaRongDaoLayout.classicLayouts(this);
                        customziedLayouts = GameHuaRongDaoLayout.customizedLayouts(this);
                        return classicLayouts != null && !classicLayouts.isEmpty();
                    } catch (Exception e) {
                        error = e.toString();
                        return false;
                    }
                }

                @Override
                protected void whenSucceeded() {
                    try {
                        classicTableView.getItems().setAll(classicLayouts);
                        if (customziedLayouts != null && !customziedLayouts.isEmpty()) {
                            customizedTableView.getItems().setAll(customziedLayouts);
                        }
                        int layoutIndex = UserConfig.getInt(baseName + "LayoutIndex", 0);
                        if (layoutIndex < 0) {
                            layoutIndex = 0;
                        }
                        CLASSIC = classicLayouts.size();
                        if (layoutIndex < CLASSIC) {
                            classicTableView.getSelectionModel().select(layoutIndex);
                        } else if (layoutIndex < CLASSIC + customizedTableView.getItems().size()) {
                            customizedTableView.getSelectionModel().select(layoutIndex - CLASSIC);
                        } else {
                            layoutIndex = 0;
                            classicTableView.getSelectionModel().select(layoutIndex);
                        }
                    } catch (Exception e) {
                        error = e.toString();
                    }
                }

            };
            start(task);
        }
        return true;
    }

    public void loadLayout() {

    }

    // only for development
    public void makeSolutions() {
        task = new FxSingletonTask<Void>(this) {
            private File solutionFile, layoutFile;

            @Override
            protected boolean handle() {
                try {
                    solutionFile = FileTmpTools.generateFile("xml");
                    int[] steps = GameHuaRongDaoLayout.solveAllLayouts(this, solutionFile);
                    if (steps == null) {
                        return false;
                    }
                    layoutFile = FileTmpTools.generateFile("xml");
                    GameHuaRongDaoLayout.exportLayouts(this, layoutFile,
                            GameHuaRongDaoLayout.classicLayouts(this), steps);
                    return true;

                } catch (Exception e) {
                    error = e.toString();
                    return false;
                }
            }

            @Override
            protected void whenSucceeded() {
                if (solutionFile.exists()) {
                    TextEditorController.open(solutionFile);
                }
                if (layoutFile.exists()) {
                    TextEditorController.open(layoutFile);
                }
            }

        };
        start(task);
    }

    public void resetGame() {
        try {
            if (layout == null) {
                return;
            }
            this.setTitle(baseTitle + " " + layout.getTitle());
            layout.reset();
            gameBox.requestFocus();
            selectedPiece = null;
            resetSteps();

            refreshBoard();
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    public void drawPieces() {
        try {
            double innerW = COL * cellSize;
            double innerH = ROW * cellSize;
            double gapExtra = 28;
            double totalW = innerW + BOARD_INSET * 2;
            double totalH = innerH + BOARD_INSET * 2 + gapExtra;

            stackPane.getChildren().clear();

            Pane boardPane = new Pane();
            boardPane.setPrefSize(totalW, totalH);
            boardPane.setMinSize(totalW, totalH);
            boardPane.setMaxSize(totalW, totalH);
            boardPane.setStyle("-fx-background-color:" + bgColor + ";");
            boardPane.getChildren().clear();

            final double borderThickness = 4d;
            final double borderMargin = 6d;
            double pieceAreaX = BOARD_INSET;
            double pieceAreaY = BOARD_INSET;
            double pieceAreaW = COL * cellSize;
            double pieceAreaH = ROW * cellSize;

            Rectangle boardBorder = new Rectangle();
            boardBorder.setX(pieceAreaX - borderMargin);
            boardBorder.setY(pieceAreaY - borderMargin);
            boardBorder.setWidth(pieceAreaW + borderMargin * 2);
            boardBorder.setHeight(pieceAreaH + borderMargin * 2);
            boardBorder.setFill(Color.TRANSPARENT);
            boardBorder.setStroke(Color.web("#664422"));
            boardBorder.setStrokeWidth(borderThickness);
            boardPane.getChildren().add(boardBorder);
            for (GameHuaRongDaoPiece piece : pieces) {
                piece.setCellSize(cellSize);
                Pane pane = piece.getPane();
                boardPane.getChildren().add(pane);
            }

            int winCol = GameHuaRongDaoLayout.WIN_COL;
            double exitCenterX = pieceAreaX + (winCol + 1) * cellSize;
            double gapW = cellSize * 2;
            double gapH = 10;
            double gapX = exitCenterX - gapW / 2;
            double gapY = pieceAreaY + pieceAreaH - 1;

            Rectangle gapCover = new Rectangle();
            gapCover.setX(gapX);
            gapCover.setY(gapY);
            gapCover.setWidth(gapW);
            gapCover.setHeight(gapH);
            gapCover.setFill(Color.WHITE);
            gapCover.setStroke(Color.TRANSPARENT);
            boardPane.getChildren().add(gapCover);

            stackPane.getChildren().add(boardPane);

        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    public void refreshBoard() {
        try {
            if (caoCaoColorController != null) {
                pieces[0].setColor(caoCaoColorController.color());
                pieces[1].setColor(guanYuColorController.color());
                pieces[2].setColor(zhangFeiColorController.color());
                pieces[3].setColor(zhaoYunColorController.color());
                pieces[4].setColor(maChaoColorController.color());
                pieces[5].setColor(huangZhongColorController.color());
                pieces[6].setColor(soldierColorController.color());
                pieces[7].setColor(soldierColorController.color());
                pieces[8].setColor(soldierColorController.color());
                pieces[9].setColor(soldierColorController.color());
            }

            drawPieces();

            for (GameHuaRongDaoPiece piece : pieces) {
                Pane pane = piece.getPane();

                pane.setOnMousePressed(e -> {
                    selectedPiece = piece;
                    refreshSelection();
                    isDragging = true;
                    dragStartX = e.getSceneX();
                    dragStartY = e.getSceneY();
                    originR = piece.getCurrentRow();
                    originC = piece.getCurrentCol();
                    pane.setTranslateX(0);
                    pane.setTranslateY(0);
                    e.consume();
                });

                pane.setOnMouseDragged(e -> {
                    if (!isDragging) {
                        return;
                    }
                    double deltaX = e.getSceneX() - dragStartX;
                    double deltaY = e.getSceneY() - dragStartY;
                    pane.setTranslateX(deltaX);
                    pane.setTranslateY(deltaY);
                    e.consume();
                });

                pane.setOnMouseReleased(e -> {
                    if (!isDragging) {
                        return;
                    }
                    isDragging = false;
                    double deltaX = e.getSceneX() - dragStartX;
                    double deltaY = e.getSceneY() - dragStartY;
                    final double MIN_OFFSET = 2;

                    int stepR, stepC;
                    targetR = originR;
                    targetC = originC;

                    if (Math.abs(deltaX) > MIN_OFFSET && Math.abs(deltaX) > Math.abs(deltaY)) {
                        stepC = deltaX > 0 ? 1 : -1;
                        int wantSteps = (int) Math.round(Math.abs(deltaX) / cellSize);
                        for (int i = 0; i < wantSteps; i++) {
                            int nextC = targetC + stepC;
                            if (canMove(piece, targetR, nextC)) {
                                targetC = nextC;
                            } else {
                                break;
                            }
                        }

                    } else if (Math.abs(deltaY) > MIN_OFFSET && Math.abs(deltaY) > Math.abs(deltaX)) {
                        stepR = deltaY > 0 ? 1 : -1;
                        int wantSteps = (int) Math.round(Math.abs(deltaY) / cellSize);
                        for (int i = 0; i < wantSteps; i++) {
                            int nextR = targetR + stepR;
                            if (canMove(piece, nextR, targetC)) {
                                targetR = nextR;
                            } else {
                                break;
                            }
                        }
                    } else {
                        return;
                    }

                    double targetLayoutX = targetC * cellSize + GameHuaRongDaoPiece.BOARD_INSET;
                    double targetLayoutY = targetR * cellSize + BOARD_INSET;
                    double baseLayoutX = originC * cellSize + BOARD_INSET;
                    double baseLayoutY = originR * cellSize + BOARD_INSET;

                    TranslateTransition tt = new TranslateTransition(Duration.millis(120), pane);
                    tt.setFromX(pane.getTranslateX());
                    tt.setFromY(pane.getTranslateY());
                    tt.setToX(targetLayoutX - baseLayoutX);
                    tt.setToY(targetLayoutY - baseLayoutY);
                    tt.setOnFinished(ev -> {
                        pane.setTranslateX(0);
                        pane.setTranslateY(0);
                        pane.setLayoutX(targetLayoutX);
                        pane.setLayoutY(targetLayoutY);

                        if (targetR != originR || targetC != originC) {
                            int r = originR;
                            int c = originC;
                            int dr = Integer.compare(targetR, originR);
                            int dc = Integer.compare(targetC, originC);
                            while (r != targetR || c != targetC) {
                                int nr = r + dr;
                                int nc = c + dc;
                                moveTo(piece, nr, nc);
                                r = nr;
                                c = nc;
                            }
                            checkWin();
                        }
                    });
                    tt.play();
                    e.consume();
                });

            }

            refreshSelection();
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    public void refreshSelection() {
        if (selectedPiece == null) {
            return;
        }
        for (GameHuaRongDaoPiece p : pieces) {
            p.setSelected(p == selectedPiece);
        }
    }

    public boolean canMove(GameHuaRongDaoPiece p, int newRow, int newCol) {
        int pHeight = p.getHeight();
        int pWidth = p.getWidth();
        if (isOutOfBoard(pWidth, pHeight, newRow, newCol)) {
            return false;
        }
        for (GameHuaRongDaoPiece other : pieces) {
            if (other.getId() == p.getId()) {
                continue;
            }
            boolean overlap = isOverlap(pWidth, pHeight, newRow, newCol,
                    other.getWidth(), other.getHeight(), other.getCurrentRow(), other.getCurrentCol());
            if (overlap) {
                return false;
            }
        }
        return true;
    }

    public void trySelectedMove(int addedRow, int addedCol) {
        if (selectedPiece == null) {
            return;
        }
        int newRow = selectedPiece.getCurrentRow();
        int newCol = selectedPiece.getCurrentCol();
        while (canMove(selectedPiece, newRow + addedRow, newCol + addedCol)) {
            newRow += addedRow;
            newCol += addedCol;
        }
        if (newRow == selectedPiece.getCurrentRow() && newCol == selectedPiece.getCurrentCol()) {
            return;
        }
        moveTo(selectedPiece, newRow, newCol);
        checkWin();
    }

    public void checkWin() {
        if (layout.isWin()) {
            popInformation(message("Congratulations"));
            playSound();
        }
    }

    public void moveTo(GameHuaRongDaoPiece p, int newRow, int newCol) {
        recordStep(p, newRow, newCol);
        p.moveTo(newRow, newCol);
    }

    @FXML
    @Override
    public void recoverAction() {
        if (!PopTools.askSure(getTitle(), message("SureReset"))) {
            return;
        }
        resetGame();
    }

    @FXML
    public void showSolveMenu(Event fevent) {
        try {
            if (layout == null) {
                return;
            }
            List<MenuItem> items = new ArrayList<>();

            MenuItem menu;

            if (!stepRecords.isEmpty()) {
                menu = new MenuItem(message("PlayCurrentStepRecords"));
                menu.setOnAction((ActionEvent menuItemEvent) -> {
                    GameHuaRongDaoPlayController.play(this);
                });
                items.add(menu);
            }

            if (layout.getSteps() != NO_SOLUTION) {
                menu = new MenuItem(message("FindSolutionForCurrentStatus"));
                menu.setOnAction((ActionEvent menuItemEvent) -> {
                    GameHuaRongDaoPlayController.solve(this, true);
                });
                items.add(menu);

                if (layout.getSteps() > 0) {
                    menu = new MenuItem(message("FindSolutionForLayoutStored"));
                    menu.setOnAction((ActionEvent menuItemEvent) -> {
                        GameHuaRongDaoPlayController.solve(this, false);
                    });
                    items.add(menu);
                } else {
                    menu = new MenuItem(message("FindSolutionForLayout"));
                    menu.setOnAction((ActionEvent menuItemEvent) -> {
                        GameHuaRongDaoPlayController.solve(this, false);
                    });
                    items.add(menu);
                }
            }

            items.add(new SeparatorMenuItem());

            menu = new MenuItem(message("ExportPiecesXML"));
            menu.setOnAction((ActionEvent menuItemEvent) -> {
                exportPiecesXML();
            });
            items.add(menu);

            menu = new MenuItem(message("ExportPiecesCSV"));
            menu.setOnAction((ActionEvent menuItemEvent) -> {
                exportPiecesCSV();
            });
            items.add(menu);

            menu = new MenuItem(message("ExportLayoutHTML"));
            menu.setOnAction((ActionEvent menuItemEvent) -> {
                exportLayoutHtml();
            });
            items.add(menu);

            popEventMenu(fevent, items);
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    @Override
    public boolean keyLeft() {
        trySelectedMove(0, -1);
        return true;
    }

    @Override
    public boolean keyRight() {
        trySelectedMove(0, 1);
        return true;
    }

    @Override
    public boolean keyUp() {
        trySelectedMove(-1, 0);
        return true;
    }

    @Override
    public boolean keyDown() {
        trySelectedMove(1, 0);
        return true;
    }

    public void exportPiecesXML() {
        if (layout == null) {
            return;
        }
        FxTask exportTask = new FxTask<Void>(this) {
            File file;

            @Override
            protected boolean handle() {
                try {
                    file = FileTmpTools.generateFile("xml");
                    ok = GameHuaRongDaoLayout.exportPiecesXML(this, file, layout);
                    return ok && file.exists();
                } catch (Exception e) {
                    error = e.toString();
                    return false;
                }
            }

            @Override
            protected void whenSucceeded() {
                XmlEditorController.open(file);
            }

        };
        start(exportTask, false);
    }

    public void exportPiecesCSV() {
        if (layout == null) {
            return;
        }
        FxTask exportTask = new FxTask<Void>(this) {
            File file;

            @Override
            protected boolean handle() {
                try {
                    file = FileTmpTools.generateFile("csv");
                    ok = GameHuaRongDaoLayout.exportPiecesCSV(this, file, layout);
                    return ok && file.exists();
                } catch (Exception e) {
                    error = e.toString();
                    return false;
                }
            }

            @Override
            protected void whenSucceeded() {
                Data2DManufactureController.openCSVFile(file);
            }

        };
        start(exportTask, false);
    }

    public void exportLayoutHtml() {
        if (layout == null) {
            return;
        }
        double scale = NodeTools.dpiScale();
        SnapshotParameters snapPara = new SnapshotParameters();
        snapPara.setFill(Color.TRANSPARENT);
        snapPara.setTransform(Transform.scale(scale, scale));
        final Image snap = gameBox.snapshot(snapPara, null);

        FxTask exportTask = new FxTask<Void>(this) {
            File file;

            @Override
            protected boolean handle() {
                try {
                    file = FileTmpTools.generateFile("html");
                    ok = GameHuaRongDaoLayout.exportLayoutHTML(this, file, layout, stepRecords, snap);
                    return ok && file.exists();
                } catch (Exception e) {
                    error = e.toString();
                    return false;
                }
            }

            @Override
            protected void whenSucceeded() {
                HtmlEditorController.openFile(file);
            }

        };
        start(exportTask, false);
    }

    /*
        steps
     */
    public void resetSteps() {
        try {
            if (stepRecords == null) {
                return;
            }
            stepRecords.clear();
            stepCount = 0;
            handCount = 0;
            lastName = null;
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    public void recordStep(GameHuaRongDaoPiece p, int newRow, int newCol) {
        try {
            if (p == null || stepsTableView == null) {
                return;
            }
            stepCount++;
            String name = p.getName();
            if (!name.equals(lastName)) {
                handCount++;
            }
            stepRecords.add(p.stepRecord(stepCount, handCount, newRow, newCol));
            stepsTableView.scrollTo(Math.max(0, stepCount - 5));
            lastName = name;
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    public void jumpTo(int index) {
        try {
            if (stepRecords == null) {
                return;
            }
            int size = index + 1;
            if (stepRecords.isEmpty() || size >= stepRecords.size()) {
                return;
            }
            if (!PopTools.askSure(getTitle(), message("SureBackAndClearSteps"))) {
                return;
            }
            while (stepRecords.size() > size) {
                stepRecords.removeLast();
            }
            for (GameHuaRongDaoPiece piece : pieces) {
                piece.reset();
            }

            stepCount = stepRecords.size();
            handCount = 0;
            lastName = null;
            for (int i = 0; i < stepRecords.size(); i++) {
                GameHuaRongDaoStep record = stepRecords.get(i);
                GameHuaRongDaoPiece piece = pieces[record.getPieceId()];
                piece.moveTo(record.getToRow(), record.getToCol());
                String name = piece.getName();
                if (!name.equals(lastName)) {
                    handCount++;
                }
                lastName = name;
            }

            refreshBoard();
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    /*
        customized
     */
    @FXML
    @Override
    public void createAction() {
        GameHuaRongDaoLayout newLayout;
        if (layout == null) {
            newLayout = new GameHuaRongDaoLayout(message("New"));
        } else {
            newLayout = layout.currentStatus()
                    .setTitle(message("Copy") + "-" + message("CurrentStatus") + "-" + layout.getTitle());
        }
        GameHuaRongDaoEditController.edit(this, newLayout.setId(-1));
    }

    @FXML
    @Override
    public void deleteAction() {
        if (!PopTools.askSure(getTitle(), message("SureDelete"))) {
            return;
        }
        GameHuaRongDaoLayout selected = customizedTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }

        task = new FxSingletonTask<Void>(this) {
            private List<GameHuaRongDaoLayout> layouts;

            @Override
            protected boolean handle() {
                try {
                    layouts = GameHuaRongDaoLayout.customizedLayouts(this);
                    int id = layout.getId(), index = -1;
                    for (int i = 0; i < layouts.size(); i++) {
                        GameHuaRongDaoLayout a = layouts.get(i);
                        if (a.getId() == id) {
                            index = i;
                            break;
                        }
                    }
                    if (index < 0) {
                        return false;
                    }
                    layouts.remove(index);
                    GameHuaRongDaoLayout.exportLayouts(this,
                            GameHuaRongDaoLayout.customizedLayoutsFile(), layouts, null);
                    return true;
                } catch (Exception e) {
                    error = e.toString();
                    return false;
                }
            }

            @Override
            protected void whenSucceeded() {
                customizedTableView.getItems().remove(selected);
                customizedTableView.refresh();
                customizedTableView.getSelectionModel().clearSelection();
                classicTableView.getSelectionModel().select(0);
            }

        };
        start(task);
    }

    @FXML
    @Override
    public void editAction() {
        GameHuaRongDaoLayout selected = customizedTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        GameHuaRongDaoEditController.edit(this, selected);
    }

}
