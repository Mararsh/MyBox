package mara.mybox.controller;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import mara.mybox.data.GameHuaRongDaoLayout;
import mara.mybox.data.GameHuaRongDaoPiece;
import mara.mybox.data.GameHuaRongDaoStep;
import mara.mybox.dev.MyBoxLog;
import mara.mybox.fxml.FxSingletonTask;
import mara.mybox.fxml.FxTask;
import mara.mybox.fxml.WindowTools;
import mara.mybox.tools.DateTools;
import mara.mybox.tools.FileTmpTools;
import mara.mybox.value.Fxmls;
import static mara.mybox.value.Languages.message;
import mara.mybox.value.UserConfig;

/**
 * @Author Mara
 * @CreateDate 2026-11-23
 * @License Apache License Version 2.0
 *
 * Assisted by DouBao
 */
public class GameHuaRongDaoPlayController extends GameHuaRongDaoController {

    protected GameHuaRongDaoController gameController;
    protected int interval, playIndex;
    protected Pane playBoard;

    @FXML
    protected VBox stepBox;
    @FXML
    protected ComboBox<String> intervalSelector;
    @FXML
    protected Label infoLabel;

    public GameHuaRongDaoPlayController() {
        baseTitle = message("GameHuaRongDao");
    }

    @Override
    public void initControls() {
        try {
            initRecords();

            interval = UserConfig.getInt(baseName + "Interval", 1000);
            if (interval < 1) {
                interval = 1000;
            }
            intervalSelector.getItems().clear();
            intervalSelector.getItems().addAll(Arrays.asList(
                    "100", "300", "500", "1000", "1500", "2000", "3000", "4000", "5000", "10000"
            ));
            intervalSelector.setValue(interval + "");
            intervalSelector.valueProperty().addListener(new ChangeListener<String>() {
                @Override
                public void changed(ObservableValue<? extends String> v, String o, String n) {
                    try {
                        int iv = Integer.parseInt(n);
                        if (iv > 0) {
                            interval = iv;
                            UserConfig.setInt(baseName + "Interval", interval);
                            if (!gameOver) {
                                restartTimer();
                            }
                        }
                    } catch (Exception e) {
                    }
                }
            });

        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    public boolean setGame(GameHuaRongDaoController parent) {
        try {
            if (parent == null) {
                close();
                return false;
            }
            this.parentController = parent;
            gameController = parent;

            cellSize = gameController.cellSize;

            return true;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return false;
        }
    }

    public void playRecords(GameHuaRongDaoController parent) {
        try {
            if (!setGame(parent)) {
                return;
            }
            layout = gameController.layout.copy(true);
            pieces = layout.getPieces();

            setTitle(baseTitle + " - " + layout.getTitle() + " - " + message("PlayCurrentStepRecords"));

            stepRecords.clear();
            for (GameHuaRongDaoStep step : gameController.stepRecords) {
                stepRecords.add(step.copy());
            }

//            task = new FxSingletonTask<Void>(this) {
//                File file;
//
//                @Override
//                protected boolean handle() {
//                    try {
//                        file = FileTmpTools.generateFile("xml");
//                        GameHuaRongDaoLayout.solveAllLayouts(this, file);
//                        return file.exists();
//
//                    } catch (Exception e) {
//                        error = e.toString();
//                        return false;
//                    }
//                }
//
//                @Override
//                protected void whenSucceeded() {
//                    XmlEditorController.open(file);
//                }
//
//            };
//            start(task);
            startGame();
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    public void solveLayout(GameHuaRongDaoController parent, boolean forCurrentStep) {
        if (!setGame(parent)) {
            return;
        }
        if (forCurrentStep) {
            layout = gameController.layout.currentStatus();
            setTitle(baseTitle + " - " + layout.getTitle() + " - " + message("FindSolutionForCurrentStep"));
        } else {
            layout = gameController.layout.copy(true);
            setTitle(baseTitle + " - " + layout.getTitle() + " - " + message("FindSolutionForLayout"));
        }
        pieces = layout.getPieces();

        if (task != null) {
            task.cancel();
        }

        task = new FxSingletonTask<Void>(this) {
            @Override
            protected boolean handle() {
                try {
                    List<int[]> paths;
                    if (forCurrentStep) {
                        paths = GameHuaRongDaoLayout.bfsSolve(this, layout.pieceLocations());
                    } else {
                        paths = GameHuaRongDaoLayout.getSolution(this, layout.getId());
                    }
                    if (paths == null || paths.isEmpty()) {
                        return false;
                    }
                    stepRecords.clear();
                    stepRecords.addAll(GameHuaRongDaoLayout.pathToSteps(layout, paths));
                    return true;

                } catch (Exception e) {
                    error = e.toString();
                    return false;
                }
            }

            @Override
            protected void whenSucceeded() {
                startGame();
            }

            @Override
            protected void whenFailed() {
                if (isCancelled()) {
                    setInfo(message("Cancelled"));
                } else {
                    setInfo(message("Failed"));
                    gameController.popError(message("CanNotSolved"));
                }
                closeStage();
            }

            @Override
            protected void finalAction() {
                super.finalAction();
                if (ok) {
                    String info = message("Step") + ": " + stepRecords.size() + "  "
                            + message("Hand") + ": " + stepRecords.getLast().getHandNumber();
                    if (forCurrentStep) {
                        info += "    " + message("Cost") + ": " + DateTools.datetimeMsDuration(cost);
                    }
                    infoLabel.setText(info);
                } else if (isCancelled()) {
                    popError(message("Cancelled"));
                } else {
                    popError(message("CanNotSolved"));
                }
            }

        };
        start(task);
    }

    @Override
    public void startGame() {
        try {
            if (layout == null || stepRecords.isEmpty()) {
                popError(message("NoData"));
                close();
                return;
            }
            super.startGame();

            layout.reset();
            drawPieces();

            playIndex = 0;
            restartTimer();
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    @Override
    protected void restartTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        if (layout == null || stepRecords.isEmpty()) {
            popError(message("NoData"));
            close();
            return;
        }
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    if (gameOver || playIndex < 0 || playIndex >= stepRecords.size()) {
                        stopGame();
                        return;
                    }
                    if (paused) {
                        return;
                    }
                    GameHuaRongDaoStep step = stepRecords.get(playIndex);
                    GameHuaRongDaoPiece piece = pieces[step.getPieceId()];
                    piece.moveTo(step.getToRow(), step.getToCol());
                    piece.snapToGrid();
                    recordsTable.scrollTo(Math.max(0, playIndex - 5));
                    recordsTable.getSelectionModel().select(playIndex);
                    playIndex++;
                });
                Platform.requestNextPulse();
            }
        }, interval, interval);
    }

    @Override
    public void stopGame() {
        super.stopGame();
        playIndex = 0;
    }

    @FXML
    @Override
    public void recoverAction() {
        stopGame();
        startGame();
    }

    @Override
    public void jumpTo(int index) {
        if (stepRecords == null || index < 0 || index >= stepRecords.size()) {
            return;
        }
        stopGame();
        gameOver = false;
        pauseGame();

        layout.reset();
        drawPieces();
        for (int i = 0; i <= index; i++) {
            GameHuaRongDaoStep step = stepRecords.get(i);
            GameHuaRongDaoPiece piece = pieces[step.getPieceId()];
            piece.moveTo(step.getToRow(), step.getToCol());
            piece.snapToGrid();
        }
        playIndex = index + 1;
        resumeGame();
    }

    @FXML
    public void showExportMenu(Event fevent) {
        try {
            if (layout == null || stepRecords == null || stepRecords.isEmpty()) {
                return;
            }
            List<MenuItem> items = new ArrayList<>();

            MenuItem menu;

            menu = new MenuItem(message("ExportStepsXML"));
            menu.setOnAction((ActionEvent menuItemEvent) -> {
                export(true, false);
            });
            items.add(menu);

            menu = new MenuItem(message("ExportDetailsStepsXML"));
            menu.setOnAction((ActionEvent menuItemEvent) -> {
                export(true, true);
            });
            items.add(menu);

            menu = new MenuItem(message("ExportStepsCSV"));
            menu.setOnAction((ActionEvent menuItemEvent) -> {
                export(false, false);
            });
            items.add(menu);

            menu = new MenuItem(message("ExportDetailStepsCSV"));
            menu.setOnAction((ActionEvent menuItemEvent) -> {
                export(false, true);
            });
            items.add(menu);

            popEventMenu(fevent, items);
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    public void export(boolean isXML, boolean details) {
        if (layout == null || stepRecords == null || stepRecords.isEmpty()) {
            return;
        }
        FxTask exportTask = new FxTask<Void>(this) {
            File file;

            @Override
            protected boolean handle() {
                try {
                    file = FileTmpTools.generateFile(isXML ? "xml" : "csv");
                    if (details) {
                        if (isXML) {
                            ok = GameHuaRongDaoLayout.exportStepsXML(this, file, layout, stepRecords);
                        } else {
                            ok = GameHuaRongDaoLayout.exportStepsCSV(this, file, layout, stepRecords);
                        }
                    } else {
                        List<int[]> path = GameHuaRongDaoLayout.stepsToPath(stepRecords);
                        if (isXML) {
                            ok = GameHuaRongDaoLayout.exportSolutionXML(this, file, layout, path);
                        } else {
                            ok = GameHuaRongDaoLayout.exportSolutionCSV(this, file, layout, path);
                        }
                    }
                    return ok && file.exists();
                } catch (Exception e) {
                    error = e.toString();
                    return false;
                }
            }

            @Override
            protected void whenSucceeded() {
                if (isXML) {
                    XmlEditorController.open(file);
                } else {
                    Data2DManufactureController.openCSVFile(file);
                }
            }

        };
        start(exportTask, false);
    }

    @Override
    public void cleanPane() {
        try {
            stopGame();
        } catch (Exception e) {
        }
        super.cleanPane();
    }

    /*
        static
     */
    public static GameHuaRongDaoPlayController open(GameHuaRongDaoController parent) {
        try {
            if (parent == null) {
                return null;
            }
            GameHuaRongDaoPlayController controller
                    = (GameHuaRongDaoPlayController) WindowTools.referredStage(parent, Fxmls.GameHuaRongDaoPlayFxml);
            return controller;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return null;
        }
    }

    public static GameHuaRongDaoPlayController play(GameHuaRongDaoController parent) {
        try {
            GameHuaRongDaoPlayController controller = open(parent);
            if (controller == null) {
                return null;
            }
            controller.playRecords(parent);
            return controller;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return null;
        }
    }

    public static GameHuaRongDaoPlayController solve(GameHuaRongDaoController parent, boolean forCurrentStep) {
        try {
            GameHuaRongDaoPlayController controller = open(parent);
            if (controller == null) {
                return null;
            }
            controller.solveLayout(parent, forCurrentStep);
            return controller;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return null;
        }
    }

}
