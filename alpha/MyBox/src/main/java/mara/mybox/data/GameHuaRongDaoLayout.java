package mara.mybox.data;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import static mara.mybox.data.GameHuaRongDaoPiece.pieceHeight;
import static mara.mybox.data.GameHuaRongDaoPiece.pieceName;
import static mara.mybox.data.GameHuaRongDaoPiece.pieceWidth;
import mara.mybox.dev.MyBoxLog;
import mara.mybox.fxml.FxFileTools;
import mara.mybox.fxml.FxTask;
import mara.mybox.value.Languages;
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
    public static final int WIN_ROW = 3, WIN_COL = 1;

    private int id;
    private String title;
    private GameHuaRongDaoPiece[] pieces;
    private List<GameHuaRongDaoStep> solution;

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

    @Override
    public String toString() {
        return title;
    }

    public GameHuaRongDaoLayout copy(boolean init) {
        GameHuaRongDaoLayout layout = new GameHuaRongDaoLayout()
                .setTitle(title).setId(id);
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


    /*
        static
     */
    public static File layoutsFile() {
        return FxFileTools.getInternalFile("/data/examples/GameHuaRongDaoLayouts.xml",
                "data", "GameHuaRongDaoLayouts.xml");
    }

    public static GameHuaRongDaoLayout layoutByIndex(int index) {
        GameHuaRongDaoLayout result = null;
        try (BufferedInputStream inputStream = new BufferedInputStream(new FileInputStream(layoutsFile()))) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(inputStream);
            doc.getDocumentElement().normalize();

            NodeList layoutNodes = doc.getElementsByTagName("Layout");
            int realIndex = Math.clamp(index, 0, layoutNodes.getLength() - 1);
            Element layoutElem = (Element) layoutNodes.item(realIndex);
            result = parseLayout(layoutElem);
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
        return result;
    }

    public static GameHuaRongDaoLayout layoutById(int layoutId) {
        try (BufferedInputStream inputStream = new BufferedInputStream(new FileInputStream(layoutsFile()))) {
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
                    return parseLayout(layoutElem);
                }
            }
            MyBoxLog.info("未找到layout id=" + layoutId);
            return null;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return null;
        }
    }

    public static List<GameHuaRongDaoLayout> defaultLayouts() {
        List<GameHuaRongDaoLayout> layouts = new ArrayList<>();
        try (BufferedInputStream inputStream = new BufferedInputStream(new FileInputStream(layoutsFile()))) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(inputStream);
            doc.getDocumentElement().normalize();

            NodeList layoutNodes = doc.getElementsByTagName("Layout");
            for (int i = 0; i < layoutNodes.getLength(); i++) {
                Element layoutElem = (Element) layoutNodes.item(i);
                GameHuaRongDaoLayout layout = parseLayout(layoutElem);
                if (layout != null) {
                    layouts.add(layout);
                }
            }
        } catch (Exception e) {
            MyBoxLog.error(e);
        }
        return layouts;
    }

    private static GameHuaRongDaoLayout parseLayout(Element layoutElem) {
        try {
            String nameCn = layoutElem.getElementsByTagName("NameCn").item(0).getTextContent().trim();
            String nameEn = layoutElem.getElementsByTagName("NameEn").item(0).getTextContent().trim();
            GameHuaRongDaoLayout layout = new GameHuaRongDaoLayout(Languages.isChinese() ? nameCn : nameEn);

            String layoutIdRaw = layoutElem.getAttribute("id").trim();
            layout.setId(Integer.parseInt(layoutIdRaw));

            NodeList pieceNodes = layoutElem.getElementsByTagName("Piece");
            for (int p = 0; p < pieceNodes.getLength(); p++) {
                Element pieceElem = (Element) pieceNodes.item(p);

                String idRaw = pieceElem.getAttribute("id").trim();
                String rowRaw = pieceElem.getAttribute("row").trim();
                String colRaw = pieceElem.getAttribute("col").trim();
                String wRaw = pieceElem.getAttribute("w").trim();
                String hRaw = pieceElem.getAttribute("h").trim();

                int pid = Integer.parseInt(idRaw);
                int row = Integer.parseInt(rowRaw);
                int col = Integer.parseInt(colRaw);

                int w = pieceWidth(pid);
                if (!wRaw.isBlank()) {
                    w = Integer.parseInt(wRaw);
                }
                int h = pieceHeight(pid);
                if (!hRaw.isBlank()) {
                    h = Integer.parseInt(hRaw);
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

    public static boolean canMove(GameHuaRongDaoPiece[] pieces, GameHuaRongDaoPiece p, int newRow, int newCol) {
        int pHeight = p.getHeight();
        int pWidth = p.getWidth();
        if (newRow < 0 || newCol < 0 || newRow + pHeight > ROW || newCol + pWidth > COL) {
            return false;
        }
        for (GameHuaRongDaoPiece other : pieces) {
            if (other.getId() == p.getId()) {
                continue;
            }
            int oRow = other.getCurrentRow();
            int oCol = other.getCurrentCol();
            int oH = other.getHeight();
            int oW = other.getWidth();
            boolean noOverlap
                    = (newRow + pHeight <= oRow)
                    || (oRow + oH <= newRow)
                    || (newCol + pWidth <= oCol)
                    || (oCol + oW <= newCol);
            if (!noOverlap) {
                return false;
            }
        }
        return true;
    }

    public static boolean isWin(int[][] pieces) {
        if (pieces == null) {
            return false;
        }
        int[] cao = pieces[0];
        return cao[1] == WIN_ROW && cao[2] == WIN_COL;
    }

    public static boolean canMove(int[][] pieces, int pid, int newRow, int newCol) {
        int pHeight = pieceHeight(pid);
        int pWidth = pieceWidth(pid);
        if (newRow < 0 || newCol < 0 || newRow + pHeight > ROW || newCol + pWidth > COL) {
            return false;
        }
        for (int[] piece : pieces) {
            int otherId = piece[0];
            if (otherId == pid) {
                continue;
            }
            int oRow = piece[1];
            int oCol = piece[2];
            int oHeight = pieceHeight(otherId);
            int oWidth = pieceWidth(otherId);

            boolean noOverlap
                    = (newRow + pHeight <= oRow)
                    || (oRow + oHeight <= newRow)
                    || (newCol + pWidth <= oCol)
                    || (oCol + oWidth <= newCol);
            if (!noOverlap) {
                return false;
            }
        }
        return true;
    }

    static class BfsNode {

        int[][] state;
        List<int[]> path;

        BfsNode(int[][] s, List<int[]> p) {
            state = s;
            path = p;
        }
    }

    public static List<int[]> bfsSolve(FxTask task, int[][] startPieces) {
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
                        task.setInfo(pieceName(pid) + " " + row + "," + col + "  --->  " + newRow + "," + newCol);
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

    public static boolean solveAllLayouts(FxTask task, File file) {
        List<GameHuaRongDaoLayout> allLayouts = defaultLayouts();
        if (allLayouts == null || allLayouts.isEmpty() || file == null) {
            return false;
        }
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("AllSolutions");
            doc.appendChild(root);

            for (GameHuaRongDaoLayout originLayout : allLayouts) {
                if (task != null && !task.isWorking()) {
                    return false;
                }
                try {
                    GameHuaRongDaoLayout solveLayout = originLayout.copy(true);
                    int[][] startBoard = solveLayout.pieceLocations();
                    List<int[]> bfsPath = bfsSolve(task, startBoard);

                    Element solutionElem = doc.createElement("Solution");
                    solutionElem.setAttribute("layoutIndex", String.valueOf(originLayout.getId()));
                    solutionElem.setAttribute("title", originLayout.getTitle());

                    if (bfsPath != null && !bfsPath.isEmpty()) {
                        for (int[] move : bfsPath) {
                            if (move == null || move.length < 3) {
                                continue;
                            }
                            int pid = move[0];
                            int toRow = move[1];
                            int toCol = move[2];
                            Element moveElem = doc.createElement("Move");
                            moveElem.setAttribute("pid", String.valueOf(pid));
                            moveElem.setAttribute("toRow", String.valueOf(toRow));
                            moveElem.setAttribute("toCol", String.valueOf(toCol));
                            solutionElem.appendChild(moveElem);
                        }
                        if (task != null) {
                            task.setInfo(originLayout.getTitle() + "   求解成功，步数:" + bfsPath.size());
                        }
                    } else {
                        if (task != null) {
                            task.setInfo(originLayout.getTitle() + "   无解");
                        }
                    }
                    root.appendChild(solutionElem);
                } catch (Exception e) {
                    MyBoxLog.error(originLayout.getTitle() + "求解异常 " + e.toString());
                }
            }

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF‑8");
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent‑amount", "2");

            try (FileOutputStream fos = new FileOutputStream(file)) {
                transformer.transform(new DOMSource(doc), new StreamResult(fos));
            }
            return true;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return false;
        }
    }

    public static File solutionsFile() {
        return FxFileTools.getInternalFile("/data/examples/GameHuaRongDaoSolutions.xml",
                "data", "GameHuaRongDaoSolutions.xml");
    }

    public static List<int[]> getSolution(FxTask task, int layoutIndex) {
        try (FileInputStream fis = new FileInputStream(solutionsFile())) {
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
                int idx = Integer.parseInt(solElem.getAttribute("layoutIndex"));
                if (idx != layoutIndex) {
                    continue;
                }
                NodeList moveNodes = solElem.getElementsByTagName("Move");
                List<int[]> path = new ArrayList<>();
                for (int p = 0; p < moveNodes.getLength(); p++) {
                    if (task != null && !task.isWorking()) {
                        return null;
                    }
                    Element moveElem = (Element) moveNodes.item(p);
                    int pid = Integer.parseInt(moveElem.getAttribute("pid"));
                    int toRow = Integer.parseInt(moveElem.getAttribute("toRow"));
                    int toCol = Integer.parseInt(moveElem.getAttribute("toCol"));
                    path.add(new int[]{pid, toRow, toCol});
                }
                return path.isEmpty() ? null : path;
            }
            return null;
        } catch (Exception e) {
            MyBoxLog.error(e);
            return null;
        }
    }

    public static boolean exportSolutionXML(FxTask task, File file, GameHuaRongDaoLayout layout, List<int[]> bfsPath) {
        if (file == null || layout == null || bfsPath == null || bfsPath.isEmpty()) {
            return false;
        }
        try (FileOutputStream fos = new FileOutputStream(file);
                OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {

            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            writer.write("<BfsPathResult layoutId=\"" + layout.getId() + "\" "
                    + "title=\"" + escapeXml(layout.getTitle()) + "\">\n");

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
                sb.append("\t<Move ");
                sb.append("step=\"").append(pIdx + 1).append("\" ");
                sb.append("pieceId=\"").append(pid).append("\" ");
                sb.append("toRow=\"").append(toRow).append("\" ");
                sb.append("toCol=\"").append(toCol).append("\"");
                sb.append("/>\n");

                writer.write(sb.toString());
            }

            writer.write("</BfsPathResult>\n");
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
            writer.write("<StepRecordsResult layoutId=\"" + layout.getId() + "\" "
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
            writer.write("</StepRecordsResult>\n");
            writer.flush();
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
        // 如果含有逗号、双引号、换行，包裹双引号
        if (val.contains(",") || val.contains("\"") || val.contains("\n") || val.contains("\r")) {
            val = "\"" + val + "\"";
        }
        return val;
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

    public List<GameHuaRongDaoStep> getSolution() {
        return solution;
    }

    public GameHuaRongDaoLayout setSolution(List<GameHuaRongDaoStep> solution) {
        this.solution = solution;
        return this;
    }

}
