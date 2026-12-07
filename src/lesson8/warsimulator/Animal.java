package lesson8.warsimulator;

public class Animal extends Infantry {

    public Animal(String name, int hp, int atk, int def) {
        super(name, hp, atk, def);
    }

    @Override
    public void die() {

    }

    @Override
    public String getName() {
        return super.getName() + "*";
    }
}
