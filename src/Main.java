import model.Model;
import model.impl.Create;
import model.impl.Process;
import random.RandomParameter;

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

    private static final double TRANSITION_TIME = 156 * 24 * 60;
    private static final double SIMULATION_TIME = 365 * 24 * 60;

    public static void main(String[] args) {
        Model model = getModel();
        model.simulate(TRANSITION_TIME + SIMULATION_TIME);
        model.displayStatistics();
    }

    private static Model getModel() {
        int amountOfLanes = INITIAL_AMOUNT_OF_LANES + AMOUNT_OF_ADDITIONAL_LANES;

        Process process = new Process("PROCESS",
                PLANE_PROCESSING_TIME,
                WAITED_PLANE_INCOME,
                NON_WAITED_PLANE_INCOME,
                REFUEL_COST,
                amountOfLanes,
                INITIAL_AMOUNT_OF_LANES,
                COST_PER_ADDITIONAL_LANE,
                TRANSITION_TIME,
                DISPLAY_LOGS, null);
        Create create = new Create("CREATE",
                PLANE_GENERATION_PARAMETER,
                PLANE_REFUEL_TIME,
                PLANE_FAILURE_TIME,
                DISPLAY_LOGS, process);

        return new Model("MODEL", List.of(create, process), DISPLAY_LOGS);
    }
}
