package random;

import java.util.Random;

public class RandomGenerator {
    private static final Random RANDOM = new Random();

    public static double random(RandomParameter randomParameter) {
        if (randomParameter == null) {
            throw new NullPointerException("randomParameter is null");
        }

        return switch (randomParameter.distribution()) {
            case Distribution.EXPONENTIAL -> RandomGenerator.exponential(randomParameter.mean());
            case Distribution.NORMAL -> RandomGenerator.normal(randomParameter.mean(), randomParameter.deviation());
            case Distribution.UNIFORM -> RandomGenerator.uniform(randomParameter.mean(), randomParameter.deviation());
            default -> randomParameter.mean();
        };
    }

    public static double exponential(double timeMean) {
        return -timeMean * Math.log(getNonZeroRand());
    }

    public static double uniform(double mean, double deviation) {
        double min = mean - deviation;
        double max = mean + deviation;
        return min + (max - min) * getNonZeroRand();
    }

    public static double normal(double timeMean, double timeDeviation) {
        Random rand = new Random();
        return timeMean + timeDeviation * rand.nextGaussian();
    }

    private static double getNonZeroRand() {
        double rand = RANDOM.nextDouble();
        while (rand == 0) {
            rand = RANDOM.nextDouble();
        }
        return rand;
    }
}
