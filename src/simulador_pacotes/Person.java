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

        int x = 120;
        return (1 - Math.random()) * x; // Interval ( 0 - x ]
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
