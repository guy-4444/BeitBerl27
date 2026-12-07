package lesson8.warsimulator;

public final class Aircraft extends Unit {

    public Aircraft(String name, int hp, int atk, int def) {
        super(name, hp, atk, def);
    }

    @Override
    public void taunt() {
        System.out.println(getName() + "flyingggg");
    }

    @Override
    public String toString() {
        return String.format("%-8s | %s",
                "Aircraft", super.toString());
    }
}
