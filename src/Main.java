import model.Model;
import model.impl.Create;
import model.impl.Process;
import random.RandomParameter;

import java.util.ArrayList;
import java.util.Collections;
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
    private static final int MAX_AMOUNT_OF_ADDITIONAL_LANES = 10;
    private static final int INITIAL_AMOUNT_OF_LANES = 2;
    private static final int COST_PER_ADDITIONAL_LANE = 4_000_000;
    private static final double SIMULATION_TIME = 1 * 60 * 24 * 365;
    private static final boolean DISPLAY_LOGS = false;

    public static void main(String[] args) {
//        int amountOfLanes = INITIAL_AMOUNT_OF_LANES + MAX_AMOUNT_OF_ADDITIONAL_LANES;
//        Model m = getModel(MAX_AMOUNT_OF_ADDITIONAL_LANES,
//                "PROCESS_" + MAX_AMOUNT_OF_ADDITIONAL_LANES + "_" + amountOfLanes,
//                "CREATE_" + MAX_AMOUNT_OF_ADDITIONAL_LANES + "_" + amountOfLanes,
//                "Model_" + MAX_AMOUNT_OF_ADDITIONAL_LANES + "_" + amountOfLanes);
//        List<Model> models = Collections.singletonList(m);
        List<Model> models = getModels();
        long start = System.currentTimeMillis();
        simulate(models);
        long simulationTime = System.currentTimeMillis() - start;

        double minimalPaybackTime = Double.MAX_VALUE;
        Model modelWithMinimalPaybackTime = null;
        for(Model model : models) {
            System.out.println("\n=================================\n");
            model.displayStatistics();
            System.out.println("\n=================================");
            double paybackTime = model.getPaybackTime();
            if (paybackTime > 0 && paybackTime < minimalPaybackTime) {
                minimalPaybackTime = paybackTime;
                modelWithMinimalPaybackTime = model;
            }
        }

        System.out.println("\n================================");
        if (modelWithMinimalPaybackTime == null) {
            System.out.println("No model with minimal payback time!");
        } else {
            System.out.println("Model with minimal payback time:");
            modelWithMinimalPaybackTime.displayStatistics();
            System.out.println("Payback in days: " + minimalPaybackTime * 365);
        }
        System.out.println("\nSimulation time: " + simulationTime + " ms");
    }

    private static List<Model> getModels() {
        List<Model> models = new ArrayList<>();
        for(int i = 0; i <= MAX_AMOUNT_OF_ADDITIONAL_LANES; i++) {
            int amountOfLanes = INITIAL_AMOUNT_OF_LANES + i;
            Model model = getModel(i, 
                    "PROCESS_" + i + "_" + amountOfLanes,
                    "CREATE_" + i + "_" + amountOfLanes,
                    "Model_" + i + "_" + amountOfLanes);
            models.add(model);
        }
        return models;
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

    private static void simulate(List<Model> models) {
        models.forEach(model -> model.simulate(SIMULATION_TIME));

//        try(ExecutorService executor = Executors.newFixedThreadPool(12)) {
//            models.stream()
//                    .map(model -> CompletableFuture.supplyAsync(() -> {
//                        model.simulate(SIMULATION_TIME);
//                        return null;
//                    }, executor))
//                    .forEach(CompletableFuture::join);
//        } finally {
//
//        }
    }
}
