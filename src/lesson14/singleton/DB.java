package lesson14.singleton;

public class DB {

    private static DB db;


    private String name = "";
    private int counter = 0;

    public static void init(String name) {
        if (db == null) {
            db = new DB(name);
        }
    }

    private DB(String name) {
        this.name = name;
    }

    public static DB getInstance() {
        return db;
    }

    public int getCounter() {
        return counter;
    }

    public void increase() {
        counter++;
    }

    public void print() {
        System.out.println(name + ": " + counter);
    }
}
