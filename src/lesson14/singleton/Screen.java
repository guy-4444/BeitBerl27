package lesson14.singleton;

public class Screen {

    private String name = "";

    public Screen(String name) {
        this.name = name;
    }

    public void open() {
        DB.getInstance().increase();
    }



}
