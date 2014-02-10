package simulador_pacotes;

import java.io.IOException;
import java.util.Scanner;
import java.util.Stack;
import static java.lang.Math.*;
import java.util.Iterator;
import java.util.LinkedList;

public class Simulator {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) throws IOException {

        double elapsedTime = 0;

        double serviceTime = 0;
        double nextArrival;

        double ocupationSum = 0;

//        long normalQueueCount = 0;
        LinkedList<Ticket> normalQueue = new LinkedList();
//        long priorityQueueCount = 0;
        LinkedList<Ticket> priorityQueue = new LinkedList();

        Scanner inputReader = new Scanner(System.in);

//        System.out.print("Informe a largura de banda (Pessoas/minutos):\t");
//        Configurations.setBandwidth(inputReader.nextDouble());
//
//        System.out.print("\nInforme a ocupação desejada (%):\t");
//        Configurations.setDesiredOcupation(inputReader.nextDouble());
//
//        System.out.print("\nInforme o tempo de simulação (segundos):\t");
//        Configurations.setSimulationTime(inputReader.nextDouble());
//
//        System.out.print("\nInforme a taxa de ocorrências de senhas duplas:\t");
//        Configurations.setDoubleTicketRate(inputReader.nextDouble());
        
        for (int i = 0; i < 10; i++) { //Tellers numbers
            for (int j = 0; j < 10; j++) { //Desired occupation
                for (int k = 0; k < 10; k++) { //Double-password rate

                    Info EN = new Info();
                    Info EWchegadas = new Info();
                    Info EWsaidas = new Info();

                    int personCount = 0;
                    int freeTellersQtd = (int) (Configurations.getBandwidth() - 1);

                    double maximumSimulationTime = Configurations.getMaximumSimulationTime();
                    double totalGeneratedServiceTime = 0;

                    boolean lastSimulationTime = false;

                    Stack<Teller> occupiedTellers = new Stack<>();
                    Stack<Teller> freeTellers = new Stack<>();
                    for (int I = 0; I < freeTellersQtd; I++) {
                        freeTellers.push(new Teller());
                    }

                    Teller specialTeller = Teller.getSpecialTeller();
                    Teller actualTeller = null;

                    nextArrival = Person.generateArrivalTime(elapsedTime);
                    while (!lastSimulationTime || (lastSimulationTime && occupiedTellers.isEmpty())) {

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

                        if (elapsedTime == nextArrival) {
                            personCount++;
                            Ticket actualPersonTicket = Ticket.getTicket(); //Generate person's type
                            actualPersonTicket.serviceTime = Person.generateServiceTime();//Generate person's service time

                            totalGeneratedServiceTime += actualPersonTicket.serviceTime;

                            if (actualPersonTicket.type == TicketType.NORMAL) {

                                if (freeTellers.size() > 0 && normalQueue.isEmpty()) { //TODO verificar
                                    actualTeller = freeTellers.pop();
//                        actualTeller.lastPersonType = actualPersonTicket.type;
                                    ocupationSum = atenderCliente(actualPersonTicket, actualTeller, elapsedTime, ocupationSum);
                                    occupiedTellers.push(actualTeller);
                                } //                    else if (priorityQueue.isEmpty() && Teller.SPECIAL_TELLER_FREE) {
                                //                        Teller.SPECIAL_TELLER_FREE = false;
                                ////                        specialTeller.serviceTime = elapsedTime + actualPersonTicket.serviceTime;
                                ////                        specialTeller.lastPersonType = actualPersonTicket.type;
                                //                        ocupationSum = atenderCliente(actualPersonTicket, specialTeller, elapsedTime, ocupationSum);
                                ////                        ocupationSum += (specialTeller.serviceTime - elapsedTime);
                                //                    }
                                else {
                                    normalQueue.add(actualPersonTicket);
                                }
                            } else if (actualPersonTicket.type == TicketType.SPECIAL) {
                                if (Teller.SPECIAL_TELLER_FREE && priorityQueue.isEmpty()) { //TODO verificar
                                    Teller.SPECIAL_TELLER_FREE = false;
//                        specialTeller.serviceTime = elapsedTime + generatedServiceTime;
//                        specialTeller.lastPersonType = actualPersonTicket.type;
//                        ocupationSum += (specialTeller.serviceTime - elapsedTime);
                                    ocupationSum = atenderCliente(actualPersonTicket, specialTeller, elapsedTime, ocupationSum);
                                } else if (freeTellers.size() > 0 && normalQueue.isEmpty()) {//TODO verificar
//                        if (freeTellers.size() > 0) {
                                    actualTeller = freeTellers.pop();
//                            actualTeller.lastPersonType = actualPersonTicket.type;
//                            actualTeller.serviceTime = elapsedTime + generatedServiceTime;
//                            ocupationSum += (actualTeller.serviceTime - elapsedTime);
                                    ocupationSum = atenderCliente(actualPersonTicket, actualTeller, elapsedTime, ocupationSum);
                                    occupiedTellers.push(actualTeller);
//                        } else {
//                            priorityQueue.add(actualPersonTicket);
//                        }
                                } else {
                                    priorityQueue.add(actualPersonTicket);
                                }
                            } else if (actualPersonTicket.type == TicketType.SPECIAL_AND_NORMAL) { //IF statement only for readability
                                if (Teller.SPECIAL_TELLER_FREE && priorityQueue.isEmpty()) { //TODO verificar
                                    Teller.SPECIAL_TELLER_FREE = false;
//                        specialTeller.serviceTime = elapsedTime + generatedServiceTime;
//                        specialTeller.lastPersonType = actualPersonTicket.type;
//                        ocupationSum += (specialTeller.serviceTime - elapsedTime);
                                    ocupationSum = atenderCliente(actualPersonTicket, specialTeller, elapsedTime, ocupationSum);
                                } else if (freeTellers.size() > 0 && normalQueue.isEmpty()) {
                                    actualTeller = freeTellers.pop();
//                        actualTeller.lastPersonType = actualPersonTicket.type;
//                        actualTeller.serviceTime = elapsedTime + generatedServiceTime;
//                        ocupationSum += (actualTeller.serviceTime - elapsedTime);
                                    ocupationSum = atenderCliente(actualPersonTicket, actualTeller, elapsedTime, ocupationSum);
                                    occupiedTellers.push(actualTeller);
                                } else {
                                    priorityQueue.add(actualPersonTicket);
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
                            //Person left

                            if (actualTeller.isSpecial()) {
                                if (!priorityQueue.isEmpty()) {
                                    ocupationSum = atenderCliente(priorityQueue.remove(), actualTeller, elapsedTime, ocupationSum);
                                } else if (!normalQueue.isEmpty()) {
                                    ocupationSum = atenderCliente(normalQueue.remove(), actualTeller, elapsedTime, ocupationSum);
                                } else {
                                    Teller.SPECIAL_TELLER_FREE = true;
                                }
                            } else {
                                //Some normal person has left from normal teller
                                Ticket priorityNormalClient = null;
                                for (Iterator<Ticket> it = priorityQueue.iterator(); it.hasNext();) {
                                    Ticket t = it.next();
                                    if (t.type == TicketType.SPECIAL_AND_NORMAL) {
                                        priorityNormalClient = t;
                                        break;
                                    }
                                }
                                if (!normalQueue.isEmpty() && !priorityQueue.isEmpty() && priorityNormalClient != null && priorityQueue.peek().type == TicketType.SPECIAL_AND_NORMAL) {

                                    Ticket normalClient = normalQueue.peek();
                                    if (normalClient.normalTicketNumber < priorityNormalClient.normalTicketNumber) {
                                        ocupationSum = atenderCliente(normalQueue.remove(), actualTeller, elapsedTime, ocupationSum);
                                    } else {
                                        ocupationSum = atenderCliente(priorityQueue.remove(), actualTeller, elapsedTime, ocupationSum);
                                    }
                                } else if (!normalQueue.isEmpty()) {
                                    ocupationSum = atenderCliente(normalQueue.remove(), actualTeller, elapsedTime, ocupationSum);
                                } else if (!priorityQueue.isEmpty()) {
                                    ocupationSum = atenderCliente(priorityQueue.remove(), actualTeller, elapsedTime, ocupationSum);
                                } else {
                                    liberarCaixaAtual(actualTeller, occupiedTellers, freeTellers);
                                }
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
//        double calculatedOcupation = (ocupationSum / (elapsedTime * (double) Configurations.getBandwidth()));
                    double calculatedOcupation = ocupationSum / elapsedTime;
                    calculatedOcupation = calculatedOcupation / (double) Configurations.getBandwidth();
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
        }
    }

    public static void liberarCaixaAtual(Teller actualTeller, Stack<Teller> occupiedTellers, Stack<Teller> freeTellers) {
        if (actualTeller.isSpecial()) {
            System.out.println("ERROR");
            System.exit(1);
        }
        actualTeller.serviceTime = 0.0D;
        occupiedTellers.remove(actualTeller);
        freeTellers.push(actualTeller);
    }

    public static double atenderCliente(Ticket person, Teller actualTeller, double elapsedTime, double ocupationSum) {
        //Caixa especial atendendo alguém da fila especial
        actualTeller.lastPersonType = person.type;
        actualTeller.serviceTime = elapsedTime + person.serviceTime;
        ocupationSum += (actualTeller.serviceTime - elapsedTime);
        return ocupationSum;
    }

//    public static double atenderClienteNormal(Ticket person, Teller actualTeller, double elapsedTime, double ocupationSum) {
//        //Caixa especial atendendo alguém da fila convencional
//        //pq a fila especial não tem ninguém
//        actualTeller.lastPersonType = person.type;
//        actualTeller.serviceTime = elapsedTime + person.serviceTime;
//        ocupationSum += (actualTeller.serviceTime - elapsedTime);
//        return ocupationSum;
//    }
}
