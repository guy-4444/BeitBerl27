package lesson11.smarthouse;

public class Lightbulb {

    private String name;
    private boolean isOn = false;

    public Lightbulb(String name) {
        this.name = name;
    }

    public void toggle() {
        isOn = !isOn;
        String status = isOn ? " is on" : " is off";
        System.out.println(name + status);
    }
}
