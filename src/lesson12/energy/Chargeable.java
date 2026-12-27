package lesson12.energy;

public interface Chargeable {

    int battery[] = {100};

    default int batteryStatus() {
        return battery[0];
    }

    void input(String type);
    void charge();

    default void recycle() {
        System.out.println("Charge and recycle it!");
    }

}
