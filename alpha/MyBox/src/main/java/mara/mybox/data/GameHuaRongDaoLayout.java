package mara.mybox.data;

import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import static mara.mybox.data.GameHuaRongDaoPiece.defaultPieces;
import static mara.mybox.data.GameHuaRongDaoPiece.isOutOfBoard;
import static mara.mybox.data.GameHuaRongDaoPiece.isOverlap;
import mara.mybox.dev.MyBoxLog;
import mara.mybox.fxml.FxFileTools;
import mara.mybox.fxml.FxTask;
import mara.mybox.image.file.ImageFileWriters;
import mara.mybox.tools.FileNameTools;
import mara.mybox.value.AppPaths;
import mara.mybox.value.Languages;
import static mara.mybox.value.Languages.message;
import mara.mybox.value.UserConfig;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * @Author Mara
 * @CreateDate 2026-11-25
 * @License Apache License Version 2.0
 *
 * Assisted by DouBao
 */
public class GameHuaRongDaoLayout {

    public static final int ROW = 5, COL = 4;
    public static final int WIN_ROW = 3, WIN_COL = 1, NO_SOLUTION = -99;
    public static int CLASSIC = 48;

    private int id, steps;
    private String title, zName, eName;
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

    public boolean isWin() {
        if (pieces == null) {
            return false;
        }
        GameHuaRongDaoPiece cao = pieces[0];
        return cao.getCurrentRow() == WIN_ROW && cao.getCurrentCol() == WIN_COL;
    }

    public boolean isCustomzied() {
        return id > CLASSIC;
    }

    public boolean isNew() {
        return id <= 0;
    }

    @Override
    public String toString() {
        return title;
    }

    public GameHuaRongDaoLayout copy(boolean init) {
        GameHuaRongDaoLayout layout = new GameHuaRongDaoLayout()
                .setTitle(title).setId(id)
                .seteName(eName).setzName(zName).setSteps(steps);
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
        GameHuaRongDaoLayout layout = new GameHuaRongDaoLayout()
                .setTitle(title).setId(id)
                .seteName(eName).setzName(zName).setSteps(steps);
        if (pieces != null) {
            GameHuaRongDaoPiece[] npieces = new GameHuaRongDaoPiece[pieces.length];
            for (int i = 0; i < pieces.length; i++) {
                npieces[i] = pieces[i].currentStatus();
            }
            layout.setPieces(npieces);
        }
        return layout;
    }

    public int[][] pieceLocations() {
        int[][] locations = new int[pieces.length][3];
        for (int i = 0; i < pieces.length; i++) {
            GameHuaRongDaoPiece piece = pieces[i];
            locations[i][0] = piece.getId();
            locations[i][1] = piece.getCurrentRow() > -1 ? piece.getCurrentRow() : piece.getInitRow();
            locations[i][2] = piece.getCurrentCol() > -1 ? piece.getCurrentCol() : piece.getInitCol();
        }
        return locations;
    }

    public List<int[]> bfsSolve(FxTask task, int[][] startPieces) {
        if (task != null && !task.isWorking() || startPieces == null) {
            return null;
        }
        if (isWin(startPieces)) {
            return new ArrayList<>();
        }
        Queue<BfsNode> queue = new ArrayDeque<>();
        Set<String> visited = new HashSet<>();

        queue.offer(new BfsNode(copyBoard(startPieces), new ArrayList<>()));
        visited.add(statusKey(startPieces));

        int[][] directions = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        int[][] board, nextBoard;
        BfsNode currentNode;
        List<int[]> nodePath, newPath;
        int pid, row, col, newRow, newCol, count = 0;
        while (!queue.isEmpty()) {
            if (task != null && !task.isWorking()) {
                return null;
            }
            currentNode = queue.poll();
            board = currentNode.state;
            nodePath = currentNode.path;

            for (int[] piece : board) {
                if (task != null && !task.isWorking()) {
                    return null;
                }
                pid = piece[0];
                row = piece[1];
                col = piece[2];

                for (int[] direction : directions) {
                    if (task != null && !task.isWorking()) {
                        return null;
                    }
                    newRow = row + direction[0];
                    newCol = col + direction[1];
                    if (!canMove(board, pid, newRow, newCol)) {
                        continue;
                    }
                    nextBoard = copyBoard(board);
                    nextBoard[pid][1] = newRow;
                    nextBoard[pid][2] = newCol;

                    String key = statusKey(nextBoard);
                    if (visited.contains(key)) {
                        continue;
                    }
                    visited.add(key);

                    newPath = new ArrayList<>(nodePath);
                    newPath.add(new int[]{pid, newRow, newCol});
                    if (task != null && ++count % 100 == 0) {
                        task.setInfo(pieces[pid].getName() + " " + row + "," + col + "  --->  " + newRow + "," + newCol);
                    }

                    if (isWin(nextBoard)) {
                        return newPath;
                    }
                    queue.offer(new BfsNode(nextBoard, newPath));
                }
            }
        }
        return null;
    }

    public boolean canMove(int[][] locations, int pid, int newRow, int newCol) {
        int pHeight = pieces[pid].getHeight();
        int pWidth = pieces[pid].getWidth();
        if (isOutOfBoard(pWidth, pHeight, newRow, newCol)) {
            return false;
        }
        for (int[] location : locations) {
            int otherId = location[0];
            if (otherId == pid) {
                continue;
            }
            boolean overlap = isOverlap(pWidth, pHeight, newRow, newCol,
                    pieces[otherId].getWidth(), pieces[otherId].getHeight(), location[1], location[2]);
            if (overlap) {
                return false;
            }
        }
        return true;
    }

    public boolean isValid() {
        return pieces != null
                && !hasPieceOutOfBoard(pieces)
                && !hasPieceOverlap(pieces);
    }

    /*
        static
     */
    public static File classicLayoutsFile() {
        return FxFileTools.getInternalFile("/data/examples/GameHuaRongDaoLayouts.xml",
                "data", "GameHuaRongDaoLayouts.xml");
    }

    public static File customizedLayoutsFile() {
        return new File(AppPaths.getManagedPath() + File.separator
                + "GameHuaRongDaoCustomizedLayouts.xml");
    }

    public static int newCustomizedLayoutIndex() {
        int index = UserConfig.getInt("GameHuaRongDaoCustomizedLayoutsIndex", CLASSIC);
        if (index < 0) {
            index = CLASSIC;
        }
        index++;
        UserConfig.setInt("GameHuaRongDaoCustomizedLayoutsIndex", index);
        return index;
    }

    public static void resetCustomizedLayoutIndex() {
        UserConfig.deleteValue("GameHuaRongDaoCustomizedLayoutsIndex");
    }

    public static File classicSolutionsFile() {
        return FxFileTools.getInternalFile("/data/examples/GameHuaRongDaoSolutions.xml",
                "data", "GameHuaRongDaoSolutions.xml");
    }

    public static File customizedSolutionsFile() {
        return new File(AppPaths.getManagedPath() + File.separator
                + "GameHuaRongDaoCustomizedSolutions.xml");
    }

    public static GameHuaRongDaoLayout layoutByIndex(int index) {
        GameHuaRongDaoLayout result = null;
        try (BufferedInputStream inputStream = new BufferedInputStream(new FileInputStream(classicLayoutsFile()))) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(inputStream);
            doc.getDocumentElement().normalize();

            NodeList layoutNodes = doc.getElementsByTagName("Layout");
            int realIndex = Math.clamp(index, 0, layoutNodes.getLength() - 1);
            Element layoutElem = (Element) layoutNodes.item(realIndex);
            result = parseLayout(defaultPieces(), layoutElem);
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
        return result;
    }

    public static GameHuaRongDaoLayout layoutById(int layoutId) {
        try (BufferedInputStream inputStream = new BufferedInputStream(new FileInputStream(classicLayoutsFile()))) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(inputStream);
            doc.getDocumentElement().normalize();

            NodeList layoutNodes = doc.getElementsByTagName("Layout");
            for (int i = 0; i < layoutNodes.getLength(); i++) {
                Element layoutElem = (Element) layoutNodes.item(i);
                String idText = layoutElem.getAttribute("id").trim();
                if (idText.isBlank()) {
                    continue;
                }
                int xmlLayoutId = Integer.parseInt(idText);
                if (xmlLayoutId == layoutId) {
                    return parseLayout(defaultPieces(), layoutElem);
                }
            }
            MyBoxLog.info("未找到layout id=" + layoutId);
            return null;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return null;
        }
    }

    public static List<GameHuaRongDaoLayout> classicLayouts(FxTask task) {
        return readLayouts(task, classicLayoutsFile());
    }

    public static List<GameHuaRongDaoLayout> customizedLayouts(FxTask task) {
        return readLayouts(task, customizedLayoutsFile());
    }

    public static List<GameHuaRongDaoLayout> readLayouts(FxTask task, File file) {
        List<GameHuaRongDaoLayout> layouts = new ArrayList<>();
        if (file == null || !file.exists()) {
            return layouts;
        }
        try (BufferedInputStream inputStream = new BufferedInputStream(new FileInputStream(file))) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(inputStream);
            doc.getDocumentElement().normalize();

            NodeList layoutNodes = doc.getElementsByTagName("Layout");
            if (task != null && !task.isWorking()) {
                return layouts;
            }
            GameHuaRongDaoPiece[] defaultPieces = defaultPieces();
            for (int i = 0; i < layoutNodes.getLength(); i++) {
                if (task != null && !task.isWorking()) {
                    return layouts;
                }
                Element layoutElem = (Element) layoutNodes.item(i);
                GameHuaRongDaoLayout layout = parseLayout(defaultPieces, layoutElem);
                if (layout != null) {
                    layouts.add(layout);
                }
            }
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
        return layouts;
    }

    private static GameHuaRongDaoLayout parseLayout(GameHuaRongDaoPiece[] defaultPieces, Element layoutElem) {
        try {
            String nameCn = layoutElem.getElementsByTagName("NameCn").item(0).getTextContent().trim();
            String nameEn = layoutElem.getElementsByTagName("NameEn").item(0).getTextContent().trim();
            GameHuaRongDaoLayout layout = new GameHuaRongDaoLayout(Languages.isChinese() ? nameCn : nameEn)
                    .setzName(nameCn).seteName(nameEn);

            String layoutIdRaw = layoutElem.getAttribute("id").trim();
            layout.setId(Integer.parseInt(layoutIdRaw));
            try {
                String stepsRaw = layoutElem.getAttribute("steps").trim();
                layout.setSteps(Integer.parseInt(stepsRaw));
            } catch (Exception e) {
            }

            NodeList pieceNodes = layoutElem.getElementsByTagName("Piece");
            for (int p = 0; p < pieceNodes.getLength(); p++) {
                Element pieceElem = (Element) pieceNodes.item(p);

                String idRaw = pieceElem.getAttribute("id").trim();
                String rowRaw = pieceElem.getAttribute("row").trim();
                String colRaw = pieceElem.getAttribute("col").trim();
                String wRaw = pieceElem.getAttribute("width").trim();
                String hRaw = pieceElem.getAttribute("height").trim();

                int pid = Integer.parseInt(idRaw);
                int row = Integer.parseInt(rowRaw);
                int col = Integer.parseInt(colRaw);

                int w = defaultPieces[pid].getWidth();
                try {
                    w = Integer.parseInt(wRaw);
                } catch (Exception e) {
                }
                int h = defaultPieces[pid].getHeight();
                try {
                    h = Integer.parseInt(hRaw);
                } catch (Exception e) {
                }

                layout.getPieces()[pid].setWidth(w).setHeight(h)
                        .setInitCol(col).setInitRow(row);
            }
            return layout;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return null;
        }
    }

    public static boolean isWin(int[][] pieces) {
        if (pieces == null) {
            return false;
        }
        int[] cao = pieces[0];
        return cao[1] == WIN_ROW && cao[2] == WIN_COL;
    }

    static class BfsNode {

        int[][] state;
        List<int[]> path;

        BfsNode(int[][] s, List<int[]> p) {
            state = s;
            path = p;
        }
    }

    private static int[][] copyBoard(int[][] src) {
        int[][] dst = new int[src.length][];
        for (int i = 0; i < src.length; i++) {
            dst[i] = Arrays.copyOf(src[i], src[i].length);
        }
        return dst;
    }

    private static String statusKey(int[][] pieces) {
        StringBuilder sb = new StringBuilder();
        for (int[] p : pieces) {
            sb.append(p[0]).append(",")
                    .append(p[1]).append(",")
                    .append(p[2]).append(";");
        }
        return sb.toString();
    }

    public static List<GameHuaRongDaoStep> pathToSteps(GameHuaRongDaoLayout layout, List<int[]> bfsPath) {
        if (layout == null || bfsPath == null) {
            return null;
        }
        List<GameHuaRongDaoStep> stepList = new ArrayList<>();
        if (bfsPath.isEmpty()) {
            return stepList;
        }
        int[][] simBoard = layout.pieceLocations();
        int handNum = 0, lastid = -1;
        for (int stepIndex = 0; stepIndex < bfsPath.size(); stepIndex++) {
            int[] move = bfsPath.get(stepIndex);
            int pid = move[0];
            int toRow = move[1];
            int toCol = move[2];

            int[] pieceState = simBoard[pid];
            int fromRow = pieceState[1];
            int fromCol = pieceState[2];

            GameHuaRongDaoPiece piece = layout.getPieces()[pid];
            if (pid != lastid) {
                handNum++;
            }
            GameHuaRongDaoStep stepRecord = piece.stepRecord(stepIndex + 1, handNum, toRow, toCol);
            stepRecord.setFromRow(fromRow);
            stepRecord.setFromCol(fromCol);
            stepRecord.setFrom(fromRow + "," + fromCol);
            stepRecord.setTo(toRow + "," + toCol);
            int dr = toRow - fromRow;
            int dc = toCol - fromCol;
            stepRecord.setDirection(GameHuaRongDaoPiece.directionText(dr, dc));

            stepList.add(stepRecord);
            lastid = pid;

            simBoard[pid][1] = toRow;
            simBoard[pid][2] = toCol;

        }
        return stepList;
    }

    public static List<int[]> stepsToPath(List<GameHuaRongDaoStep> stepList) {
        if (stepList == null) {
            return null;
        }
        List<int[]> bfsPath = new ArrayList<>();
        for (GameHuaRongDaoStep step : stepList) {
            int pid = step.getPieceId();
            int toRow = step.getToRow();
            int toCol = step.getToCol();
            bfsPath.add(new int[]{pid, toRow, toCol});
        }
        return bfsPath;
    }

    public static int[] solveAllLayouts(FxTask task, File file) {
        List<GameHuaRongDaoLayout> allLayouts = classicLayouts(task);
        if (allLayouts == null || allLayouts.isEmpty() || file == null) {
            return null;
        }
        try (FileOutputStream fos = new FileOutputStream(file);
                OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<HuaRongDaoSolutions>\n");
            int[] steps = new int[allLayouts.size() - 1]; //  the last layout has not solution
            for (int i = 0; i < allLayouts.size() - 1; i++) {
                GameHuaRongDaoLayout layout = allLayouts.get(i);
                if (task != null && !task.isWorking()) {
                    return null;
                }
                GameHuaRongDaoLayout solveLayout = layout.copy(true);
                int[][] startBoard = solveLayout.pieceLocations();
                List<int[]> bfsPath = solveLayout.bfsSolve(task, startBoard);
                if (bfsPath == null || bfsPath.isEmpty()) {
                    MyBoxLog.console(layout.getId() + "\t" + "Failed");
                    continue;
                }
                MyBoxLog.console(layout.getId() + "\t" + bfsPath.size());
                exportSolutionXML(task, writer, layout, bfsPath, "\t");
                steps[i] = bfsPath.size();
            }
            writer.write("</HuaRongDaoSolutions>\n");
            writer.flush();
            writer.close();
            return steps;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return null;
        }
    }

    public static List<int[]> readSolution(FxTask task, int layoutId) {
        if (layoutId <= 0) {
            return null;
        }
        if (layoutId > CLASSIC) {
            return readCustomizedSolution(task, layoutId);
        } else {
            return readClassicSolution(task, layoutId);
        }
    }

    public static List<int[]> readClassicSolution(FxTask task, int layoutId) {
        return readSolution(task, classicSolutionsFile(), layoutId);
    }

    public static List<int[]> readCustomizedSolution(FxTask task, int layoutId) {
        return readSolution(task, customizedSolutionsFile(), layoutId);
    }

    public static List<int[]> readSolution(FxTask task, File file, int layoutId) {
        if (file == null || !file.exists()) {
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(fis);
            doc.getDocumentElement().normalize();

            NodeList solutionNodes = doc.getElementsByTagName("Solution");
            for (int i = 0; i < solutionNodes.getLength(); i++) {
                if (task != null && !task.isWorking()) {
                    return null;
                }
                Element solElem = (Element) solutionNodes.item(i);
                int idx = Integer.parseInt(solElem.getAttribute("layoutId"));
                if (idx == layoutId) {
                    return parseSolution(task, solElem);
                }
            }
            return null;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return null;
        }
    }

    public static List<int[]> parseSolution(FxTask task, Element solElem) {
        if (solElem == null) {
            return null;
        }
        try {
            NodeList moveNodes = solElem.getElementsByTagName("Move");
            List<int[]> path = new ArrayList<>();
            for (int p = 0; p < moveNodes.getLength(); p++) {
                if (task != null && !task.isWorking()) {
                    return null;
                }
                Element moveElem = (Element) moveNodes.item(p);
                int pid = Integer.parseInt(moveElem.getAttribute("pieceId"));
                int toRow = Integer.parseInt(moveElem.getAttribute("toRow"));
                int toCol = Integer.parseInt(moveElem.getAttribute("toCol"));
                path.add(new int[]{pid, toRow, toCol});
            }
            return path.isEmpty() ? null : path;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return null;
        }
    }

    public static Map<Integer, List<int[]>> readSolutions(FxTask task, File file) {
        if (file == null || !file.exists()) {
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(fis);
            doc.getDocumentElement().normalize();

            Map<Integer, List<int[]>> solutions = new HashMap<>();
            NodeList solutionNodes = doc.getElementsByTagName("Solution");
            for (int i = 0; i < solutionNodes.getLength(); i++) {
                if (task != null && !task.isWorking()) {
                    return null;
                }
                Element solElem = (Element) solutionNodes.item(i);
                int idx = Integer.parseInt(solElem.getAttribute("layoutId"));
                List<int[]> paths = parseSolution(task, solElem);
                if (paths != null) {
                    solutions.put(idx, paths);
                }
            }
            return solutions;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return null;
        }
    }

    public static boolean writeCustomizedLayouts(FxTask task, List<GameHuaRongDaoLayout> layouts, int[] steps) {
        return exportLayouts(task, customizedLayoutsFile(), layouts, steps);
    }

    public static List<GameHuaRongDaoLayout> updateCustomizedLayout(FxTask task, GameHuaRongDaoLayout layout) {
        if (layout == null) {
            return null;
        }
        try {
            List<GameHuaRongDaoLayout> layouts = customizedLayouts(task);
            if (layouts == null) {
                layouts = new ArrayList<>();
            }
            MyBoxLog.console(layouts.size());
            int id = layout.getId(), index = -1;
            MyBoxLog.console(id);
            if (id > 0) {
                for (int i = 0; i < layouts.size(); i++) {
                    GameHuaRongDaoLayout a = layouts.get(i);
                    if (a.getId() == id) {
                        index = i;
                        break;
                    }
                }
            }
            MyBoxLog.console(index);
            if (index < 0) {
                layout.setId(GameHuaRongDaoLayout.newCustomizedLayoutIndex());
                layouts.add(layout);
            } else {
                layouts.set(index, layout);
            }
            MyBoxLog.console(layout.getId());
            writeCustomizedLayouts(task, layouts, null);
            return layouts;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return null;
        }
    }

    public static boolean exportLayouts(FxTask task, File file, List<GameHuaRongDaoLayout> layouts, int[] steps) {
        if (file == null) {
            return false;
        }
        try (FileOutputStream fos = new FileOutputStream(file);
                OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<HuaRongDaoLayouts>\n");

            if (layouts == null || layouts.isEmpty()) {
                GameHuaRongDaoLayout.resetCustomizedLayoutIndex();
            } else {
                for (int i = 0; i < layouts.size(); i++) {
                    GameHuaRongDaoLayout layout = layouts.get(i);
                    if (task != null && !task.isWorking()) {
                        return false;
                    }
                    MyBoxLog.console(layout.getId());
                    writer.write("\t<Layout id=\"" + layout.getId() + "\" ");
                    int s = layout.getSteps();
                    MyBoxLog.console(s);
                    if (steps != null && i < steps.length) {
                        s = steps[i];
                    }
                    if (s > 0 || s == NO_SOLUTION) {
                        writer.write("steps=\"" + s + "\" ");
                        layout.setSteps(s);
                    }
                    writer.write(">\n");
                    writer.write("\t\t<NameCn>" + (layout.getzName() != null ? layout.getzName() : layout.getTitle())
                            + "</NameCn>\n");
                    writer.write("\t\t<NameEn>" + (layout.geteName() != null ? layout.geteName() : layout.getTitle())
                            + "</NameEn>\n");
                    writer.write("\t\t<Pieces>\n");

                    for (GameHuaRongDaoPiece piece : layout.getPieces()) {
                        if (task != null && !task.isWorking()) {
                            return false;
                        }
                        StringBuilder sb = new StringBuilder();
                        sb.append("\t\t\t<Piece ");
                        sb.append("id=\"").append(piece.getId()).append("\" ");
                        sb.append("width=\"").append(piece.getWidth()).append("\" ");
                        sb.append("height=\"").append(piece.getHeight()).append("\" ");
                        sb.append("row=\"").append(piece.getInitRow()).append("\" ");
                        sb.append("col=\"").append(piece.getInitCol()).append("\" ");
                        sb.append("/>\n");
                        writer.write(sb.toString());
                    }

                    writer.write("\t\t</Pieces>\n");
                    writer.write("\t</Layout>\n");
                }
            }
            writer.write("</HuaRongDaoLayouts>\n");
            writer.flush();
            return true;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return false;
        }
    }

    public static boolean writeCustomizedSolution(FxTask task, GameHuaRongDaoLayout layout, List<int[]> paths) {
        if (layout == null || paths == null || paths.isEmpty()) {
            return false;
        }
        return writeSolution(task, customizedSolutionsFile(), layout, paths);
    }

    public static boolean writeSolution(FxTask task, File file, GameHuaRongDaoLayout layout, List<int[]> paths) {
        if (file == null || layout == null || paths == null) {
            return false;
        }
        Map<Integer, List<int[]>> solutions = readSolutions(task, file);
        if (solutions == null) {
            solutions = new HashMap<>();
        }
        solutions.put(layout.getId(), paths);
        try (FileOutputStream fos = new FileOutputStream(file);
                OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<HuaRongDaoSolutions>\n");
            for (Integer id : solutions.keySet()) {
                if (task != null && !task.isWorking()) {
                    return false;
                }
                List<int[]> bfsPath = solutions.get(id);
                if (bfsPath == null || bfsPath.isEmpty()) {
                    continue;
                }
                exportSolutionXML(task, writer, layout, bfsPath, "\t");
            }
            writer.write("</HuaRongDaoSolutions>\n");
            writer.flush();
            return true;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return false;
        }
    }

    public static boolean exportPiecesXML(FxTask task, File file, GameHuaRongDaoLayout layout) {
        if (file == null || layout == null || layout.getPieces() == null) {
            return false;
        }
        try (FileOutputStream fos = new FileOutputStream(file);
                OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {

            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<Pieces layoutId=\"" + layout.getId() + "\" "
                    + "title=\"" + escapeXml(layout.getTitle()) + "\" " + ">\n");

            for (GameHuaRongDaoPiece piece : layout.getPieces()) {
                if (task != null && !task.isWorking()) {
                    return false;
                }
                StringBuilder sb = new StringBuilder();
                sb.append("  <Piece ");
                sb.append("id=\"").append(piece.getId()).append("\" ");
                sb.append("name=\"").append(escapeXml(piece.getName())).append("\" ");
                sb.append("width=\"").append(piece.getWidth()).append("\" ");
                sb.append("height=\"").append(piece.getHeight()).append("\" ");
                sb.append("initRow=\"").append(piece.getInitRow()).append("\" ");
                sb.append("initCol=\"").append(piece.getInitCol()).append("\" ");
                sb.append("color=\"").append(colorHex(piece.getColor() != null ? piece.getColor() : piece.getDefaultColor())).append("\" ");
                sb.append("currentRow=\"").append(piece.getCurrentRow()).append("\" ");
                sb.append("currentCol=\"").append(piece.getCurrentCol()).append("\" ");
                sb.append("/>\n");

                writer.write(sb.toString());
            }

            writer.write("</Pieces>\n");
            writer.flush();
            writer.close();

            return true;

        } catch (Exception e) {
            MyBoxLog.error(e);
            return false;
        }
    }

    public static boolean exportPiecesCSV(FxTask task, File file, GameHuaRongDaoLayout layout) {
        if (file == null || layout == null || layout.getPieces() == null) {
            return false;
        }
        try (FileOutputStream fos = new FileOutputStream(file);
                OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
            writer.write("# layout: " + layout.getId() + "  " + layout.getTitle() + "\n");
            writer.write("id,name,width,height,initRow,initCol,color,currentRow,currentCol\n");

            for (GameHuaRongDaoPiece piece : layout.getPieces()) {
                if (task != null && !task.isWorking()) {
                    return false;
                }
                StringBuilder sb = new StringBuilder();
                sb.append(piece.getId()).append(",");
                sb.append(escapeCsv(piece.getName())).append(",");
                sb.append(piece.getWidth()).append(",");
                sb.append(piece.getHeight()).append(",");
                sb.append(piece.getInitRow()).append(",");
                sb.append(piece.getInitCol()).append(",");
                sb.append(colorHex(piece.getColor() != null ? piece.getColor() : piece.getDefaultColor()));
                sb.append(piece.getCurrentRow()).append(",");
                sb.append(piece.getCurrentCol()).append(",");
                sb.append("\n");
                writer.write(sb.toString());
            }

            writer.flush();
            writer.close();

            return true;

        } catch (Exception e) {
            MyBoxLog.error(e);
            return false;
        }
    }

    public static boolean exportSolutionXML(FxTask task, File file, GameHuaRongDaoLayout layout, List<int[]> bfsPath) {
        if (file == null || layout == null || bfsPath == null || bfsPath.isEmpty()) {
            return false;
        }
        try (FileOutputStream fos = new FileOutputStream(file);
                OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            exportSolutionXML(task, writer, layout, bfsPath, "");

            return true;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return false;
        }
    }

    public static boolean exportSolutionXML(FxTask task, OutputStreamWriter writer,
            GameHuaRongDaoLayout layout, List<int[]> bfsPath, String indent) {
        if (writer == null || layout == null || bfsPath == null || bfsPath.isEmpty()) {
            return false;
        }
        try {
            writer.write(indent + "<Solution layoutId=\"" + layout.getId() + "\" "
                    + "title=\"" + escapeXml(layout.getTitle()) + "\" "
                    + "steps=\"" + bfsPath.size() + "\">\n");
            for (int pIdx = 0; pIdx < bfsPath.size(); pIdx++) {
                if (task != null && !task.isWorking()) {
                    return false;
                }
                int[] move = bfsPath.get(pIdx);
                if (move == null || move.length < 3) {
                    continue;
                }
                int pid = move[0];
                int toRow = move[1];
                int toCol = move[2];

                StringBuilder sb = new StringBuilder();
                sb.append(indent).append("\t<Move ");
                sb.append("step=\"").append(pIdx + 1).append("\" ");
                sb.append("pieceId=\"").append(pid).append("\" ");
                sb.append("toRow=\"").append(toRow).append("\" ");
                sb.append("toCol=\"").append(toCol).append("\"");
                sb.append("/>\n");

                writer.write(sb.toString());
            }

            writer.write(indent + "</Solution>\n");
            writer.flush();
            return true;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return false;
        }
    }

    public static boolean exportStepsXML(FxTask task, File file, GameHuaRongDaoLayout layout,
            List<GameHuaRongDaoStep> stepList) {
        if (file == null || layout == null || stepList == null || stepList.isEmpty()) {
            return false;
        }
        try (FileOutputStream fos = new FileOutputStream(file);
                OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {

            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<Steps layoutId=\"" + layout.getId() + "\" "
                    + "title=\"" + escapeXml(layout.getTitle()) + "\">\n");

            for (int i = 0; i < stepList.size(); i++) {
                if (task != null && !task.isWorking()) {
                    return false;
                }
                GameHuaRongDaoStep step = stepList.get(i);

                StringBuilder sb = new StringBuilder();
                sb.append("\t<Step ");
                sb.append("step=\"").append(step.getStepNumber()).append("\" ");
                sb.append("hand=\"").append(step.getHandNumber()).append("\" ");
                sb.append("pieceId=\"").append(step.getPieceId()).append("\" ");
                sb.append("name=\"").append(escapeXml(step.getName())).append("\" ");
                sb.append("direction=\"").append(escapeXml(step.getDirection())).append("\" ");
                sb.append("from=\"").append(escapeXml(step.getFrom())).append("\" ");
                sb.append("to=\"").append(escapeXml(step.getTo())).append("\" ");
                sb.append("fromRow=\"").append(step.getFromRow()).append("\" ");
                sb.append("fromCol=\"").append(step.getFromCol()).append("\" ");
                sb.append("toRow=\"").append(step.getToRow()).append("\" ");
                sb.append("toCol=\"").append(step.getToCol()).append("\" ");
                sb.append("/>\n");

                writer.write(sb.toString());
            }
            writer.write("</Steps>\n");
            writer.flush();
            writer.close();

            return true;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return false;
        }
    }

    private static String escapeXml(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    public static boolean exportSolutionCSV(FxTask task, File file, GameHuaRongDaoLayout layout, List<int[]> bfsPath) {
        if (file == null || layout == null || bfsPath == null || bfsPath.isEmpty()) {
            return false;
        }
        try (FileOutputStream fos = new FileOutputStream(file);
                OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {

            writer.write("# layout: " + layout.getId() + "  " + layout.getTitle() + "\n");
            writer.write("step,pid,toRow,toCol\n");

            for (int i = 0; i < bfsPath.size(); i++) {
                if (task != null && !task.isWorking()) {
                    return false;
                }
                int[] move = bfsPath.get(i);
                if (move == null || move.length < 3) {
                    continue;
                }
                int pid = move[0];
                int toRow = move[1];
                int toCol = move[2];

                StringBuilder line = new StringBuilder();
                line.append(i + 1).append(",");
                line.append(pid).append(",");
                line.append(toRow).append(",");
                line.append(toCol);
                line.append("\n");
                writer.write(line.toString());
            }
            writer.flush();
            writer.close();

            return true;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return false;
        }
    }

    public static boolean exportStepsCSV(FxTask task, File file, GameHuaRongDaoLayout layout,
            List<GameHuaRongDaoStep> stepList) {
        if (file == null || layout == null || stepList == null || stepList.isEmpty()) {
            return false;
        }
        try (FileOutputStream fos = new FileOutputStream(file);
                OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {

            writer.write("# layout: " + layout.getId() + "  " + layout.getTitle() + "\n");
            writer.write("step,hand,pieceId,name,direction,from,to,fromRow,fromCol,toRow,toCol\n");

            for (int i = 0; i < stepList.size(); i++) {
                if (task != null && !task.isWorking()) {
                    return false;
                }
                GameHuaRongDaoStep step = stepList.get(i);

                StringBuilder line = new StringBuilder();
                line.append(step.getStepNumber()).append(",");
                line.append(step.getHandNumber()).append(",");
                line.append(step.getPieceId()).append(",");
                line.append(step.getName()).append(",");
                line.append(step.getDirection()).append(",");
                line.append(escapeCsv(step.getFrom())).append(",");
                line.append(escapeCsv(step.getTo())).append(",");
                line.append(step.getFromRow()).append(",");
                line.append(step.getFromCol()).append(",");
                line.append(step.getToRow()).append(",");
                line.append(step.getToCol());

                line.append("\n");
                writer.write(line.toString());
            }
            writer.flush();
            writer.close();

            return true;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return false;
        }
    }

    private static String escapeCsv(String s) {
        if (s == null) {
            return "";
        }
        String val = s.replace("\"", "\"\"");
        if (val.contains(",") || val.contains("\"") || val.contains("\n") || val.contains("\r")) {
            val = "\"" + val + "\"";
        }
        return val;
    }

    public static boolean exportLayoutHTML(FxTask task, File file, GameHuaRongDaoLayout layout,
            List<GameHuaRongDaoStep> steps, Image snap) {
        if (file == null || layout == null) {
            return false;
        }
        String imageName = null;
        if (snap != null) {
            try {
                imageName = "snap-" + new Date().getTime() + ".jpg";
                String subPath = FileNameTools.prefix(file.getName());
                String path = file.getParent() + File.separator + subPath;
                (new File(path)).mkdirs();
                BufferedImage bufferedImage = SwingFXUtils.fromFXImage(snap, null);
                if (task != null && !task.isWorking()) {
                    return false;
                }
                String tfile = path + File.separator + imageName;
                ImageFileWriters.writeImageFile(task, bufferedImage, "jpg", tfile);
                if (task != null && !task.isWorking()) {
                    return false;
                }
                if (new File(tfile).exists()) {
                    imageName = tfile;
                } else {
                    imageName = null;
                }
            } catch (Exception e) {
                imageName = null;
            }
        }

        try (FileOutputStream fos = new FileOutputStream(file);
                OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
            StringBuilder sb = new StringBuilder(4096);

            String title = escapeHtml(message("GameHuaRongDao") + " - " + layout.getId() + " " + layout.getTitle());

            sb.append("<!DOCTYPE html>\n");
            sb.append("<html lang=\"").append(Languages.isChinese() ? "zh-CN" : "en").append("\">\n");
            sb.append("<head>\n");
            sb.append("<meta charset=\"UTF-8\">\n");
            sb.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n");
            sb.append("<title>").append(title).append("</title>\n");
            sb.append("<style>\n");
            sb.append("body{margin:0;padding:24px;background:#f6f1e7;color:#332211;font-family:Arial,'Microsoft YaHei',sans-serif;}\n");
            sb.append("h1{font-size:26px;margin:0 0 12px;}\n");
            sb.append(".meta{margin-bottom:18px;color:#664422;}\n");
            sb.append(".card{background:#fff;border:1px solid #d9c7ad;border-radius:12px;padding:18px;margin-bottom:18px;}\n");
            sb.append("h2{font-size:18px;margin:0 0 12px;}\n");
            sb.append("table{border-collapse:collapse;width:100%;font-size:14px;}\n");
            sb.append("th,td{border:1px solid #d9c7ad;padding:8px;text-align:center;}\n");
            sb.append("th{background:#f0e2c8;}\n");
            sb.append(".swatch{display:inline-block;width:18px;height:18px;border:1px solid #999;border-radius:4px;vertical-align:middle;margin-right:6px;}\n");
            sb.append("img{max-width:320px;border:1px solid #d9c7ad;border-radius:8px;background:#fff;}\n");
            sb.append(".placeholder{color:#888;padding:16px;border:1px dashed #ccc;border-radius:8px;text-align:center;}\n");
            sb.append("</style>\n");
            sb.append("</head>\n");
            sb.append("<body>\n");

            sb.append("<h1>").append(escapeHtml(title)).append("</h1>\n");

            sb.append("<h2>").append(message("CurrentStatus")).append("</h2>\n");

            if (imageName != null) {
                sb.append("<section class=\"card\">\n");
                sb.append("<div align=\"center\"><img src=\"")
                        .append(new File(imageName).toURI().toString())
                        .append("\"  style=\"max-width:70%;\" ></div>\n");
                sb.append("</section>\n");
            }

            sb.append("<section class=\"card\">\n");
            sb.append("<table>\n");
            sb.append("<thead><tr>");
            sb.append("<th>").append(message("ID")).append("</th>");
            sb.append("<th>").append(message("Name")).append("</th>");
            sb.append("<th>").append(message("Width")).append("</th>");
            sb.append("<th>").append(message("Height")).append("</th>");
            sb.append("<th>").append(message("InitRow")).append("</th>");
            sb.append("<th>").append(message("InitCol")).append("</th>");
            sb.append("<th>").append(message("Color")).append("</th>");
            sb.append("<th>").append(message("CurrentRow")).append("</th>");
            sb.append("<th>").append(message("CurrentCol")).append("</th>");
            sb.append("</tr></thead>\n");
            sb.append("<tbody>\n");

            GameHuaRongDaoPiece[] pieces = layout.getPieces();
            if (pieces != null) {
                for (GameHuaRongDaoPiece piece : pieces) {
                    if (task != null && !task.isWorking()) {
                        return false;
                    }
                    if (piece == null) {
                        continue;
                    }
                    Color color = piece.getColor() != null ? piece.getColor() : piece.getDefaultColor();
                    String colorHex = colorHex(color);
                    sb.append("<tr>");
                    sb.append("<td>").append(piece.getId()).append("</td>");
                    sb.append("<td>").append(escapeHtml(piece.getName())).append("</td>");
                    sb.append("<td>").append(piece.getWidth()).append("</td>");
                    sb.append("<td>").append(piece.getHeight()).append("</td>");
                    sb.append("<td>").append(piece.getInitRow()).append("</td>");
                    sb.append("<td>").append(piece.getInitCol()).append("</td>");
                    sb.append("<td><span class=\"swatch\" style=\"background:").append(colorHex).append("\"></span>");
                    sb.append(colorHex).append("</td>");
                    sb.append("<td>").append(piece.getCurrentRow()).append("</td>");
                    sb.append("<td>").append(piece.getCurrentCol()).append("</td>");
                    sb.append("</tr>\n");
                }
            }
            sb.append("</tbody>\n</table>\n</section>\n");

            if (steps != null && !steps.isEmpty()) {
                sb.append("<section class=\"card\">\n");
                sb.append("<h2>").append(message("Step")).append("</h2>\n");
                sb.append("<table>\n");
                sb.append("<thead><tr>");
                sb.append("<th>").append(message("Step")).append("</th>");
                sb.append("<th>").append(message("Handle")).append("</th>");
                sb.append("<th>").append(message("Name")).append("</th>");
                sb.append("<th>").append(message("Direction")).append("</th>");
                sb.append("<th>").append(message("From")).append("</th>");
                sb.append("<th>").append(message("To")).append("</th>");
                sb.append("</tr></thead>\n");
                sb.append("<tbody>\n");
                for (GameHuaRongDaoStep step : steps) {
                    if (task != null && !task.isWorking()) {
                        return false;
                    }
                    GameHuaRongDaoPiece piece = pieces[step.getPieceId()];
                    Color color = piece.getColor() != null ? piece.getColor() : piece.getDefaultColor();
                    String colorHex = colorHex(color);
                    sb.append("<tr>");
                    sb.append("<td>").append(step.getStepNumber()).append("</td>");
                    sb.append("<td>").append(step.getHandNumber()).append("</td>");
                    sb.append("<td style=\"color:").append(colorHex).append(";font-weight:bold;\">")
                            .append(escapeHtml(step.getName())).append("</td>");
                    sb.append("<td>").append(escapeHtml(step.getDirection())).append("</td>");
                    sb.append("<td>").append(escapeHtml(step.getFrom())).append("</td>");
                    sb.append("<td>").append(escapeHtml(step.getTo())).append("</td>");
                    sb.append("</tr>\n");
                }
                sb.append("</tbody>\n</table>\n");
                sb.append("</section>\n");
            }

            sb.append("<br><pre>\n")
                    .append(message("GameHuaRongDaoTips"))
                    .append("</pre>\n");

            sb.append("</body>\n</html>");
            writer.write(sb.toString());
        } catch (Exception e) {
            MyBoxLog.error(e);
            return false;
        }
        return true;
    }

    private static String escapeHtml(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    private static String colorHex(Color color) {
        if (color == null) {
            return "";
        }
        return String.format("#%02X%02X%02X",
                (int) Math.round(color.getRed() * 255),
                (int) Math.round(color.getGreen() * 255),
                (int) Math.round(color.getBlue() * 255));
    }

    public static boolean hasPieceOutOfBoard(GameHuaRongDaoPiece[] checkPieces) {
        if (checkPieces == null) {
            return false;
        }
        for (GameHuaRongDaoPiece p : checkPieces) {
            if (p.isOutOfBoard()) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasPieceOverlap(GameHuaRongDaoPiece[] checkPieces) {
        if (checkPieces == null) {
            return false;
        }
        int len = checkPieces.length;
        for (int i = 0; i < len; i++) {
            for (int j = i + 1; j < len; j++) {
                if (isOverlap(checkPieces[i], checkPieces[j])) {
                    return true;
                }
            }
        }
        return false;
    }

    /*
        get/set
     */
    public GameHuaRongDaoLayout setId(int id) {
        this.id = id;
        return this;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        if (title == null) {
            title = Languages.isChinese() ? zName : eName;
        }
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

    public String getzName() {
        return zName;
    }

    public GameHuaRongDaoLayout setzName(String zName) {
        this.zName = zName;
        return this;
    }

    public String geteName() {
        return eName;
    }

    public GameHuaRongDaoLayout seteName(String eName) {
        this.eName = eName;
        return this;
    }

    public int getSteps() {
        return steps;
    }

    public GameHuaRongDaoLayout setSteps(int steps) {
        this.steps = steps;
        return this;
    }

}
