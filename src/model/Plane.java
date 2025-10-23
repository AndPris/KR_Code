package model;

import java.util.Objects;

public class Plane {
    private final String name;
    private final double creationTime;
    private final double refuelingTime;
    private final double failureTime;
    private boolean hasWaited;

    public Plane(String name, double creationTime, double refuelingTime, double failureTime) {
        this.name = name;
        this.creationTime = creationTime;
        this.refuelingTime = refuelingTime;
        this.failureTime = failureTime;
    }

    public String getName() {
        return name;
    }

    public double getCreationTime() {
        return creationTime;
    }

    public double getRefuelingTime() {
        return refuelingTime;
    }

    public double getFailureTime() {
        return failureTime;
    }

    public void setHasWaited(boolean hasWaited) {
        this.hasWaited = hasWaited;
    }

    public boolean hasWaited() {
        return hasWaited;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Plane plane)) return false;
        return Objects.equals(name, plane.name);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }

    @Override
    public String toString() {
        return "name='" + name + '\'' +
                ", refuelingTime=" + refuelingTime +
                ", failureTime=" + failureTime;
    }
}
