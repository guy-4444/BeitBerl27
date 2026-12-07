package lesson8.warsimulator;

public class Naval extends Unit {

    public Naval(String name, int hp, int atk, int def) {
        super(name, hp, atk, def);
    }

    @Override
    public void taunt() {
        System.out.println("-");
    }

    @Override
    public String toString() {
        return String.format("%-8s | %s",
                "Naval", super.toString());
    }
}
