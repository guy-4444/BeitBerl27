package lesson11.smarthouse;

import java.util.Timer;
import java.util.TimerTask;

public class Micro {

    private Timer timer = new Timer();

    private String name;
    private boolean isOn = false;

    public Micro(String name) {
        this.name = name;
    }

    public void startHeating(int sec) {
        if (isOn) {
            System.out.println(name + " already working!");
            return;
        }

        isOn = true;
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                System.out.println("Beep, Beep, Beep. Food is ready!");
                isOn = false;
                timer.cancel();
            }
        }, sec * 1000);

        System.out.println(name + " started");
    }
}
