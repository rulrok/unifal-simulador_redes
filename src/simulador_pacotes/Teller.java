package simulador_pacotes;

public class Teller {

//    int queueSize = 0;
//    boolean free = true;
    static int ID_COUNTER = 1;
    static boolean SPECIAL_TELLER_FREE = true;
    static int SPECIAL_TELLER_ID = 7000;
    TicketType lastPersonType;

    private static Teller specialTeller;

    double serviceTime = 0.0D;
    int id;

    {
        id = ID_COUNTER++;
    }

    public static Teller getSpecialTeller() {
        if (specialTeller == null) {
            specialTeller = new Teller();
            specialTeller.id = SPECIAL_TELLER_ID;
//            ID_COUNTER++;
        }
        return specialTeller;
    }

    public boolean isSpecial() {
        return id == SPECIAL_TELLER_ID;
    }

    @Override
    public String toString() {
        if (id == SPECIAL_TELLER_ID) {
            return "Teller [SPECIAL]";
        } else {
            return "Teller [" + id + "]";
        }
    }

}
