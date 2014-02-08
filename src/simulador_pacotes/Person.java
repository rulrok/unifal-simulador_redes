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

    /**
     * Generates a randomly package size, among 40.0, 550.0 or 1500.0 bytes with
     * occurrence rates 40%, 50% and 10% respectively.
     *
     * @return
     */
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
        return (1 - Math.random()) * 60*4; // Interval ( 0 - 60 ]
    }

    public static double getExpectedValue() {
        return 441.0D;
    }

    public static double generateArrivalTime(double currentTime) {
        double arrivalRate = Configurations.getArrivalRate();
        double randomValue = Configurations.getRandomValue();
        return currentTime + ((-1.0 / arrivalRate) * Math.log(randomValue));
    }

    /**
     * Convert the actual package size's to another unit specified.
     *
     * @param target Desired conversion unit target
     * @return
     */
    public double convertBytesTo(Size target) {
        double actualLength = serviceTime;
        double unitBase = Configurations.getUnitBase();
        switch (target) {
            case GBYTES:
                actualLength /= unitBase;
            case MBYTES:
                actualLength /= unitBase;
            case KBYTES:
                actualLength /= unitBase;
            case BYTES:
                break;
            case BITS:
                actualLength *= 8;
        }

        return actualLength;

    }

    public double getServiceTime() {
        return serviceTime;
    }

    @Override
    public String toString() {
        return "Package{" + "length=" + serviceTime + '}';
    }

}
