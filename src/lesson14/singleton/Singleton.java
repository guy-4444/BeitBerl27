package lesson14.singleton;

public class Singleton {

    private static Singleton instance;
    private String name;

    public static void init(String name) {
        if (instance == null) {
            instance = new Singleton(name);
        }
    }

    public Singleton(String name) {
        this.name = name;
    }

    public static Singleton getInstance() {
        return instance;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
