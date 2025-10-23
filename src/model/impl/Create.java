package model.impl;

import model.Element;
import model.Plane;
import random.RandomGenerator;
import random.RandomParameter;

import java.util.Optional;

public class Create extends Element {
    private double timeOfNextEvent;
    private final RandomParameter refuelRandomParameter;
    private final RandomParameter failureRandomParameter;

    private static int nextPlainId = 1;

    public Create(String name, RandomParameter generationRandomParameter, RandomParameter refuelRandomParameter,
                  RandomParameter failureRandomParameter, boolean displayLogs, Element nextElement) {
        super(name, generationRandomParameter, displayLogs, nextElement);
        this.refuelRandomParameter = refuelRandomParameter;
        this.failureRandomParameter = failureRandomParameter;
    }

    @Override
    public void out() {
        Plane plane = new Plane("Plane " + nextPlainId++, currentTime,currentTime + RandomGenerator.random(refuelRandomParameter), currentTime + RandomGenerator.random(failureRandomParameter));
        if (displayLogs) {
            System.out.println("Created plane " + plane);
        }
        timeOfNextEvent = currentTime + getDelay();
        super.out();
        Optional.ofNullable(nextElement).ifPresent(element -> element.in(currentTime, plane));
    }

    @Override
    public void printInfo() {
        super.printInfo();
        if (displayLogs) {
            System.out.println("======================");
        }
    }

    @Override
    public double getTimeOfNextEvent() {
        return timeOfNextEvent;
    }
}
