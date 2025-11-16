package com.windviz.geo;

/**
 * Источник "поля ветра" на входе: скорость и направление ветра
 * из метео-API или заданные пользователем.
 */
public class WindFieldSource {

    private double speed;     // м/с
    private double direction; // градусы, от севера по часовой
    private String sourceName;
    private double referenceHeight; // высота метеодатчика (м)

    public WindFieldSource(double speed, double direction) {
        this(speed, direction, "User input", 10.0);
    }

    public WindFieldSource(double speed, double direction, String sourceName, double referenceHeight) {
        this.speed = speed;
        this.direction = direction;
        this.sourceName = sourceName;
        this.referenceHeight = referenceHeight;
    }

    public double getSpeed() {
        return speed;
    }

    public double getDirection() {
        return direction;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public void setDirection(double direction) {
        this.direction = direction;
    }

    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    public double getReferenceHeight() {
        return referenceHeight;
    }

    public void setReferenceHeight(double referenceHeight) {
        this.referenceHeight = referenceHeight;
    }
}
