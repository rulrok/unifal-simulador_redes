package simulador_pacotes;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;

/**
 *
 * @author Reuel
 */
public class Simulator {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws IOException {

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
        double lastGreenTime = 0, lastBlueTime = 0, lastENTime = 0;
        int greenCounter = 1, blueCounter = 1, ENcounter = 0;
        double greenArea = 0, blueArea = 0;
        double ENarea = 0;
        int packageCount = 0;
        int processedPackages = 0;
        boolean lastSimulationTime = false;
        FileWriter escritor = new FileWriter("saida.txt");
        BufferedWriter bw = new BufferedWriter(escritor);
        while (!lastSimulationTime) {
            if (serviceTime == 0.0) {
                elapsedTime = nextArrival;
            } else {
                elapsedTime = Math.min(nextArrival, serviceTime);
            }

            if (elapsedTime > Configurations.getMaximumSimulationTime()) {
                lastSimulationTime = true;
            }
            double generatePackageLength = Package.generatePackageLength();
            length += generatePackageLength;
            if (elapsedTime == nextArrival) {
                packageCount++;
                if (freeRouter) {
                    freeRouter = false;
                    serviceTime = elapsedTime + ((generatePackageLength * 8.0 / Configurations.getUnitBase()) / Configurations.getBandwidth());
                    ocupation += (serviceTime - elapsedTime);
                } else {
                    queue++;
                }
                //E[N]
                ENarea += (ENcounter * (elapsedTime - lastENTime));
                lastENTime = elapsedTime;
                ENcounter++;
                //Green area
                greenArea += (greenCounter * (elapsedTime - lastGreenTime));
                lastGreenTime = elapsedTime;
                greenCounter++;
                nextArrival = Package.generatePackageArrivalTime(elapsedTime);
            } else {
                if (queue > 0) {
                    processedPackages++;
                    queue--;
                    serviceTime = elapsedTime + ((generatePackageLength * 8.0 / Configurations.getUnitBase()) / Configurations.getBandwidth());
                    ocupation += (serviceTime - elapsedTime);
                } else {
                    freeRouter = true;
                    serviceTime = 0.0D;
                }

                //E[N]
                System.out.printf("", ENcounter, elapsedTime);
                bw.write(ENcounter + " " + elapsedTime + "\n");
                ENarea += (ENcounter * (elapsedTime - lastENTime));
                lastENTime = elapsedTime;
                ENcounter--;
                //Blue area
                blueArea += (blueCounter * (elapsedTime - lastBlueTime));
                lastBlueTime = elapsedTime;
                blueCounter++;
            }
        }
        bw.close();
        System.out.printf("Tempo total de simulação:\t%.4f s\n", serviceTime);
        System.out.printf("Soma da ocupação:\t%.2f s\n", ocupation);
        double calculatedOcupation = (ocupation / elapsedTime);
        System.out.printf("Ocupação calculada:\t%.2f%s \n", calculatedOcupation * 100, "%");
        System.out.printf("Tamanho medio:\t%.3f B\n", (length / packageCount));
        System.out.println("");
        double areasDiff = (greenArea - blueArea);
        double ew = (areasDiff / packageCount);
        System.out.println("E[W]:\t" + ew);
        double lambda = (packageCount / elapsedTime);
        System.out.println("Lambda:\t" + lambda);
        System.out.println("E[N] (calulado separado):\t" + ENarea);
        System.out.println("E[N] (E[W] * lambda):\t" + ew * lambda);
        System.out.println("Erro:" + Math.abs(ENarea - (ew * lambda)));
//        System.out.println("Areas:" + (greenArea - blueArea) / serviceTime);
    }

}
