package lesson8.warsimulator;

public class Armor extends Unit {

    private int speed;

    public Armor(String name, int hp, int atk, int def, int speed) {
        super(name, hp, atk, def);
        this.speed = speed;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    @Override
    public void taunt() {
        System.out.println(getName() + " to your service. Sir!");
    }

    @Override
    public String toString() {
        return String.format("%-8s | %s | Speed: %d km/h",
                "Armor", super.toString(), speed);
    }
}
