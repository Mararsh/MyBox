package mara.mybox.controller;

import java.util.Arrays;
import java.util.List;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import mara.mybox.data.GameHuaRongDaoPiece;
import mara.mybox.data.GameHuaRongDaoStep;
import mara.mybox.dev.MyBoxLog;
import mara.mybox.fxml.WindowTools;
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
    protected Timeline replayTimeline;
    protected int interval, playIndex;
    protected Pane playBoard;
    @FXML
    protected VBox stepBox;
    @FXML
    protected ComboBox<String> intervalSelector;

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
                            if (replayTimeline != null && replayTimeline.getStatus() == Animation.Status.RUNNING) {
                                replayTimeline.stop();
                                replayTimeline.play();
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

    public boolean setGame(GameHuaRongDaoController parent, boolean reset) {
        try {
            if (parent == null) {
                close();
                return false;
            }
            this.parentController = parent;
            gameController = parent;

            cellSize = gameController.cellSize;
            layout = gameController.layout.copy(reset);
            pieces = layout.getPieces();

            return true;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return false;
        }
    }

    // 播放记录的步骤
    public void playRecords(GameHuaRongDaoController parent) {
        try {
            if (!setGame(parent, true)) {
                return;
            }

            stepRecords.clear();
            for (GameHuaRongDaoStep step : gameController.stepRecords) {
                stepRecords.add(step.copy());
            }

            MyBoxLog.console(stepRecords.size());

            startGame();
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    // 求解、播放
    public void solve(GameHuaRongDaoController parent, boolean reset) {
        try {
            if (!setGame(parent, reset)) {
                return;
            }

            new Task<List<GameHuaRongDaoStep>>() {
                @Override
                protected List<GameHuaRongDaoStep> call() throws Exception {
                    return layout.bfsSolve();
                }

                @Override
                protected void succeeded() {
                    List<GameHuaRongDaoStep> res = getValue();
                    Platform.runLater(() -> {
                        stepRecords.clear();
                        if (res != null) {
                            stepRecords.addAll(res);
                        }
                        startGame();
                    });
                }
            };
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    // 播放步骤
    @Override
    public void startGame() {
        try {
            super.startGame();

            refreshBoard();
            playIndex = 0;
            stopGame();

            if (stepRecords.isEmpty()) {
                popInformation(message("NoSolution"));
                return;
            }

            replayTimeline = new Timeline();
            replayTimeline.setCycleCount(Animation.INDEFINITE);

            KeyFrame keyFrame = new KeyFrame(Duration.millis(interval), event -> {
                if (playIndex >= stepRecords.size()) {
                    stopGame();
                    popInformation(message("PlayComplete"));
                    return;
                }
                GameHuaRongDaoStep step = stepRecords.get(playIndex);
                GameHuaRongDaoPiece piece = pieces[step.getPieceId()];
                piece.moveTo(step.getToRow(), step.getToCol());
                refreshBoard();
                playIndex++;
            });
            replayTimeline.getKeyFrames().add(keyFrame);
            replayTimeline.play();
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    @Override
    public void pauseGame() {
        if (replayTimeline == null) {
            return;
        }
        super.pauseGame();
        replayTimeline.pause();
    }

    @Override
    public void resumeGame() {
        if (replayTimeline == null) {
            return;
        }
        super.resumeGame();
        replayTimeline.play();
    }

    @Override
    public void stopGame() {
        super.stopGame();
        if (replayTimeline != null) {
            replayTimeline.stop();
            replayTimeline = null;
        }
    }

    @Override
    public void refreshBoard() {
        drawPieces();
    }

    @FXML
    @Override
    public void recoverAction() {
        startGame();
    }

    // 从选中步骤开始播放
    @Override
    public void jumpTo(int index) {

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

    public static GameHuaRongDaoPlayController standard(GameHuaRongDaoController parent) {
        try {
            GameHuaRongDaoPlayController controller = open(parent);
            if (controller == null) {
                return null;
            }
            controller.solve(parent, true);
            return controller;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return null;
        }
    }

    public static GameHuaRongDaoPlayController help(GameHuaRongDaoController parent) {
        try {
            GameHuaRongDaoPlayController controller = open(parent);
            if (controller == null) {
                return null;
            }
            controller.solve(parent, false);
            return controller;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return null;
        }
    }

}
