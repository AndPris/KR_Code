package model;

import random.RandomGenerator;
import random.RandomParameter;

public abstract class Element {
    protected final String name;
    protected double currentTime;
    protected int amountOfProcessed;
    protected State state;
    protected final Element nextElement;
    private final RandomParameter randomParameter;
    protected final boolean displayLogs;

    public enum State {
        FREE, PROCESSING
    }

    public Element(String name, RandomParameter randomParameter, boolean displayLogs, Element nextElement) {
        this.name = name;
        this.randomParameter = randomParameter;
        this.displayLogs = displayLogs;
        this.nextElement = nextElement;
        currentTime = 0.0;
        state = State.FREE;
    }

    protected final double getDelay() {
        return RandomGenerator.random(randomParameter);
    }

    public void in(double inStartTime, Plane plane) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public void out() {
        ++amountOfProcessed;
    }

    public void trackStatistics(double timeShift) {
    }

    public void printResult() {
        System.out.println(name + ": processed = " + amountOfProcessed);
    }

    public void printInfo() {
        if (displayLogs) {
            System.out.println("Name: " + name + ": state = " + state + "; processed = " + amountOfProcessed + "; tnext = " + getTimeOfNextEvent());
        }
    }

    public abstract double getTimeOfNextEvent();

    public String getName() {
        return name;
    }

    public void setCurrentTime(double currentTime) {
        this.currentTime = currentTime;
    }
}
