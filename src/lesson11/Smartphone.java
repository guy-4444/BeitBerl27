package lesson11;

public class Smartphone implements Stepable {

    private String name;
    private StepDetector stepDetector;

    private int steps = 0;

    public Smartphone(String name) {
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

    public void updateApp() {
        System.out.println(name + " App: " + ++steps + " steps");
    }

    @Override
    public void stepDetected() {
        updateApp();
    }
}
