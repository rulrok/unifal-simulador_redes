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

        Info EN = new Info();
        Info EWchegadas = new Info();
        Info EWsaidas = new Info();

        int packageCount = 0;
        double maximumSimulationTime = Configurations.getMaximumSimulationTime();
        boolean lastSimulationTime = false;

        nextArrival = Package.generatePackageArrivalTime(elapsedTime);

        while (!lastSimulationTime) {
            if (serviceTime == 0.0) {
                elapsedTime = nextArrival;
            } else {
                elapsedTime = Math.min(nextArrival, serviceTime);
            }

            if (elapsedTime > maximumSimulationTime) {
                lastSimulationTime = true;

//                break;
            }
            double generatePackageLength = Package.generatePackageLength();
            length += generatePackageLength;
            if (elapsedTime == nextArrival) {
                //Packages arrival
                packageCount++;
                if (freeRouter) {
                    freeRouter = false;
                    serviceTime = elapsedTime + ((generatePackageLength * 8.0 / Configurations.getUnitBase()) / Configurations.getBandwidth());
                    ocupation += (serviceTime - elapsedTime);
                } else {
                    queue++;
                }
                nextArrival = Package.generatePackageArrivalTime(elapsedTime);

                //E[N]
                EN.somaAreas = EN.somaAreas + EN.numeroEventos * (elapsedTime - EN.tempoAnterior);
                EN.tempoAnterior = elapsedTime;
                EN.numeroEventos++;
                //Green area
                EWchegadas.somaAreas = EWchegadas.somaAreas + EWchegadas.numeroEventos * (elapsedTime - EWchegadas.tempoAnterior);
                EWchegadas.tempoAnterior = elapsedTime;
                EWchegadas.numeroEventos++;
            } else {
                //Packages out
                if (queue > 0) {
//                    processedPackages++;
                    queue--;
                    serviceTime = elapsedTime + ((generatePackageLength * 8.0 / Configurations.getUnitBase()) / Configurations.getBandwidth());
                    ocupation += (serviceTime - elapsedTime);
                } else {
                    freeRouter = true;
                    serviceTime = 0.0D;
                }

                //E[N]
                EN.somaAreas = EN.somaAreas + EN.numeroEventos * (elapsedTime - EN.tempoAnterior);
                EN.tempoAnterior = elapsedTime;
                EN.numeroEventos--;
                //Blue area

                EWsaidas.somaAreas = EWsaidas.somaAreas + EWsaidas.numeroEventos * (elapsedTime - EWsaidas.tempoAnterior);
                EWsaidas.tempoAnterior = elapsedTime;
                EWsaidas.numeroEventos++;
            }
        }

        EN.somaAreas = EN.somaAreas + EN.numeroEventos * (elapsedTime - EN.tempoAnterior);
        EWchegadas.somaAreas = EWchegadas.somaAreas + EWchegadas.numeroEventos * (elapsedTime - EWchegadas.tempoAnterior);
        EWsaidas.somaAreas = EWsaidas.somaAreas + EWsaidas.numeroEventos * (elapsedTime - EWsaidas.tempoAnterior);

        System.out.printf("Tempo total de simulação:\t%.4f s\n", serviceTime);
        System.out.printf("Soma da ocupação:\t%.2f s\n", ocupation);
        double calculatedOcupation = (ocupation / elapsedTime);
        System.out.printf("Ocupação calculada:\t%.2f%s \n", calculatedOcupation * 100, "%");
        System.out.printf("Tamanho medio:\t%.3f B\n", (length / packageCount));
        System.out.println("");
        double areasDiff = (EWchegadas.somaAreas - EWsaidas.somaAreas);
        double ew = (areasDiff / packageCount);
        System.out.println("E[W]:\t" + ew);
        double lambda = (packageCount / elapsedTime);
        System.out.println("Lambda:\t" + lambda);
        System.out.println("E[N] (calulado separado):\t" + EN.somaAreas / elapsedTime);
        System.out.println("E[N] (E[W] * lambda):\t" + ew * lambda);
        System.out.println("Erro:" + Math.abs((EN.somaAreas / elapsedTime) - (ew * lambda)));
//        System.out.println("Areas:" + (greenArea - blueArea) / serviceTime);
    }
}
