package simulador_pacotes;

public class Teller {

//    int queueSize = 0;
//    boolean free = true;
    static int ID_COUNTER = 1;
    static boolean SPECIAL_TELLER_FREE = true;
    TicketType lastPersonType;

    double serviceTime = 0.0D;
    int id;

    {
        id = ID_COUNTER++;
    }

    @Override
    public String toString() {
        return "Teller [" + id + "]";
    }

}
