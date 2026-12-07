package lesson8.warsimulator;

public abstract class Unit {

    private static int RUNNING_ID = 0;

    private String name;
    private int id;
    private int hp;
    private int atk;
    private int def;
    private boolean isInDeck = false;

    public Unit(String name, int hp, int atk, int def) {
        this.id = 1000 + RUNNING_ID++;
        this.name = name;
        this.hp = hp;
        this.atk = atk;
        this.def = def;
    }

    public String getName() {
        return name;
    }

    public final
    boolean isInDeck() {
        return isInDeck;
    }

    public final void addToDeck() {
        isInDeck = true;
    }

    public final void removeFromDeck() {
        isInDeck = false;
    }

    public abstract void taunt();

    @Override
    public String toString() {
        return String.format("#%d | %-16s | HP: %3d | ATK: %3d | DEF: %3d",
                id, getName(), hp, atk, def);
    }
}
