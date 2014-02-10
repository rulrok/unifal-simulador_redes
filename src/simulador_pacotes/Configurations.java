package simulador_pacotes;

import java.util.Calendar;
import java.util.Random;

public class Configurations {

    private static double priorityPersonRate = 30;
    private static double doubleTicketRate;
    private static long seed = Calendar.getInstance().getTimeInMillis();
    public static Random r;
    private static double bandwidth;// Person/minute (5 P/m)
    private static double simulationTime; //Total simulation time in seconds
    private static double desiredOcupation;

    static {
        seed = Calendar.getInstance().getTimeInMillis();
//        seed = 2011108021L;
        r = new Random(seed);
    }

    public static double getDesiredOcupation() {
        return desiredOcupation;
    }

    private static double arrivalRate = desiredOcupation * bandwidth;
//    private static double arrivalRate = 250;

    public static double getRandomValue() {
        double nextDouble;
        do {
            nextDouble = r.nextDouble();
        } while (nextDouble == 0);
        return nextDouble;
    }

    public static double getBandwidth() {
        return bandwidth;
    }

    public static void setBandwidth(double bandwidth) {
        Configurations.bandwidth = bandwidth;
    }

    public static long getSeed() {
        return seed;
    }

    public static void setSeed(long aSeed) {
        seed = aSeed;
        r = new Random(seed);
    }

    public static double getArrivalRate() {
        return arrivalRate;
    }

    public static void setArrivalRate(double aArrivalRate) {
        arrivalRate = aArrivalRate;
    }

    public static double getMaximumSimulationTime() {
        return simulationTime;
    }

    public static void setSimulationTime(double aSimulationTime) {
        simulationTime = aSimulationTime;
        setArrivalRate();
    }

    public static void setDesiredOcupation(double dDesiredOcupation) {
        dDesiredOcupation = dDesiredOcupation / 100;
        desiredOcupation = dDesiredOcupation;
        setArrivalRate();
    }

    private static void setArrivalRate() {
        arrivalRate = desiredOcupation * bandwidth;
    }

    public static double getPriorityPersonRate() {
        return priorityPersonRate;
    }

    public static void setPriorityPersonRate(double aPriorityPersonRate) {
        priorityPersonRate = aPriorityPersonRate;
    }

    public static double getDoubleTicketRate() {
        return doubleTicketRate;
    }

    public static void setDoubleTicketRate(double aDoubleTicketRate) {
        doubleTicketRate = aDoubleTicketRate;
    }
}
