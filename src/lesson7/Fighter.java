package lesson7;

public class Fighter extends Airplane {

    public enum Type {
        Land, Naval
    }

    private Type type;
    private int numOfAmmo = 0;

    public Fighter(String model, int speed, int crew, Type type) {
        super(model, speed, crew);
        this.type = type;
    }

    public Type getFighterTakeOffType() {
        return type;
    }

    public Fighter setFighterTakeOffType(Type type) {
        this.type = type;
        return this;
    }

    public void loadAmmo() {
        numOfAmmo++;
        System.out.println(getModel() + " - loadAmmo: " + numOfAmmo);
    }

    public void unloadAmmo() {
        numOfAmmo = 0;
        System.out.println(getModel() + " - unloadAmmo");
    }

    public void fire() {
        if (numOfAmmo <= 0) {
            System.out.println(getModel() + " can't fire - mo ammo left");
            return;
        }
        if (getSpeed() < 100) {
            System.out.println(getModel() + " can't fire - too slow");
            return;
        }

        fuel--;
        numOfAmmo--;
        System.out.println(getModel() + " - fired. " + numOfAmmo + " ammo left");
    }
}
