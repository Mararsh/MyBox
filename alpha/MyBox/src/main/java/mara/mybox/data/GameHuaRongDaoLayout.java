package mara.mybox.data;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import mara.mybox.dev.MyBoxLog;
import mara.mybox.fxml.FxTask;
import mara.mybox.value.Languages;

/**
 * @Author Mara
 * @CreateDate 2026-11-25
 * @License Apache License Version 2.0
 *
 * Assisted by DouBao
 */
public class GameHuaRongDaoLayout {

    public static final int ROW = 5, COL = 4;
    public static final int WIN_ROW = 3, WIN_COL = 1;

    private String title;
    private GameHuaRongDaoPiece[] pieces;

    public GameHuaRongDaoLayout() {
    }

    public GameHuaRongDaoLayout(String title) {
        this.title = title;
        pieces = GameHuaRongDaoPiece.defaultPieces();
    }

    public GameHuaRongDaoLayout reset() {
        if (pieces != null) {
            for (GameHuaRongDaoPiece p : pieces) {
                p.reset();
            }
        }
        return this;
    }

    public GameHuaRongDaoLayout initPiece(int id, int row, int col) {
        if (pieces == null || id < 0 || id > pieces.length) {
            return null;
        }
        pieces[id].setInitCol(col).setInitRow(row);
        return this;
    }

    public GameHuaRongDaoLayout initPiece(int id, int width, int height, int row, int col) {
        if (pieces == null || id < 0 || id > pieces.length) {
            return null;
        }
        pieces[id].setWidth(width).setHeight(height)
                .setInitCol(col).setInitRow(row);
        return this;
    }

    public boolean isWin() {
        if (pieces == null) {
            return false;
        }
        GameHuaRongDaoPiece cao = pieces[0];
        return cao.getCurrentRow() == WIN_ROW && cao.getCurrentCol() == WIN_COL;
    }

    @Override
    public String toString() {
        return title;
    }

    public GameHuaRongDaoLayout copy(boolean init) {
        GameHuaRongDaoLayout layout = new GameHuaRongDaoLayout().setTitle(title);
        if (pieces != null) {
            GameHuaRongDaoPiece[] npieces = new GameHuaRongDaoPiece[pieces.length];
            for (int i = 0; i < pieces.length; i++) {
                npieces[i] = pieces[i].copy(init);
            }
            layout.setPieces(npieces);
        }
        return layout;
    }

    public GameHuaRongDaoLayout currentStatus() {
        GameHuaRongDaoLayout layout = new GameHuaRongDaoLayout().setTitle(title);
        if (pieces != null) {
            GameHuaRongDaoPiece[] npieces = new GameHuaRongDaoPiece[pieces.length];
            for (int i = 0; i < pieces.length; i++) {
                npieces[i] = pieces[i].currentStatus();
            }
            layout.setPieces(npieces);
        }
        return layout;
    }


    /*
        static
     */
    public static GameHuaRongDaoLayout defaultLayout(int index) {
        List<GameHuaRongDaoLayout> layouts = defaultLayouts();
        index = Math.clamp(index, 0, layouts.size() - 1);
        return layouts.get(index);
    }

    public static List<GameHuaRongDaoLayout> defaultLayouts() {
        try {
            List<GameHuaRongDaoLayout> layouts = new ArrayList<>();
            boolean isChinese = Languages.isChinese();

            GameHuaRongDaoLayout jieZuXianDeng
                    = new GameHuaRongDaoLayout(isChinese ? "捷足先登" : "FirstToReach")
                            .initPiece(0, 0, 1)
                            .initPiece(1, 2, 1)
                            .initPiece(2, 3, 0)
                            .initPiece(3, 3, 1)
                            .initPiece(4, 3, 2)
                            .initPiece(5, 3, 3)
                            .initPiece(6, 0, 0)
                            .initPiece(7, 1, 0)
                            .initPiece(8, 0, 3)
                            .initPiece(9, 1, 3);
            layouts.add(jieZuXianDeng);

            GameHuaRongDaoLayout siMianChuGe
                    = new GameHuaRongDaoLayout(isChinese ? "四面楚歌" : "BesiegedOnAllSides")
                            .initPiece(0, 1, 1)
                            .initPiece(1, 3, 1)
                            .initPiece(2, 0, 0)
                            .initPiece(3, 3, 0)
                            .initPiece(4, 0, 3)
                            .initPiece(5, 2, 3)
                            .initPiece(6, 2, 0)
                            .initPiece(7, 0, 1)
                            .initPiece(8, 0, 2)
                            .initPiece(9, 4, 3);
            layouts.add(siMianChuGe);

            GameHuaRongDaoLayout hengDaoLiMa
                    = new GameHuaRongDaoLayout(isChinese ? "横刀立马" : "BlockingHorse")
                            .initPiece(0, 0, 1)
                            .initPiece(1, 2, 1)
                            .initPiece(2, 2, 0)
                            .initPiece(3, 0, 3)
                            .initPiece(4, 2, 3)
                            .initPiece(5, 0, 0)
                            .initPiece(6, 3, 1)
                            .initPiece(7, 3, 2)
                            .initPiece(8, 4, 0)
                            .initPiece(9, 4, 3);
            layouts.add(hengDaoLiMa);

            GameHuaRongDaoLayout zhiHuiRuoDing
                    = new GameHuaRongDaoLayout(isChinese ? "指挥若定" : "CalmDeployment")
                            .initPiece(0, 0, 1)
                            .initPiece(1, 2, 1)
                            .initPiece(2, 0, 0)
                            .initPiece(3, 0, 3)
                            .initPiece(4, 3, 0)
                            .initPiece(5, 3, 3)
                            .initPiece(6, 2, 0)
                            .initPiece(7, 2, 3)
                            .initPiece(8, 3, 1)
                            .initPiece(9, 3, 2);
            layouts.add(zhiHuiRuoDing);

            GameHuaRongDaoLayout jiangYongCaoYing
                    = new GameHuaRongDaoLayout(isChinese ? "将拥曹营" : "GeneralsGuardCao")
                            .initPiece(0, 0, 1)
                            .initPiece(1, 4, 0)
                            .initPiece(2, 1, 0)
                            .initPiece(3, 1, 3)
                            .initPiece(4, 2, 1)
                            .initPiece(5, 2, 2)
                            .initPiece(6, 3, 0)
                            .initPiece(7, 3, 3)
                            .initPiece(8, 4, 2)
                            .initPiece(9, 4, 3);
            layouts.add(jiangYongCaoYing);

            GameHuaRongDaoLayout qiTouBingJin
                    = new GameHuaRongDaoLayout(isChinese ? "齐头并进" : "AdvanceSideBySide")
                            .initPiece(0, 0, 1)
                            .initPiece(1, 3, 1)
                            .initPiece(2, 0, 0)
                            .initPiece(3, 0, 3)
                            .initPiece(4, 3, 0)
                            .initPiece(5, 3, 3)
                            .initPiece(6, 2, 0)
                            .initPiece(7, 2, 1)
                            .initPiece(8, 2, 2)
                            .initPiece(9, 2, 3);
            layouts.add(qiTouBingJin);

            GameHuaRongDaoLayout bingFenSanLu
                    = new GameHuaRongDaoLayout(isChinese ? "兵分三路" : "ThreeWayTroops")
                            .initPiece(0, 0, 1)
                            .initPiece(1, 2, 1)
                            .initPiece(2, 1, 0)
                            .initPiece(3, 1, 3)
                            .initPiece(4, 3, 0)
                            .initPiece(5, 3, 3)
                            .initPiece(6, 0, 0)
                            .initPiece(7, 0, 3)
                            .initPiece(8, 3, 1)
                            .initPiece(9, 3, 2);
            layouts.add(bingFenSanLu);

            GameHuaRongDaoLayout yuShengXiLi
                    = new GameHuaRongDaoLayout(isChinese ? "雨声淅沥" : "PatteringRain")
                            .initPiece(0, 0, 1)
                            .initPiece(1, 2, 1)
                            .initPiece(2, 0, 0)
                            .initPiece(3, 2, 0)
                            .initPiece(4, 3, 1)
                            .initPiece(5, 2, 3)
                            .initPiece(6, 0, 3)
                            .initPiece(7, 1, 3)
                            .initPiece(8, 4, 0)
                            .initPiece(9, 4, 3);
            layouts.add(yuShengXiLi);

            GameHuaRongDaoLayout zuoYouBuBing
                    = new GameHuaRongDaoLayout(isChinese ? "左右布兵" : "TroopsOnBothSides")
                            .initPiece(0, 0, 1)
                            .initPiece(1, 4, 1)
                            .initPiece(2, 2, 0)
                            .initPiece(3, 2, 1)
                            .initPiece(4, 2, 2)
                            .initPiece(5, 2, 3)
                            .initPiece(6, 0, 0)
                            .initPiece(7, 1, 0)
                            .initPiece(8, 0, 3)
                            .initPiece(9, 1, 3);
            layouts.add(zuoYouBuBing);

            GameHuaRongDaoLayout taoYuanYuanZhong
                    = new GameHuaRongDaoLayout(isChinese ? "桃园园中" : "PeachGarden")
                            .initPiece(0, 0, 1)
                            .initPiece(1, 4, 1)
                            .initPiece(2, 1, 0)
                            .initPiece(3, 2, 1)
                            .initPiece(4, 2, 2)
                            .initPiece(5, 1, 3)
                            .initPiece(6, 0, 0)
                            .initPiece(7, 0, 3)
                            .initPiece(8, 3, 0)
                            .initPiece(9, 3, 3);
            layouts.add(taoYuanYuanZhong);

            GameHuaRongDaoLayout yiLuJinJun
                    = new GameHuaRongDaoLayout(isChinese ? "一路进军" : "MarchForward")
                            .initPiece(0, 0, 1)
                            .initPiece(1, 4, 1)
                            .initPiece(2, 0, 0)
                            .initPiece(3, 2, 0)
                            .initPiece(4, 2, 1)
                            .initPiece(5, 2, 2)
                            .initPiece(6, 0, 3)
                            .initPiece(7, 1, 3)
                            .initPiece(8, 2, 3)
                            .initPiece(9, 3, 3);
            layouts.add(yiLuJinJun);

            GameHuaRongDaoLayout yiLuShunFeng
                    = new GameHuaRongDaoLayout(isChinese ? "一路顺风" : "SmoothMarch")
                            .initPiece(0, 0, 1)
                            .initPiece(1, 2, 1)
                            .initPiece(2, 0, 0)
                            .initPiece(3, 2, 0)
                            .initPiece(4, 3, 2)
                            .initPiece(5, 2, 3)
                            .initPiece(6, 0, 3)
                            .initPiece(7, 1, 3)
                            .initPiece(8, 3, 1)
                            .initPiece(9, 4, 1);
            layouts.add(yiLuShunFeng);

            GameHuaRongDaoLayout weiErBuJian
                    = new GameHuaRongDaoLayout(isChinese ? "围而不歼" : "SurroundedButNotAttacked")
                            .initPiece(0, 0, 1)
                            .initPiece(1, 2, 1)
                            .initPiece(2, 0, 0)
                            .initPiece(3, 2, 0)
                            .initPiece(4, 3, 1)
                            .initPiece(5, 3, 2)
                            .initPiece(6, 0, 3)
                            .initPiece(7, 1, 3)
                            .initPiece(8, 2, 3)
                            .initPiece(9, 3, 3);
            layouts.add(weiErBuJian);

            return layouts;

        } catch (Exception e) {
            MyBoxLog.error(e);
            return null;
        }
    }

    public static boolean canMove(GameHuaRongDaoPiece[] pieces, GameHuaRongDaoPiece p, int nr, int nc) {
        if (nr < 0 || nc < 0 || nr + p.getHeight() > ROW || nc + p.getWidth() > COL) {
            return false;
        }
        for (GameHuaRongDaoPiece other : pieces) {
            if (other.getId() == p.getId()) {
                continue;
            }
            boolean overlap = !(nr + p.getHeight() <= other.getCurrentRow()
                    || other.getCurrentRow() + other.getHeight() <= nr
                    || nc + p.getWidth() <= other.getCurrentCol()
                    || other.getCurrentCol() + other.getWidth() <= nc);
            if (overlap) {
                return false;
            }
        }
        return true;
    }

    /**
     * BFS求解，返回从当前盘面到胜利的步骤序列；无解返回null
     */
    public static List<GameHuaRongDaoStep> bfsSolve(FxTask task, GameHuaRongDaoLayout layout) {
        // 队列元素：(layout副本，已经走过的step列表)
        Queue<Pair<GameHuaRongDaoLayout, List<GameHuaRongDaoStep>>> queue = new LinkedList<>();
        Set<GameHuaRongDaoBoardState> visited = new HashSet<>();

        GameHuaRongDaoBoardState startState = new GameHuaRongDaoBoardState(layout.getPieces());
        queue.offer(new Pair<>(layout, new ArrayList<>()));
        visited.add(startState);

        while (!queue.isEmpty()) {
            if (task != null && !task.isWorking()) {
                return null;
            }
            Pair<GameHuaRongDaoLayout, List<GameHuaRongDaoStep>> curPair = queue.poll();
            GameHuaRongDaoLayout curLayout = curPair.getKey();
            List<GameHuaRongDaoStep> curSteps = curPair.getValue();

            // 判断胜利
            if (curLayout.isWin()) {
                return curSteps;
            }

            GameHuaRongDaoPiece[] curPieces = curLayout.getPieces();
            // 遍历每一块棋子，4个方向尝试移动
            int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
            for (GameHuaRongDaoPiece piece : curPieces) {
                if (task != null && !task.isWorking()) {
                    return null;
                }
                for (int[] dir : dirs) {
                    if (task != null && !task.isWorking()) {
                        return null;
                    }
                    int dr = dir[0];
                    int dc = dir[1];
                    int r = piece.getCurrentRow();
                    int c = piece.getCurrentCol();

                    // 模拟 trySelectedMove：向该方向滑到最远合法位置
                    int nr = r;
                    int nc = c;
                    while (canMove(curPieces, piece, nr + dr, nc + dc)) {
                        nr += dr;
                        nc += dc;
                    }
                    if (nr == r && nc == c) {
                        continue; // 这个方向不能移动
                    }

                    // 生成新盘面副本，执行移动
                    GameHuaRongDaoLayout nextLayout = curLayout.copy(false);
                    GameHuaRongDaoPiece nextPiece = nextLayout.getPieces()[piece.getId()];
                    // 记录step
                    GameHuaRongDaoStep step = nextPiece.stepRecord(curSteps.size() + 1, 0, nr, nc);
                    nextPiece.moveTo(nr, nc);
                    if (task != null) {
                        task.setInfo(step.info());
                    }

                    GameHuaRongDaoBoardState nextState = new GameHuaRongDaoBoardState(nextLayout.getPieces());
                    if (!visited.contains(nextState)) {
                        visited.add(nextState);
                        List<GameHuaRongDaoStep> nextStepList = new ArrayList<>(curSteps);
                        nextStepList.add(step);
                        queue.offer(new Pair<>(nextLayout, nextStepList));
                    }
                }
            }
        }
        return null; //无解
    }

// 简单Pair工具，没有就自己写静态内部类
    static class Pair<K, V> {

        private K k;
        private V v;

        public Pair(K k, V v) {
            this.k = k;
            this.v = v;
        }

        public K getKey() {
            return k;
        }

        public V getValue() {
            return v;
        }
    }

    /*
        get/set
     */
    public String getTitle() {
        return title;
    }

    public GameHuaRongDaoPiece[] getPieces() {
        return pieces;
    }

    public GameHuaRongDaoLayout setTitle(String title) {
        this.title = title;
        return this;
    }

    public GameHuaRongDaoLayout setPieces(GameHuaRongDaoPiece[] pieces) {
        this.pieces = pieces;
        return this;
    }

}
