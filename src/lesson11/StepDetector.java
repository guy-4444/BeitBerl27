package lesson11;

import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

public class StepDetector {

    private Timer timer;
    private final Random random = new Random();

    private Stepable myStepable;

    public void setMyStepable(Stepable myStepable) {
        this.myStepable = myStepable;
    }

    public void start() {
        timer = new Timer();
        scheduleNextStep();
    }

    private void scheduleNextStep() {
        int delay = (random.nextInt(15) + 1) * 1000;

        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                isStep();
                scheduleNextStep();
            }
        }, delay);
    }

    public void stop() {
        if (timer != null)
            timer.cancel();
    }

    private void isStep() {
        System.out.println("Step detected!");
        if (myStepable != null) {
            myStepable.stepDetected();
        }
    }

}