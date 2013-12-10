package simulador_pacotes;

/**
 *
 * @author Reuel
 */
public enum Size {

    BITS("bits"), BYTES("Bytes"), KBYTES("KBytes"), MBYTES("MBytes"), GBYTES("GBytes");

    private double length;
    private String unitName;

    private Size() {
    }

    private Size(String unit) {
        this.unitName = unit;
    }

    public double getLength() {
        return length;
    }

    public Size setLength(double length) {
        this.length = length;
        return this;
    }

    @Override
    public String toString() {
        return Double.toString(length).concat(unitName);
    }

}
