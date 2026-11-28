package mara.mybox.controller;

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
import javafx.scene.control.ComboBox;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.util.Callback;
import javafx.util.Duration;
import mara.mybox.data.GameHuaRongDaoLayout;
import static mara.mybox.data.GameHuaRongDaoLayout.COL;
import static mara.mybox.data.GameHuaRongDaoLayout.ROW;
import mara.mybox.data.GameHuaRongDaoPiece;
import static mara.mybox.data.GameHuaRongDaoPiece.BOARD_INSET;
import mara.mybox.data.GameHuaRongDaoStep;
import mara.mybox.dev.MyBoxLog;
import mara.mybox.fxml.PopTools;
import mara.mybox.fxml.image.FxColorTools;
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
    private int originR, originC;
    private String lastName;
    protected ObservableList<GameHuaRongDaoStep> stepRecords;

    @FXML
    protected StackPane stackPane;
    @FXML
    protected TableView<GameHuaRongDaoStep> recordsTable;
    @FXML
    protected TableColumn<GameHuaRongDaoStep, Integer> stepColumn, handColumn;
    @FXML
    protected TableColumn<GameHuaRongDaoStep, String> nameColumn, directionColumn, fromColumn, toColumn;
    @FXML
    protected ComboBox<String> layoutSelector, sizeSelector;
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
            initLayouts();
            initRecords();
            initSize();
            initColors();
            initSound();
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    protected void initLayouts() {
        try {
            if (layoutSelector == null) {
                return;
            }
            layoutSelector.getItems().clear();
            List<GameHuaRongDaoLayout> layouts = GameHuaRongDaoLayout.defaultLayouts();
            for (int i = 0; i < layouts.size(); i++) {
                layoutSelector.getItems().add((i + 1) + "  " + layouts.get(i).getTitle());
            }

            int layoutIndex = UserConfig.getInt(baseName + "LayoutIndex", 0);
            if (layoutIndex < 0 || layoutIndex >= layouts.size()) {
                layoutIndex = 0;
            }
            layout = layouts.get(layoutIndex);
            pieces = layout.getPieces();

            layoutSelector.getSelectionModel().select(layoutIndex);

            layoutSelector.getSelectionModel().selectedIndexProperty().addListener(new ChangeListener<Number>() {
                @Override
                public void changed(ObservableValue sv, Number ov, Number nv) {
                    try {
                        int index = nv.intValue();
                        UserConfig.setInt(baseName + "LayoutIndex", index);
                        layout = GameHuaRongDaoLayout.defaultLayout(index);
                        pieces = layout.getPieces();
                        resetGame();
                    } catch (Exception e) {
                    }
                }
            });

        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    protected void initRecords() {
        try {
            recordsTable.setOnMouseClicked(new EventHandler<MouseEvent>() {
                @Override
                public void handle(MouseEvent event) {
                    if (event.getClickCount() < 2) {
                        return;
                    }
                    jumpTo(recordsTable.getSelectionModel().getSelectedIndex());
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
            recordsTable.setItems(stepRecords);

        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    protected void initSize() {
        try {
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
            caoCaoColorController.init(this, baseName + "CaoCaoColor", pieces[0].getDefaultColor());
            caoCaoColorController.setNotify.addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue sv, Boolean ov, Boolean nv) {
                    pieces[0].setColor(caoCaoColorController.color());
                }
            });

            guanYuColorController.init(this, baseName + "GuanYuColor", pieces[1].getDefaultColor());
            guanYuColorController.setNotify.addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue sv, Boolean ov, Boolean nv) {
                    pieces[1].setColor(guanYuColorController.color());
                }
            });

            zhangFeiColorController.init(this, baseName + "ZhangFeiColor", pieces[2].getDefaultColor());
            zhangFeiColorController.setNotify.addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue sv, Boolean ov, Boolean nv) {
                    pieces[2].setColor(zhangFeiColorController.color());
                }
            });

            zhaoYunColorController.init(this, baseName + "ZhaoYunColor", pieces[3].getDefaultColor());
            zhaoYunColorController.setNotify.addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue sv, Boolean ov, Boolean nv) {
                    pieces[3].setColor(zhaoYunColorController.color());
                }
            });

            maChaoColorController.init(this, baseName + "MaChaoColor", pieces[4].getDefaultColor());
            maChaoColorController.setNotify.addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue sv, Boolean ov, Boolean nv) {
                    pieces[4].setColor(maChaoColorController.color());
                }
            });

            huangZhongColorController.init(this, baseName + "HuangZhongColor", pieces[5].getDefaultColor());
            huangZhongColorController.setNotify.addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue sv, Boolean ov, Boolean nv) {
                    pieces[5].setColor(huangZhongColorController.color());
                }
            });

            soldierColorController.init(this, baseName + "SoldierColor", pieces[6].getDefaultColor());
            soldierColorController.setNotify.addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue sv, Boolean ov, Boolean nv) {
                    pieces[6].setColor(soldierColorController.color());
                    pieces[7].setColor(soldierColorController.color());
                    pieces[8].setColor(soldierColorController.color());
                    pieces[9].setColor(soldierColorController.color());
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
        try {
            super.afterSceneLoaded();

            resetGame();
            return true;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return false;
        }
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
            resetRecords();

            refreshBoard();
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    public void drawPieces() {
        try {
            double innerW = COL * cellSize;
            double innerH = ROW * cellSize;
            double totalW = innerW + BOARD_INSET * 2;
            double totalH = innerH + BOARD_INSET * 2;

            stackPane.getChildren().clear();

            Pane boardPane = new Pane();
            boardPane.setPrefSize(totalW, totalH);
            boardPane.setMinSize(totalW, totalH);
            boardPane.setMaxSize(totalW, totalH);
            boardPane.setStyle("-fx-background-color:" + bgColor
                    + ";-fx-border-color:#664422;-fx-border-width:4px;");
            boardPane.getChildren().clear();
            for (GameHuaRongDaoPiece piece : pieces) {
                piece.setCellSize(cellSize);
                Pane pane = piece.getPane();

                boardPane.getChildren().add(pane);
            }

            stackPane.getChildren().add(boardPane);

        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    public void refreshBoard() {
        try {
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
                    // 只用translate做视觉偏移，layoutX/Y不动！！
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

                    // ========== 【修复：拖拽自动识别主方向，滑到最远空位】 ==========
                    int stepR = 0, stepC = 0;
// 最小拖拽阈值，很小抖动算作点击不移动
                    final double MIN_OFFSET = 8;
                    int[] dest = new int[]{originR, originC};

                    if (Math.abs(deltaX) > MIN_OFFSET || Math.abs(deltaY) > MIN_OFFSET) {
                        if (Math.abs(deltaX) > Math.abs(deltaY)) {
                            stepC = deltaX > 0 ? 1 : -1;
                            // 鼠标像素 ÷ cellSize = 鼠标想要移动多少格（浮点数）
                            double wantCells = Math.abs(deltaX) / cellSize;
                            int wantSteps = (int) Math.round(wantCells); // 想要走几格

                            int testC = originC;
                            int testR = originR;
                            for (int i = 0; i < wantSteps; i++) {
                                int nextC = testC + stepC;
                                if (canMove(piece, testR, nextC)) {
                                    testC = nextC;
                                } else {
                                    break; // 撞障碍物，停止
                                }
                            }
                            dest[1] = testC;

                        } else {
                            stepR = deltaY > 0 ? 1 : -1;
                            double wantCells = Math.abs(deltaY) / cellSize;
                            int wantSteps = (int) Math.round(wantCells);

                            int testR = originR;
                            int testC = originC;
                            for (int i = 0; i < wantSteps; i++) {
                                int nextR = testR + stepR;
                                if (canMove(piece, nextR, testC)) {
                                    testR = nextR;
                                } else {
                                    break;
                                }
                            }
                            dest[0] = testR;
                        }
                    }
                    int finalR = dest[0];
                    int finalC = dest[1];

                    // =================================================================
                    // 动画：平滑吸附到 finalR / finalC 的网格位置
                    double targetLayoutX = finalC * cellSize + GameHuaRongDaoPiece.BOARD_INSET;
                    double targetLayoutY = finalR * cellSize + BOARD_INSET;
                    double baseLayoutX = originC * cellSize + BOARD_INSET;
                    double baseLayoutY = originR * cellSize + BOARD_INSET;

                    TranslateTransition tt = new TranslateTransition(Duration.millis(120), pane);
                    tt.setFromX(pane.getTranslateX());
                    tt.setFromY(pane.getTranslateY());
                    tt.setToX(targetLayoutX - baseLayoutX);
                    tt.setToY(targetLayoutY - baseLayoutY);
                    tt.setOnFinished(ev -> {
                        // 动画结束，把translate归零，同步layout位置
                        pane.setTranslateX(0);
                        pane.setTranslateY(0);
                        pane.setLayoutX(targetLayoutX);
                        pane.setLayoutY(targetLayoutY);

                        // 判断是否真的移动了
                        if (finalR != originR || finalC != originC) {
                            int r = originR;
                            int c = originC;
                            int dr = Integer.compare(finalR, originR);
                            int dc = Integer.compare(finalC, originC);
                            while (r != finalR || c != finalC) {
                                int nr = r + dr;
                                int nc = c + dc;
                                moveTo(piece, nr, nc);
                                r = nr;
                                c = nc;
                            }
                            if (layout.isWin()) {
                                popInformation(message("Congratulations"));
                                playSound();
                            }
                        }
                        // 没移动：保持原位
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

    public boolean canMove(GameHuaRongDaoPiece p, int nr, int nc) {
        return GameHuaRongDaoLayout.canMove(pieces, p, nr, nc);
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
            return; // 不能移动
        }
        moveTo(selectedPiece, newRow, newCol);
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

            menu = new MenuItem(message("FindSolutionForCurrentStep"));
            menu.setOnAction((ActionEvent menuItemEvent) -> {
                GameHuaRongDaoPlayController.solve(this, true);
            });
            items.add(menu);

            menu = new MenuItem(message("FindSolutionForLayout"));
            menu.setOnAction((ActionEvent menuItemEvent) -> {
                GameHuaRongDaoPlayController.solve(this, false);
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

    /*
        records
     */
    public void resetRecords() {
        stepRecords.clear();
        stepCount = 0;
        handCount = 0;
        lastName = null;
    }

    public void recordStep(GameHuaRongDaoPiece p, int newRow, int newCol) {
        if (p == null) {
            return;
        }
        stepCount++;
        String name = p.getName();
        if (!name.equals(lastName)) {
            handCount++;
        }
        stepRecords.add(p.stepRecord(stepCount, handCount, newRow, newCol));
        recordsTable.scrollTo(Math.clamp(stepCount - 5, 0, stepCount - 1));
        lastName = name;
    }

    // 撤回到选中步骤，后面步骤被清除
    public void jumpTo(int index) {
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
    }

}
