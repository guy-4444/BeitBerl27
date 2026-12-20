package lesson11;

public class Smartring implements Stepable {

    private String name;
    private StepDetector stepDetector;

    private int steps = 0;

    public Smartring(String name) {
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

    public void updateLeds() {
        System.out.println(name + " Led blink");
    }

    @Override
    public void stepDetected() {
        updateLeds();
    }
}
