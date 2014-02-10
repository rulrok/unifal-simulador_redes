/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package simulador_pacotes;

import java.util.Random;

/**
 *
 * @author rulrok
 */
public class Ticket {

    private static final Random r = Configurations.r;

    TicketType type;
    double serviceTime;
    long normalTicketNumber;
    long specialTicketNumber;

    static long NORMAL_SEQUENCE_NUMBERS = 1;
    static long SPECIAL_SEQUENCE_NUMBERS = 1;
    static long SPECIAL_NORMAL_SEQUENCE;

    public static Ticket getTicket() {
        return new Ticket();
    }

    private Ticket() {
        double random;

        random = r.nextInt(100_000) % 10000;
        random /= 10_000;
        random = 1 - random;
        if (random <= Configurations.getPriorityPersonRate() / 100) {
            random = r.nextInt(100_000) % 10000;
            random /= 10_000;
            random = 1 - random;
            if (random <= Configurations.getDoubleTicketRate() / 100) {
                type = TicketType.SPECIAL_AND_NORMAL;
                specialTicketNumber = SPECIAL_SEQUENCE_NUMBERS++;
                normalTicketNumber = NORMAL_SEQUENCE_NUMBERS++;
                SPECIAL_NORMAL_SEQUENCE++;
            } else {
                type = TicketType.SPECIAL;
                specialTicketNumber = SPECIAL_SEQUENCE_NUMBERS++;
                normalTicketNumber = Long.MAX_VALUE;
            }
        } else {
            normalTicketNumber = NORMAL_SEQUENCE_NUMBERS++;
            specialTicketNumber = Long.MAX_VALUE;
            type = TicketType.NORMAL;
        }

    }

    public static void relatorio() {
        long count = NORMAL_SEQUENCE_NUMBERS + SPECIAL_SEQUENCE_NUMBERS + SPECIAL_NORMAL_SEQUENCE;
        System.out.println("Total");
        System.out.println("Normal: " + (NORMAL_SEQUENCE_NUMBERS * 100 / count));
        System.out.println("Special: " + (SPECIAL_SEQUENCE_NUMBERS * 100 / count));
        System.out.println("Both: " + (SPECIAL_NORMAL_SEQUENCE * 100 / count));
    }
}

enum TicketType {

    NORMAL, SPECIAL, SPECIAL_AND_NORMAL;
}
