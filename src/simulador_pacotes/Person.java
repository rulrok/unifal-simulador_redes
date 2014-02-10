package simulador_pacotes;

/**
 * When a new package is created, its size is randomly created and setted in
 * Bytes.
 *
 * @author Reuel
 */
public class Person {

    public static double generateServiceTime() {

//        int x = 60;
//        return (1 - Configurations.r.nextDouble()) * x; // Interval ( 0 - x ]
        return -Math.log(Configurations.r.nextDouble());
    }

    public static double generateArrivalTime(double currentTime) {
        double arrivalRate = Configurations.getArrivalRate();
        double randomValue = Configurations.getRandomValue(); //Value between (0 1]
        return currentTime + (-Math.log(randomValue) / arrivalRate);
    }

}
