package model.impl;

import model.Element;
import model.Plane;
import random.RandomGenerator;
import random.RandomParameter;

import java.text.DecimalFormat;
import java.util.*;

public class Process extends Element {
    private final RandomParameter waitedPlaneIncome;
    private final RandomParameter nonWaitedPlaneIncome;
    private final RandomParameter refuelOutcome;
    private final int amountOfLanes;
    private final Queue<Event> eventQueue;
    private final Set<Plane> processingPlanes;
    private final Queue<Plane> queue;
    private double incomeForWaiting, incomeForNonWaiting, totalOutcome;
    private int failures, waitedProcessed, nonWaitedProcessed, refuels;
    private double averageQueueLength, averageWorkload;
    private final int initialAmountOfLanes;
    private final int costPerAdditionalLane;
    private int amountOfMeasurements;
    private double averagePaybackTime;
    private double standardDeviationPaybackTime;
    private double measurementTime;

    private final Random random = new Random();

    public enum EventType {
        REFUEL, FAILURE, PROCESSED
    }

    public record Event(Plane plane, EventType eventType, double time) {}

    public Process(String name, RandomParameter randomParameter, RandomParameter waitedPlaneIncome, RandomParameter nonWaitedPlaneIncome,
                   RandomParameter refuelOutcome, int amountOfLanes, int initialAmountOfLanes, int costPerAdditionalLane, boolean displayLogs, Element nextElement) {
        super(name, randomParameter, displayLogs, nextElement);
        this.waitedPlaneIncome = waitedPlaneIncome;
        this.nonWaitedPlaneIncome = nonWaitedPlaneIncome;
        this.refuelOutcome = refuelOutcome;
        this.amountOfLanes = amountOfLanes;
        eventQueue = new PriorityQueue<>(amountOfLanes, (e1, e2) -> {
            int cmp = Double.compare(e1.time(), e2.time());
            if (cmp != 0) return cmp;
            return random.nextBoolean() ? -1 : 1;
        });
        processingPlanes = new HashSet<>(amountOfLanes);
        this.initialAmountOfLanes = initialAmountOfLanes;
        this.costPerAdditionalLane = costPerAdditionalLane;
        queue = new LinkedList<>();
    }

    @Override
    public void in(double inStartTime, Plane plane) {
        if (processingPlanes.size() < amountOfLanes) {
            state = State.PROCESSING;
            processingPlanes.add(plane);
            eventQueue.add(new Event(plane, EventType.PROCESSED, inStartTime + getDelay()));
        } else {
            plane.setHasWaited(true);
            queue.add(plane);
            eventQueue.add(new Event(plane, EventType.REFUEL, plane.getRefuelingTime()));
            eventQueue.add(new Event(plane, EventType.FAILURE, plane.getFailureTime()));
        }
    }

    @Override
    public void out() {
        Event event = eventQueue.poll();
        Plane plane = event.plane();
        if (displayLogs) {
            System.out.println("Event " + event.eventType() + " for plane " + plane.getName());
        }
        if (event.eventType() == EventType.PROCESSED) {
            eventQueue.removeIf(e -> e.plane().equals(plane));
            if (plane.hasWaited()) {
                ++waitedProcessed;
                incomeForWaiting += RandomGenerator.random(waitedPlaneIncome);
            } else {
                ++nonWaitedProcessed;
                incomeForNonWaiting += RandomGenerator.random(nonWaitedPlaneIncome);
            }
            processingPlanes.remove(plane);
            if (!queue.isEmpty()) {
                Plane nextPlane = queue.poll();
                if (nextPlane.getCreationTime() == currentTime) {
                    nextPlane.setHasWaited(false);
                }
                processingPlanes.add(nextPlane);
                eventQueue.removeIf(e -> e.plane().equals(nextPlane));
                eventQueue.add(new Event(nextPlane, EventType.PROCESSED, currentTime + getDelay()));
            } else if (processingPlanes.isEmpty()) {
                state = State.FREE;
            }
            super.out();
            Optional.ofNullable(nextElement).ifPresent(element -> element.in(currentTime, plane));
        } else if (event.eventType() == EventType.REFUEL) {
            if (queue.contains(plane)) {
                ++refuels;
                totalOutcome += RandomGenerator.random(refuelOutcome);
            }
        } else {
            if (queue.contains(plane)) {
                ++failures;
                queue.remove(plane);
            }
        }
    }

    @Override
    public void printInfo() {
        if (displayLogs) {
            super.printInfo();
            System.out.println("processing = " + processingPlanes.size() + "; queue = " + queue.size() + "; failure = " + failures);
            System.out.println("======================");
        }
    }

    @Override
    public void printResult() {
        System.out.println("\n======================");
        super.printResult();

        DecimalFormat df = new DecimalFormat("#,##0.###");
        df.setGroupingUsed(true);

        System.out.println("Non-waiting processed = " + nonWaitedProcessed);
        System.out.println("Waited processed = " + waitedProcessed);
        System.out.println("Refuels = " + refuels);
        System.out.println("Failures = " + failures);

        System.out.println("Failure probability = " + (double) failures / (amountOfProcessed + failures));
        System.out.println("Mean length of queue = " + df.format(averageQueueLength / currentTime));
        System.out.println("Mean workload = " + df.format(averageWorkload / currentTime));
        System.out.println("Mean waiting time = " + df.format(averageQueueLength / (amountOfProcessed + failures)));
        System.out.println("Income for waiting planes = " + df.format(incomeForWaiting));
        System.out.println("Income for non waiting planes = " + df.format(incomeForNonWaiting));
        System.out.println("Total income = " + df.format(getTotalIncome()));
        System.out.println("Total outcome = " + df.format(totalOutcome));
        System.out.println("Clear income = " + df.format(getClearIncome()));
        System.out.println("Amount of additional lanes = " + getAmountOfAdditionalLanes());
        System.out.println("Payback time of additional lanes = " + df.format(getPaybackTime()));
        System.out.println("Average Payback time of additional lanes = " + df.format(getAveragePaybackTime()));
        System.out.println("======================");
    }

    public double getAveragePaybackTime() {
        return averagePaybackTime / (measurementTime);
    }

    public double getStandardDeviationPaybackTime() {
        return standardDeviationPaybackTime / (measurementTime * (amountOfMeasurements - 1));
    }

    public int getAmountOfAdditionalLanes() {
        return amountOfLanes - initialAmountOfLanes;
    }

    public double getClearIncome() {
        return getTotalIncome() - totalOutcome;
    }

    public double getTotalIncome() {
        return incomeForNonWaiting + incomeForWaiting;
    }

    public double getPaybackTime() {
        return getAmountOfAdditionalLanes() * costPerAdditionalLane / ((getClearIncome() / currentTime) * 365 * 24 * 60);
    }

    @Override
    public void trackStatistics(double timeShift) {
        averageQueueLength += queue.size() * timeShift;
        averageWorkload += processingPlanes.size() * timeShift;
        if (currentTime > 0 && getClearIncome() > 0) {
            ++amountOfMeasurements;
            measurementTime += timeShift;
            averagePaybackTime += getPaybackTime() * timeShift;
            standardDeviationPaybackTime += Math.pow(getPaybackTime() - getAveragePaybackTime(), 2) * timeShift;
        }
    }

    @Override
    public double getTimeOfNextEvent() {
        Event event = eventQueue.peek();
        if (event == null) {
            return Double.MAX_VALUE;
        }
        return event.time();
    }
}
