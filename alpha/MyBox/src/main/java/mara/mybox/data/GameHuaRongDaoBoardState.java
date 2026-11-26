package mara.mybox.data;

import java.util.Arrays;

/**
 * BFS搜索用棋盘状态快照
 */
public class GameHuaRongDaoBoardState {

    // 每个棋子：id -> row, col
    private final int[][] pos;

    public GameHuaRongDaoBoardState(GameHuaRongDaoPiece[] pieces) {
        pos = new int[pieces.length][2];
        for (int i = 0; i < pieces.length; i++) {
            GameHuaRongDaoPiece p = pieces[i];
            pos[i][0] = p.getCurrentRow();
            pos[i][1] = p.getCurrentCol();
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        GameHuaRongDaoBoardState that = (GameHuaRongDaoBoardState) o;
        for (int i = 0; i < pos.length; i++) {
            if (pos[i][0] != that.pos[i][0] || pos[i][1] != that.pos[i][1]) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        return Arrays.deepHashCode(pos);
    }
}
