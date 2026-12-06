package lesson7;

public class Passenger extends Airplane {

    private int passengers = 0;

    public Passenger(String model, int speed, int crew) {
        super(model, speed, crew);
    }

    public int getPassengers() {
        return passengers;
    }

    public Passenger setPassengers(int passengers) {
        this.passengers = passengers;
        return this;
    }

    public void loadLuggage() {
        System.out.println(getModel() + " - loadLuggage");
    }

    public void unloadLuggage() {
        System.out.println(getModel() + " - unloadLuggage");
    }

    @Override
    public void takeOff() {
        System.out.println(getModel() + " - Taking off from the airport, nice and relaxed.");
    }

    @Override
    public String toString() {
        String fromParent = super.toString();
        return fromParent + " | Passengers: " + passengers;
    }
}
