package simulador_pacotes;

import java.io.IOException;
import java.util.Scanner;
import java.util.Stack;
import static java.lang.Math.*;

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
        long principalQueue = 0;
        long priorityQueue = 0;

        int MAXIMUM_TELLERS = 5;

        int freeTellersQtd = MAXIMUM_TELLERS;

        Configurations.setUnitBase(1000);
//        Person pacote = new Person();
        nextArrival = Person.generateArrivalTime(elapsedTime);

        Scanner inputReader = new Scanner(System.in);
        System.out.println("Informe a ocupação desejada (%): ");
        Configurations.setDesiredOcupation(inputReader.nextDouble());
        System.out.println("Informe a largura de banda (Pessoas/minutos):\t");
        Configurations.setBandwidth(inputReader.nextDouble());
        System.out.println("Informe o tempo de simulação (segundos):\t");
        Configurations.setSimulationTime(inputReader.nextDouble());

        double totalGeneratedServiceTime = 0;

        Info EN = new Info();
        Info EWchegadas = new Info();
        Info EWsaidas = new Info();

        int personCount = 0;
        double maximumSimulationTime = Configurations.getMaximumSimulationTime();
        boolean lastSimulationTime = false;

        nextArrival = Person.generateArrivalTime(elapsedTime);

        Stack<Teller> occupiedTellers = new Stack<>();
        Stack<Teller> freeTellers = new Stack<>();
        for (int i = 0; i < freeTellersQtd; i++) {
            freeTellers.push(new Teller());
        }

        Teller actualTeller = null;
        while (!lastSimulationTime) {

//            if (serviceTime == 0.0) {
//                elapsedTime = nextArrival;
//            } else {
//                elapsedTime = min(nextArrival, serviceTime);
//            }
            if (freeTellers.size() > 0) {
                elapsedTime = nextArrival;
            } else {

                double minServiceTime = Double.MAX_VALUE;
                for (Teller t : occupiedTellers) {
                    if (t.serviceTime < minServiceTime) {
                        actualTeller = t;
                        minServiceTime = t.serviceTime;
                    }
                }

                elapsedTime = min(nextArrival, actualTeller.serviceTime);
            }

            if (elapsedTime > maximumSimulationTime) {
                lastSimulationTime = true;
            }
            double generatedServiceTime = Person.generateServiceTime();
            if (elapsedTime == nextArrival) {
                //Packages arrival
                totalGeneratedServiceTime += generatedServiceTime;
                personCount++;
                if (freeTellers.size() > 0) {
                    actualTeller = freeTellers.pop();
                    occupiedTellers.push(actualTeller);
//                    actualTeller.serviceTime = elapsedTime + (generatedServiceTime / Configurations.getUnitBase()) / Configurations.getBandwidth();
                    actualTeller.serviceTime = elapsedTime - log(1 - random());
                    ocupationSum += (actualTeller.serviceTime - elapsedTime);
                } else {
                    principalQueue++;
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
                //Person out

                //Procurar o caixa que vai desocupar primeiro
                double menorTempoServico = Double.MAX_VALUE;
                for (Teller t : occupiedTellers) {
                    if (t.serviceTime < menorTempoServico) {
                        menorTempoServico = t.serviceTime;
                        actualTeller = t;
                    }
                }

                if (principalQueue > 0) {
                    principalQueue--;
//                    actualTeller.serviceTime = elapsedTime + ((generatedServiceTime / Configurations.getUnitBase()) / Configurations.getBandwidth());
                    actualTeller.serviceTime = elapsedTime - log(1 - random());
                    ocupationSum += (actualTeller.serviceTime - elapsedTime);
                } else {
                    actualTeller.serviceTime = 0.0D;
                    occupiedTellers.remove(actualTeller);
                    freeTellers.push(actualTeller);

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
        for (Teller t : occupiedTellers) {
            if (serviceTime < t.serviceTime) {
                serviceTime = t.serviceTime;
            }
        }
        System.out.printf("Tempo total de simulação:\t%.4f s\n", serviceTime);
        System.out.printf("Soma da ocupação:\t%.2f s\n", ocupationSum);
        double calculatedOcupation = (ocupationSum / (elapsedTime * MAXIMUM_TELLERS));
        System.out.printf("Ocupação calculada:\t%.2f%s \n", calculatedOcupation * 100, "%");
        System.out.printf("Tamanho medio:\t%.3f B\n", (totalGeneratedServiceTime / personCount));
        System.out.println("");
        double areasDiff = (EWchegadas.areasSum - EWsaidas.areasSum);
        double ew = (areasDiff / personCount);
        System.out.println("E[W]:\t" + ew);
        double lambda = (personCount / elapsedTime);
        System.out.println("Lambda:\t" + lambda);
        System.out.println("E[N] (calulado separado):\t" + EN.areasSum / elapsedTime);
        System.out.println("E[N] (E[W] * lambda):\t" + ew * lambda);
        System.out.println("Erro:" + abs((EN.areasSum / elapsedTime) - (ew * lambda)));
    }
}
