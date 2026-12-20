package lesson11;

public class Smartwatch implements Stepable {

    private String name;
    private StepDetector stepDetector;

    private int steps = 0;

    public Smartwatch(String name) {
        this.name = name;
    }

    public void on() {
        stepDetector = new StepDetector();
        stepDetector.setMyStepable(this);
        stepDetector.start();
    }

    public void off() {
        stepDetector.stop();

    }

    public void updateScreen() {
        System.out.println(name + " Screen: " + steps + " steps");
    }

    @Override
    public void stepDetected() {
        ++steps;
        updateScreen();
    }
}
