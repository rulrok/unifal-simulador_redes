package simulador_pacotes;

/**
 *
 * @author Reuel
 */
public class Simulator {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {

        double elapsedTime = 0;

        double serviceTime = 0;
        double nextArrival;

        double ocupation = 0;

        boolean freeRouter = true;
        long queue = 0;

        Configurations.setUnitBase(1000);
//        Package pacote = new Package();
        nextArrival = Package.generatePackageArrivalTime(elapsedTime);
        /*
         Scanner inputReader = new Scanner(System.in);
         System.out.println("Informe a taxa média de chegada:\t");
         Configurations.setArrivalRate(inputReader.nextDouble());
         System.out.println("Informe a largura de banda (Kbits/seg):\t");
         Configurations.setBandwidth(inputReader.nextDouble());
         System.out.println("Informe o tempo de simulação (segundos):\t");
         Configurations.setSimulationTime(inputReader.nextDouble());
         */
        double length = 0;
        double lastGreenTime = 0, lastBlueTime = 0;
        double greenCounter = 1, blueCounter = 1;
        double greenArea = 0, blueArea = 0;
        int packageCount = 0;
        boolean lastSimulationTime = false;
        while (!lastSimulationTime) {
            if (serviceTime == 0.0) {
                System.out.println("Tempo corrente:"+elapsedTime);
                System.out.println("Chegada Proximo:"+nextArrival);
                elapsedTime = nextArrival;
            } else {
                elapsedTime = Math.min(nextArrival, serviceTime);
            }

            if (elapsedTime > Configurations.getSimulationTime()) {
                lastSimulationTime = true;
            }
            double generatePackageLength = Package.generatePackageLength();
            length += generatePackageLength;
            packageCount++;
            if (elapsedTime == nextArrival) {
                if (freeRouter) {
                    freeRouter = false;
                    serviceTime = elapsedTime + ((generatePackageLength * 8.0 / Configurations.getUnitBase()) / Configurations.getBandwidth());
                    ocupation += (serviceTime - elapsedTime);
                } else {
                    queue++;
                }

                greenArea += (greenCounter * (nextArrival - lastGreenTime));
                lastGreenTime = serviceTime;
                greenCounter++;
                nextArrival = Package.generatePackageArrivalTime(elapsedTime);
            } else {
                if (queue > 0) {
                    queue--;
                    serviceTime = elapsedTime + ((generatePackageLength * 8.0 / Configurations.getUnitBase()) / Configurations.getBandwidth());
                    ocupation += (serviceTime - elapsedTime);
                } else {
                    freeRouter = true;
                    serviceTime = 0.0D;
                }
                blueArea += (blueCounter * (serviceTime - elapsedTime) - lastBlueTime);
                lastBlueTime = serviceTime;
                blueCounter++;
            }
        }
        System.out.printf("Tempo total de simulação:\t%.4f s\n", serviceTime);
        System.out.printf("Soma da ocupação:\t%.2f s\n", ocupation);
        double calculatedOcupation = (ocupation / elapsedTime);
        System.out.printf("Ocupação calculada:\t%.2f%s \n", calculatedOcupation * 100, "%");
        System.out.printf("Tamanho medio:\t%.3f B\n", (length / packageCount));
        System.out.println("");
        double ew = (ocupation / packageCount);
        System.out.println("E[W]:\t" + ew);
        double lambda = (packageCount / elapsedTime);
        System.out.println("Lambda:\t" + lambda);
        System.out.println("E[N]:\t" + ew * lambda);
        System.out.println("Areas:" + (greenArea - blueArea) / serviceTime);
    }

}
