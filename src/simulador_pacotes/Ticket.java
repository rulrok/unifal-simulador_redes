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

    TicketType type;
    static long NORMAL_SEQUENCE_NUMBERS = 0;
    static long SPECIAL_SEQUENCE_NUMBERS = 0;
    static long NO_NUMBER = -1;
    long normalSequence;
    long specialSequence;
    private static final Random r = new Random(Configurations.getSeed());

    public static Ticket getTicket() {
        return new Ticket();
    }

    private Ticket() {
        double random;

        random = r.nextInt(100_000) % 10000;
        random /= 10_000;
        random = 1 - random;
        if (random <= Configurations.getPriorityPersonRate()) {
            random = r.nextInt(100_000) % 10000;
            random /= 10_000;
            random = 1 - random;
            if (random <= Configurations.getDoubleTicketRate()) {
                type = TicketType.SPECIAL_AND_NORMAL;
                normalSequence = NORMAL_SEQUENCE_NUMBERS++;
                specialSequence = SPECIAL_SEQUENCE_NUMBERS++;
            } else {
                type = TicketType.SPECIAL;
                specialSequence = SPECIAL_SEQUENCE_NUMBERS++;
                normalSequence = NO_NUMBER;
            }
        } else {
            type = TicketType.NORMAL;
            specialSequence = SPECIAL_SEQUENCE_NUMBERS++;
            normalSequence = NO_NUMBER;
        }

    }

}

enum TicketType {

    NORMAL, SPECIAL, SPECIAL_AND_NORMAL;
}
