package mara.mybox.controller;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;
import mara.mybox.data.GameHuaRongDaoLayout;
import mara.mybox.data.GameHuaRongDaoPiece;
import static mara.mybox.data.GameHuaRongDaoPiece.isOutOfBoard;
import mara.mybox.dev.MyBoxLog;
import mara.mybox.fxml.FxSingletonTask;
import mara.mybox.fxml.WindowTools;
import mara.mybox.value.Fxmls;
import static mara.mybox.value.Languages.message;

/**
 * @Author Mara
 * @CreateDate 2026-12-4
 * @License Apache License Version 2.0
 *
 * Assisted by DouBao
 */
public class GameHuaRongDaoEditController extends GameHuaRongDaoController {

    protected GameHuaRongDaoController gameController;

    @FXML
    protected TextField titleInput;
    @FXML
    protected CheckBox guanCheck, zhangCheck, zhaoCheck, maCheck, huangCheck;

    public GameHuaRongDaoEditController() {
        baseTitle = message("GameHuaRongDao");
    }

    @Override
    public void initControls() {
        try {
            guanCheck.selectedProperty().addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue<? extends Boolean> v, Boolean ov, Boolean nv) {
                    setPiece(1, guanCheck.isSelected());
                }
            });

            zhangCheck.selectedProperty().addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue<? extends Boolean> v, Boolean ov, Boolean nv) {
                    setPiece(2, zhangCheck.isSelected());
                }
            });

            zhaoCheck.selectedProperty().addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue<? extends Boolean> v, Boolean ov, Boolean nv) {
                    setPiece(3, zhaoCheck.isSelected());
                }
            });

            maCheck.selectedProperty().addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue<? extends Boolean> v, Boolean ov, Boolean nv) {
                    setPiece(4, maCheck.isSelected());
                }
            });

            huangCheck.selectedProperty().addListener(new ChangeListener<Boolean>() {
                @Override
                public void changed(ObservableValue<? extends Boolean> v, Boolean ov, Boolean nv) {
                    setPiece(5, huangCheck.isSelected());
                }
            });

        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    public void setPiece(int index, boolean vertical) {
        try {
            if (isSettingValues || index < 0 || index > 9) {
                return;
            }
            GameHuaRongDaoPiece piece = pieces[index];
            if (vertical) {
                piece.setWidth(1);
                piece.setHeight(2);
            } else {
                piece.setWidth(2);
                piece.setHeight(1);
            }
            piece.setCellSize(cellSize);

        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    public void editLayout(GameHuaRongDaoController parent, GameHuaRongDaoLayout inLayout) {
        try {
            if (parent == null || inLayout == null) {
                close();
                return;
            }
            this.parentController = parent;
            gameController = parent;
            cellSize = gameController.cellSize;

            layout = inLayout.copy(true);
            pieces = layout.getPieces();

            setTitle(baseTitle + " - " + message("Edit"));

            refreshBoard();

            titleInput.setText(layout.getTitle());
            guanCheck.setSelected(pieces[1].getWidth() == 1);
            zhangCheck.setSelected(pieces[2].getWidth() == 1);
            zhaoCheck.setSelected(pieces[3].getWidth() == 1);
            maCheck.setSelected(pieces[4].getWidth() == 1);
            huangCheck.setSelected(pieces[5].getWidth() == 1);

            stackPane.requestFocus();

        } catch (Exception e) {
            MyBoxLog.error(e);
        }
    }

    @Override
    public void checkWin() {
    }

    @Override
    public boolean canMove(GameHuaRongDaoPiece p, int newRow, int newCol) {
        return !isOutOfBoard(p.getWidth(), p.getHeight(), newRow, newCol);
    }

    @FXML
    @Override
    public void saveAction() {
        if (layout == null) {
            popError("InvalidData");
            return;
        }
        String ename = layout.hasPieceOutOfBoard();
        if (ename != null) {
            popError(message("OutOfBounds") + ": " + ename);
            return;
        }
        ename = layout.hasPieceOverlap();
        if (ename != null) {
            popError(message("Overlap") + ": " + ename);
            return;
        }
        String title = titleInput.getText();
        if (title == null || title.isBlank()) {
            popError(message("InvalidParameter") + ": " + message("Title"));
            titleInput.requestFocus();
            return;
        }
        task = new FxSingletonTask<Void>(this) {

            @Override
            protected boolean handle() {
                try {
                    String name = title.trim();
                    layout.setTitle(name).seteName(name).setzName(name);
                    return GameHuaRongDaoLayout.updateCustomizedLayout(this, layout);
                } catch (Exception e) {
                    error = e.toString();
                    return false;
                }
            }

            @Override
            protected void whenSucceeded() {
                if (gameController == null) {
                    popInformation(message("Saved"));
                    return;
                }
                gameController.refreshLayout(layout);
                gameController.popInformation(message("Saved"));
                closeStage();
            }

        };
        start(task);
    }


    /*
        static
     */
    public static GameHuaRongDaoEditController open(GameHuaRongDaoController parent) {
        try {
            if (parent == null) {
                return null;
            }
            GameHuaRongDaoEditController controller
                    = (GameHuaRongDaoEditController) WindowTools.referredStage(parent, Fxmls.GameHuaRongDaoEditFxml);
            return controller;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return null;
        }
    }

    public static GameHuaRongDaoEditController edit(GameHuaRongDaoController parent, GameHuaRongDaoLayout inLayout) {
        try {
            GameHuaRongDaoEditController controller = open(parent);
            if (controller == null) {
                return null;
            }
            controller.editLayout(parent, inLayout);
            return controller;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return null;
        }
    }

}
