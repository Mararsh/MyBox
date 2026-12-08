package mara.mybox.data;

/**
 * @Author Mara
 * @CreateDate 2026-11-26
 * @License Apache License Version 2.0
 *
 * Assisted by DouBao
 */
public class GameHuaRongDaoStep {

    private int pieceId, stepNumber, handNumber, fromRow, fromCol, toRow, toCol;
    private String name, direction, from, to;

    public GameHuaRongDaoStep copy() {
        GameHuaRongDaoStep step = new GameHuaRongDaoStep();
        step.setPieceId(pieceId).setName(name)
                .setStepNumber(stepNumber).setHandNumber(handNumber)
                .setDirection(direction)
                .setFromRow(fromRow).setFromCol(fromCol).setFrom(from)
                .setToRow(toRow).setToCol(toCol).setTo(to);
        return step;
    }

    public String info() {
        return stepNumber + "\t" + handNumber + "\t" + name + "\t"
                + direction + "\t" + from + " --> " + to;
    }

    /*
        get/set
     */
    public int getPieceId() {
        return pieceId;
    }

    public GameHuaRongDaoStep setPieceId(int pieceId) {
        this.pieceId = pieceId;
        return this;
    }

    public int getStepNumber() {
        return stepNumber;
    }

    public GameHuaRongDaoStep setStepNumber(int stepNumber) {
        this.stepNumber = stepNumber;
        return this;
    }

    public int getHandNumber() {
        return handNumber;
    }

    public GameHuaRongDaoStep setHandNumber(int handNumber) {
        this.handNumber = handNumber;
        return this;
    }

    public int getFromRow() {
        return fromRow;
    }

    public GameHuaRongDaoStep setFromRow(int fromRow) {
        this.fromRow = fromRow;
        return this;
    }

    public int getFromCol() {
        return fromCol;
    }

    public GameHuaRongDaoStep setFromCol(int fromCol) {
        this.fromCol = fromCol;
        return this;
    }

    public int getToRow() {
        return toRow;
    }

    public GameHuaRongDaoStep setToRow(int toRow) {
        this.toRow = toRow;
        return this;
    }

    public int getToCol() {
        return toCol;
    }

    public GameHuaRongDaoStep setToCol(int toCol) {
        this.toCol = toCol;
        return this;
    }

    public String getName() {
        return name;
    }

    public GameHuaRongDaoStep setName(String name) {
        this.name = name;
        return this;
    }

    public String getDirection() {
        return direction;
    }

    public GameHuaRongDaoStep setDirection(String direction) {
        this.direction = direction;
        return this;
    }

    public String getFrom() {
        return from;
    }

    public GameHuaRongDaoStep setFrom(String from) {
        this.from = from;
        return this;
    }

    public String getTo() {
        return to;
    }

    public GameHuaRongDaoStep setTo(String to) {
        this.to = to;
        return this;
    }

}
