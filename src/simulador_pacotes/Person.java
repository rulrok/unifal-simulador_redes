package simulador_pacotes;

import java.util.Random;

/**
 * When a new package is created, its size is randomly created and setted in
 * Bytes.
 *
 * @author Reuel
 */
public class Person {

//    private Size lengthUnit = Size.BYTES;
    private final double serviceTime = generateServiceTime();
    private static final Random r = new Random(Configurations.getSeed());


    public static double generateServiceTime() {
//        double random;

//        random = r.nextInt(100_000) % 10000;
//        random /= 10_000;
//        random = 1 - random;
//
//        if (random <= 0.5) {
//            return 550.0D;
//        } else if (random <= 0.9) {
//            return 40.0D;
//        } else {
//            return 1500.0D;
//        }
        return (1 - Math.random()) * 60; // Interval ( 0 - 60 ]
    }

    public static double getExpectedValue() {
        return 60.0D;
    }

    public static double generateArrivalTime(double currentTime) {
        double arrivalRate = Configurations.getArrivalRate();
        double randomValue = Configurations.getRandomValue();
        return currentTime + ((-1.0 / arrivalRate) * Math.log(randomValue));
    }

    public double getServiceTime() {
        return serviceTime;
    }

    @Override
    public String toString() {
        return "Package{" + "length=" + serviceTime + '}';
    }

}
