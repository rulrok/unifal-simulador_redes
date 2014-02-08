package simulador_pacotes;

public class Teller {

//    int queueSize = 0;
//    boolean free = true;
    static int ID_COUNTER = 1;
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
