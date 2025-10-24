package model;

import model.impl.Process;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Model {
    private final String name;
    private double timeOfNextEvent, currentTime;
    private final List<Element> elements;
    private final boolean displayLogs;

    public Model(String name, List<Element> elements, boolean displayLogs) {
        this.name = name;
        this.elements = elements;
        this.displayLogs = displayLogs;
    }

    public void simulate(double simulationTime) {
        while (currentTime < simulationTime) {
            chooseNextEvent();
            trackStatistics();
            shiftTime();
            performAction();
            displayInfo();
        }
    }

    private void chooseNextEvent() {
        Element nextElementToAct = null;
        timeOfNextEvent = Double.MAX_VALUE;
        for (Element element : elements) {
            if (element.getTimeOfNextEvent() < timeOfNextEvent) {
                timeOfNextEvent = element.getTimeOfNextEvent();
                nextElementToAct = element;
            }
        }
        if (displayLogs) {
            System.out.println("It's time for event in " + nextElementToAct.getName() + ", time = " + timeOfNextEvent);
        }
    }

    private void trackStatistics() {
        elements.forEach(element -> element.trackStatistics(timeOfNextEvent - currentTime));
    }

    private void shiftTime() {
        currentTime = timeOfNextEvent;
        elements.forEach(element -> element.setCurrentTime(currentTime));
    }

    private void performAction() {
        List<Element> elementsToAct = new ArrayList<>(elements.stream()
                .filter(element -> element.getTimeOfNextEvent() == currentTime)
                .toList());
        Collections.shuffle(elementsToAct);
        elementsToAct.forEach(Element::out);
    }

    private void displayInfo() {
        if (displayLogs) {
            System.out.println();
            elements.forEach(Element::printInfo);
            System.out.println();
        }
    }

    public void displayStatistics() {
        System.out.println(name + ": ");
        elements.forEach(Element::printResult);
    }

    public double getPaybackTime() {
        for (Element element : elements) {
            if (element instanceof Process) {
                return ((Process) element).getPaybackTime();
            }
        }
        return 0;
    }

    public double getAveragePaybackTime() {
        for (Element element : elements) {
            if (element instanceof Process) {
                return ((Process) element).getAveragePaybackTime();
            }
        }
        return 0;
    }

    public List<Double> getPaybackTimes() {
        for (Element element : elements) {
            if (element instanceof Process) {
                return ((Process) element).getPaybackTimes();
            }
        }
        return Collections.emptyList();
    }

    public List<Double> getTimeShifts() {
        for (Element element : elements) {
            if (element instanceof Process) {
                return ((Process) element).getTimeShifts();
            }
        }
        return Collections.emptyList();
    }
}
