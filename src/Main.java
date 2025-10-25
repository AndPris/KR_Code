import model.Model;
import model.impl.Create;
import model.impl.Process;
import random.RandomParameter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static random.Distribution.*;

public class Main {
    private static final RandomParameter PLANE_GENERATION_PARAMETER = new RandomParameter(EXPONENTIAL, 6, 0);
    private static final RandomParameter PLANE_REFUEL_TIME = new RandomParameter(UNIFORM, 70, 10);
    private static final RandomParameter PLANE_FAILURE_TIME = new RandomParameter(NONE, 140, 0);
    private static final RandomParameter PLANE_PROCESSING_TIME = new RandomParameter(NONE, 35, 0);
    private static final RandomParameter WAITED_PLANE_INCOME = new RandomParameter(UNIFORM, 1500, 100);
    private static final RandomParameter NON_WAITED_PLANE_INCOME = new RandomParameter(NONE, 2000, 0);
    private static final RandomParameter REFUEL_COST = new RandomParameter(UNIFORM, 1000, 200);
    private static final int MAX_AMOUNT_OF_ADDITIONAL_LANES = 10;
    private static final int INITIAL_AMOUNT_OF_LANES = 2;
    private static final int COST_PER_ADDITIONAL_LANE = 3_000_000;
    private static final boolean DISPLAY_LOGS = false;

    private static final int TESTS = 14;
    private static final double TRANSITION_TIME = 156 * 24 * 60;
    private static final double SIMULATION_TIME = 365 * 24 * 60;

    public static void main(String[] args) {
        long start = System.currentTimeMillis();
        Map<Integer, Double> averagePaybackByAmountOfAdditionalLanes = new HashMap<>();
        for (int i = 1; i <= MAX_AMOUNT_OF_ADDITIONAL_LANES; i++) {
            int amountOfLanes = INITIAL_AMOUNT_OF_LANES + i;
            double averagePayback = 0;
            for (int j = 0; j < TESTS; j++) {
                Model model = getModel(i,
                        "PROCESS_" + i + "_" + amountOfLanes,
                        "CREATE_" + i + "_" + amountOfLanes,
                        "Model_" + i + "_" + amountOfLanes);
                model.simulate(TRANSITION_TIME + SIMULATION_TIME);
                averagePayback += model.getAveragePaybackTime();
            }
            averagePayback = averagePayback / TESTS;
            averagePaybackByAmountOfAdditionalLanes.put(i, averagePayback);
        }
        long simulationTime = System.currentTimeMillis() - start;

        averagePaybackByAmountOfAdditionalLanes.forEach((key, value) -> System.out.printf("%d -> %.2f\n", key, value));
        System.out.println("\n=================================\n");
        double minimalPaybackTime = Double.MAX_VALUE;
        Integer bestAmountOfAdditionalLines = null;
        for (Map.Entry<Integer, Double> entry : averagePaybackByAmountOfAdditionalLanes.entrySet()) {
            if (entry.getValue() < minimalPaybackTime) {
                minimalPaybackTime = entry.getValue();
                bestAmountOfAdditionalLines = entry.getKey();
            }
        }
        System.out.println("Best amount of additional lanes: " + bestAmountOfAdditionalLines +
                ". Payback: " + minimalPaybackTime + " (" + minimalPaybackTime * 365 + " days).");
        System.out.println("\nSimulation time: " + simulationTime + " ms");
    }

    private static Model getModel(int amountOfAdditionalLanes, String processName, String createName, String modelName) {
        int amountOfLanes = INITIAL_AMOUNT_OF_LANES + amountOfAdditionalLanes;

        Process process = new Process(processName,
                PLANE_PROCESSING_TIME,
                WAITED_PLANE_INCOME,
                NON_WAITED_PLANE_INCOME,
                REFUEL_COST,
                amountOfLanes,
                INITIAL_AMOUNT_OF_LANES,
                COST_PER_ADDITIONAL_LANE,
                TRANSITION_TIME,
                DISPLAY_LOGS, null);
        Create create = new Create(createName,
                PLANE_GENERATION_PARAMETER,
                PLANE_REFUEL_TIME,
                PLANE_FAILURE_TIME,
                DISPLAY_LOGS, process);

        return new Model(modelName, List.of(create, process), DISPLAY_LOGS);
    }
}
