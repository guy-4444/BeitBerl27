package lesson7;

public class Airplane extends Object{

    private static int RUNNING_ID = 0;

    private int id;
    private String model;
    private int topSpeed;
    private int speed;
    private int crew;
    protected int fuel = 100;
    private String color = "White";

    public Airplane(String model, int topSpeed, int crew) {
        this.id = 1000 + RUNNING_ID++;
        this.model = model;
        this.topSpeed = topSpeed;
        this.crew = crew;
    }

    public int getId() {
        return id;
    }

    public String getModel() {
        return model;
    }

    public int getTopSpeed() {
        return topSpeed;
    }

    public int getCrew() {
        return crew;
    }

    public Airplane setCrew(int crew) {
        this.crew = crew;
        return this;
    }

    public String getColor() {
        return color;
    }

    public Airplane setColor(String color) {
        this.color = color;
        return this;
    }

    public void setSpeed(int speed) {
        if (speed > topSpeed) {
            System.out.println("too high value - reach speed limit");
            return;
        }
        this.speed = speed;
    }

    public int getSpeed() {
        return speed;
    }

    public int getFuel() {
        return fuel;
    }

    public void takeOff() {
        System.out.println(model + " - takeOff (?)");
    }

    public void land() {
        System.out.println(model + " - land");
    }

    @Override
    public String toString() {
        return String.format(
                "◎v◎ [%s] %-12s | Speed: %4d | Crew: %2d | Color: %-10s ◎v◎",
                id, model, topSpeed, crew, color
        );
    }
}
