package simulador_pacotes;

import java.util.Calendar;
import java.util.Random;

public class Configurations {

    private static double priorityPersonRate = 30;
    private static double doubleTicketRate = 40;
    private static double unitBase = 60;//1 minute ~ 60 seconds
    private static long seed = Calendar.getInstance().getTimeInMillis();
    private static Random r = new Random(seed);
    private static double bandwidth;// Person/minute (5 P/m)
    private static double simulationTime; //Total simulation time in seconds
    private static double desiredOcupation;

    public static double getDesiredOcupation() {
        return desiredOcupation;
    }
    
    private static double arrivalRate = ((desiredOcupation * bandwidth * 60) / Person.getExpectedValue());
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

    /**
     * Specify if the conversions through the execution of program on package
     * length will be considered with 1000 or 1024 bytes to do divisions.
     *
     *
     * @param unit The unit base for conversions. Must be 1000 or 1024
     * @return The successful or not of operation
     */
    public static boolean setUnitBase(double unit) {
        if (unit != 1000 && unit != 1024) {
            return false;
        }
        unitBase = unit;
        return true;
    }

    public static double getUnitBase() {
        return unitBase;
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
        setArrivalRate();
        simulationTime = aSimulationTime;
    }

    public static void setDesiredOcupation(double dDesiredOcupation) {
        setArrivalRate();
        dDesiredOcupation = dDesiredOcupation / 100;
        desiredOcupation = dDesiredOcupation;
    }

    private static void setArrivalRate() {
        arrivalRate = ((desiredOcupation * bandwidth * 60) / Person.getExpectedValue());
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
