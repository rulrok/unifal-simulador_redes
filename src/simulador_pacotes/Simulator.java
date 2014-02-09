package simulador_pacotes;

import java.io.IOException;
import java.util.Scanner;
import java.util.Stack;
import static java.lang.Math.*;
import java.util.LinkedList;
import java.util.Queue;

public class Simulator {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws IOException {

        double elapsedTime = 0;

        double serviceTime = 0;
        double nextArrival;

        double ocupationSum = 0;

        long normalQueue = 0;
        long priorityQueue = 0;

        Scanner inputReader = new Scanner(System.in);
        System.out.println("Informe a ocupação desejada (%): ");
        Configurations.setDesiredOcupation(inputReader.nextDouble());
        System.out.println("Informe a largura de banda (Pessoas/minutos):\t");
        Configurations.setBandwidth(inputReader.nextDouble());
        int freeTellersQtd = (int) (Configurations.getBandwidth() - 1);
        System.out.println("Informe o tempo de simulação (segundos):\t");
        Configurations.setSimulationTime(inputReader.nextDouble());
        System.out.println("Informe a taxa de ocorrências de senhas duplas:\t");
        Configurations.setDoubleTicketRate(inputReader.nextDouble());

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
        Teller specialTeller = Teller.getSpecialTeller();

        Teller actualTeller = null;
        while (!lastSimulationTime) {
//            System.out.println(elapsedTime);
            if (freeTellers.size() > 0 || Teller.SPECIAL_TELLER_FREE) {
                elapsedTime = nextArrival;
            } else {
                double minServiceTime = Double.MAX_VALUE;
                for (Teller t : occupiedTellers) {
                    if (t.serviceTime < minServiceTime) {
                        actualTeller = t;
                        minServiceTime = t.serviceTime;
                    }
                }
                if (specialTeller.serviceTime < minServiceTime) {
                    actualTeller = specialTeller;
                }
//                occupiedTellers.remove(actualTeller);
                elapsedTime = min(nextArrival, actualTeller.serviceTime);
            }

            if (elapsedTime > maximumSimulationTime) {
                lastSimulationTime = true;
            }

            double generatedServiceTime = Person.generateServiceTime();
            if (elapsedTime == nextArrival) {
                //Person arival
                totalGeneratedServiceTime += generatedServiceTime;
                personCount++;
                Ticket actualPersonTicket = Ticket.getTicket();

                if (actualPersonTicket.type == TicketType.NORMAL) {

                    if (freeTellers.size() > 0) {
                        actualTeller = freeTellers.pop();
                        actualTeller.lastPersonType = actualPersonTicket.type;
                        actualTeller.serviceTime = elapsedTime + generatedServiceTime;
                        ocupationSum += (actualTeller.serviceTime - elapsedTime);
                        occupiedTellers.push(actualTeller);
                    } else if (priorityQueue == 0 && Teller.SPECIAL_TELLER_FREE) {
                        Teller.SPECIAL_TELLER_FREE = false;
                        specialTeller.serviceTime = elapsedTime + generatedServiceTime;
                        specialTeller.lastPersonType = actualPersonTicket.type;
                        ocupationSum += (specialTeller.serviceTime - elapsedTime);
                    } else {
                        normalQueue++;
                    }
                } else if (actualPersonTicket.type == TicketType.SPECIAL) {
                    if (Teller.SPECIAL_TELLER_FREE) {
                        Teller.SPECIAL_TELLER_FREE = false;
                        specialTeller.serviceTime = elapsedTime + generatedServiceTime;
                        specialTeller.lastPersonType = actualPersonTicket.type;
                        ocupationSum += (specialTeller.serviceTime - elapsedTime);
                    } else if (normalQueue == 0) {
                        if (freeTellers.size() > 0) {
                            actualTeller = freeTellers.pop();
                            actualTeller.lastPersonType = actualPersonTicket.type;
                            actualTeller.serviceTime = elapsedTime + generatedServiceTime;
                            ocupationSum += (actualTeller.serviceTime - elapsedTime);
                            occupiedTellers.push(actualTeller);
                        } else {
                            priorityQueue++;
                        }
                    } else {
                        priorityQueue++;
                    }
                } else {
                    //Special and Normal ticket
                    if (Teller.SPECIAL_TELLER_FREE) {
                        Teller.SPECIAL_TELLER_FREE = false;
                        specialTeller.serviceTime = elapsedTime + generatedServiceTime;
                        specialTeller.lastPersonType = actualPersonTicket.type;
                        ocupationSum += (specialTeller.serviceTime - elapsedTime);
                    } else {
                        if (freeTellers.size() > 0) {
                            actualTeller = freeTellers.pop();
                            actualTeller.lastPersonType = actualPersonTicket.type;
                            actualTeller.serviceTime = elapsedTime + generatedServiceTime;
                            ocupationSum += (actualTeller.serviceTime - elapsedTime);
                            occupiedTellers.push(actualTeller);
                        } else {
                            priorityQueue++;
                        }
                    }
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
//                procura_caixa:
//                {
//                    //Search for the first one that will be unoccupied
//                    double menorTempoServico = Double.MAX_VALUE;
//                    for (Teller t : occupiedTellers) {
//                        if (t.serviceTime < menorTempoServico) {
//                            menorTempoServico = t.serviceTime;
//                            actualTeller = t;
//                        }
//                    }
//
//                    if (specialTeller.serviceTime < menorTempoServico) {
//                        actualTeller = specialTeller;
//                    }
//                }

                TicketType type = actualTeller.lastPersonType;
                if (type == TicketType.NORMAL) {
                    if (normalQueue > 0) {
                        normalQueue--;
                        actualTeller.serviceTime = elapsedTime + generatedServiceTime;
                        ocupationSum += (actualTeller.serviceTime - elapsedTime);
                    } else {
                        actualTeller.serviceTime = 0.0D;
                    }
                } else {
                    if (priorityQueue > 0) {
                        priorityQueue--;
                        actualTeller.serviceTime = elapsedTime + generatedServiceTime;
                        ocupationSum += (actualTeller.serviceTime - elapsedTime);
                    } else {
                        actualTeller.serviceTime = 0.0D;
                        Teller.SPECIAL_TELLER_FREE = true;
                    }
                }

                if (!actualTeller.isSpecial()) {
                    occupiedTellers.remove(actualTeller);
                    freeTellers.push(actualTeller);
                } else {
                    actualTeller.serviceTime = 0.0D;
                    Teller.SPECIAL_TELLER_FREE = true;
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
//        System.out.println("Distribuicao de tickets:");
//        Ticket.relatorio();
        System.out.println("Parâmetros utilizados:");
        System.out.println("Tempo de simulação:\t" + Configurations.getMaximumSimulationTime());
        System.out.println("Número de caixas:\t" + Configurations.getBandwidth());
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
        double calculatedOcupation = (ocupationSum / (elapsedTime * Configurations.getBandwidth()));
        System.out.printf("Ocupação calculada:\t%.2f%s \n", calculatedOcupation * 100, "%");
        System.out.printf("Tempo médio de serviço:\t%.3f s\n", (totalGeneratedServiceTime / personCount));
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
