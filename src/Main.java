import model.Model;
import model.impl.Create;
import model.impl.Process;
import random.RandomParameter;

import java.util.ArrayList;
import java.util.List;

import static random.Distribution.*;

public class Main {
    private static final RandomParameter PLANE_GENERATION_PARAMETER = new RandomParameter(EXPONENTIAL, 6, 0);
    private static final RandomParameter PLANE_REFUEL_TIME = new RandomParameter(UNIFORM, 70, 10);
    private static final RandomParameter PLANE_FAILURE_TIME = new RandomParameter(NONE, 140, 0);
    private static final RandomParameter PLANE_PROCESSING_TIME = new RandomParameter(NONE, 35, 0);
    private static final RandomParameter WAITED_PLANE_INCOME = new RandomParameter(UNIFORM, 1500, 100);
    private static final RandomParameter NON_WAITED_PLANE_INCOME = new RandomParameter(NONE, 2000, 0);
    private static final RandomParameter REFUEL_COST = new RandomParameter(UNIFORM, 1000, 200);
    private static final int AMOUNT_OF_ADDITIONAL_LANES = 3;
    private static final int INITIAL_AMOUNT_OF_LANES = 2;
    private static final int COST_PER_ADDITIONAL_LANE = 3_000_000;
    private static final boolean DISPLAY_LOGS = false;

    private static final double EPSILON = 0.01;
    private static final int TESTS = 4;
    private static final double INITIAL_SIMULATION_TIME = 1 * 24 * 60;
    private static final double SIMULATION_TIME_STEP = 5 * 24 * 60;

    public static void main(String[] args) {
        long start = System.currentTimeMillis();
        double simulationTime = INITIAL_SIMULATION_TIME;
        while (!test(simulationTime)) {
            simulationTime += SIMULATION_TIME_STEP;
        }
        System.out.println("Перехідний період: " + simulationTime);
        System.out.println("Time taken: " + (System.currentTimeMillis() - start));
    }

    private static boolean test(double simulationTime) {
        List<Double> averagePaybackTimes = new ArrayList<>();
        for (int i = 0; i < TESTS; i++) {
            int amountOfLanes = INITIAL_AMOUNT_OF_LANES + AMOUNT_OF_ADDITIONAL_LANES;
            Model m = getModel(
                    "PROCESS_" + AMOUNT_OF_ADDITIONAL_LANES + "_" + amountOfLanes,
                    "CREATE_" + AMOUNT_OF_ADDITIONAL_LANES + "_" + amountOfLanes,
                    "Model_" + AMOUNT_OF_ADDITIONAL_LANES + "_" + amountOfLanes);
            m.simulate(simulationTime);
            averagePaybackTimes.add(m.getAveragePaybackTime());
        }
        System.out.println(averagePaybackTimes);
        for(int i = 0; i < averagePaybackTimes.size() - 1; i++) {
            for(int j = i+1; j < averagePaybackTimes.size(); j++) {
                if (Math.abs(averagePaybackTimes.get(i) - averagePaybackTimes.get(j)) > EPSILON) {
                    return false;
                }
            }
        }
        return true;
    }

    private static Model getModel(String processName, String createName, String modelName) {
        int amountOfLanes = INITIAL_AMOUNT_OF_LANES + AMOUNT_OF_ADDITIONAL_LANES;

        Process process = new Process(processName,
                PLANE_PROCESSING_TIME,
                WAITED_PLANE_INCOME,
                NON_WAITED_PLANE_INCOME,
                REFUEL_COST,
                amountOfLanes,
                INITIAL_AMOUNT_OF_LANES,
                COST_PER_ADDITIONAL_LANE,
                DISPLAY_LOGS,
                null);
        Create create = new Create(createName,
                PLANE_GENERATION_PARAMETER,
                PLANE_REFUEL_TIME,
                PLANE_FAILURE_TIME,
                DISPLAY_LOGS,
                process);

        return new Model(modelName, List.of(create, process), DISPLAY_LOGS);
    }
}
