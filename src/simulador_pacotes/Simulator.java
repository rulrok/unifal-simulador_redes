package simulador_pacotes;

import java.io.IOException;
import java.util.Scanner;

public class Simulator {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws IOException {

        double elapsedTime = 0;

        double serviceTime = 0;
        double nextArrival;

        double ocupationSum = 0;

        boolean hasTellerFree = true;
        long queue = 0;

        Configurations.setUnitBase(1000);
//        Person pacote = new Person();
        nextArrival = Person.generateArrivalTime(elapsedTime);

        Scanner inputReader = new Scanner(System.in);
        System.out.println("Informe a ocupação desejada (%): ");
        Configurations.setDesiredOcupation(inputReader.nextDouble());
        System.out.println("Informe a largura de banda (Kbits/seg):\t");
        Configurations.setBandwidth(inputReader.nextDouble());
        System.out.println("Informe o tempo de simulação (segundos):\t");
        Configurations.setSimulationTime(inputReader.nextDouble());

        double totalGeneratedServiceTime = 0;

        Info EN = new Info();
        Info EWchegadas = new Info();
        Info EWsaidas = new Info();

        int peopleCount = 0;
        double maximumSimulationTime = Configurations.getMaximumSimulationTime();
        boolean lastSimulationTime = false;

        nextArrival = Person.generateArrivalTime(elapsedTime);

        int tellerNumbers = 2;
        Teller[] tellers = new Teller[tellerNumbers];
        for (int i = 0; i < tellers.length; i++) {
            tellers[i] = new Teller();
        }

        Teller actualTeller = null;

        while (!lastSimulationTime) {

//            boolean hasTellerFree = false;
            for (Teller teller : tellers) {
                if (teller.free) {
                    hasTellerFree = true;
                    elapsedTime = nextArrival;
                    break;
                }
            }

            if (!hasTellerFree) {
                double smallTellerTime = Double.MAX_VALUE;

                for (Teller teller : tellers) {
                    if (teller.time < smallTellerTime) {
                        smallTellerTime = teller.time;
                        actualTeller = teller;
                    }
                }
                serviceTime = smallTellerTime;
                elapsedTime = Math.min(nextArrival, serviceTime);
            }
//            if (serviceTime == 0.0) {
//                elapsedTime = nextArrival;
//            } else {
//                elapsedTime = Math.min(nextArrival, serviceTime);
//            }

            if (elapsedTime > maximumSimulationTime) {
                lastSimulationTime = true;
            }
            double generatedServiceTime = Person.generateServiceTime();
            if (elapsedTime == nextArrival) {
                //Packages arrival
                totalGeneratedServiceTime += generatedServiceTime;
                peopleCount++;
                if (hasTellerFree) {
                    hasTellerFree = false;
                    serviceTime = elapsedTime + ((generatedServiceTime * 8.0 / Configurations.getUnitBase()) / Configurations.getBandwidth());
                    ocupationSum += (serviceTime - elapsedTime);
                } else {
                    queue++;
                }
                nextArrival = Person.generateArrivalTime(elapsedTime);

                //E[N]
                EN.areasSum = EN.areasSum + EN.eventOccurences * (elapsedTime - EN.previousTime);
                EN.previousTime = elapsedTime;
                EN.eventOccurences++;
                //E[W] Alpha
                EWchegadas.areasSum = EWchegadas.areasSum + EWchegadas.eventOccurences * (elapsedTime - EWchegadas.previousTime);
                EWchegadas.previousTime = elapsedTime;
                EWchegadas.eventOccurences++;
            } else {
                //Packages out
                if (queue > 0) {
                    queue--;
                    serviceTime = elapsedTime + ((generatedServiceTime * 8.0 / Configurations.getUnitBase()) / Configurations.getBandwidth());
                    ocupationSum += (serviceTime - elapsedTime);
                } else {
                    hasTellerFree = true;
                    serviceTime = 0.0D;
                }

                //E[N]
                EN.areasSum = EN.areasSum + EN.eventOccurences * (elapsedTime - EN.previousTime);
                EN.previousTime = elapsedTime;
                EN.eventOccurences--;
                //E[W] Beta
                EWsaidas.areasSum = EWsaidas.areasSum + EWsaidas.eventOccurences * (elapsedTime - EWsaidas.previousTime);
                EWsaidas.previousTime = elapsedTime;
                EWsaidas.eventOccurences++;
            }
        }

        EN.areasSum = EN.areasSum + EN.eventOccurences * (elapsedTime - EN.previousTime);
        EWchegadas.areasSum = EWchegadas.areasSum + EWchegadas.eventOccurences * (elapsedTime - EWchegadas.previousTime);
        EWsaidas.areasSum = EWsaidas.areasSum + EWsaidas.eventOccurences * (elapsedTime - EWsaidas.previousTime);

        System.out.println("Parâmetros utilizados:");
        System.out.println("Tempo de simulação:\t" + Configurations.getMaximumSimulationTime());
        System.out.println("Largura de banda:\t" + Configurations.getBandwidth());
        System.out.println("Ocupação desejada:\t" + Configurations.getDesiredOcupation());
        System.out.println("Taxa de chegada:\t" + Configurations.getArrivalRate());
        System.out.println("Semente utilizada:\t" + Configurations.getSeed());
        System.out.println("----------------------------");
        System.out.printf("Tempo total de simulação:\t%.4f s\n", serviceTime);
        System.out.printf("Soma da ocupação:\t%.2f s\n", ocupationSum);
        double calculatedOcupation = (ocupationSum / elapsedTime);
        System.out.printf("Ocupação calculada:\t%.2f%s \n", calculatedOcupation * 100, "%");
        System.out.printf("Tamanho medio:\t%.3f B\n", (totalGeneratedServiceTime / peopleCount));
        System.out.println("");
        double areasDiff = (EWchegadas.areasSum - EWsaidas.areasSum);
        double ew = (areasDiff / peopleCount);
        System.out.println("E[W]:\t" + ew);
        double lambda = (peopleCount / elapsedTime);
        System.out.println("Lambda:\t" + lambda);
        System.out.println("E[N] (calulado separado):\t" + EN.areasSum / elapsedTime);
        System.out.println("E[N] (E[W] * lambda):\t" + ew * lambda);
        System.out.println("Erro:" + Math.abs((EN.areasSum / elapsedTime) - (ew * lambda)));
    }
}
