package lesson11.smarthouse;

import lesson11.Smartring;
import lesson11.Smartwatch;

public class SmartHouse {

    Button b1;
    Button b2;
    Button b3;
    Button b4;

    public void start() {
        System.out.println(" - - -SmartHouse- - - ");

        Lightbulb l1 = new Lightbulb("Room 1");
        Lightbulb l2 = new Lightbulb("Kitchen");
        Micro m = new Micro("Bosch Micro");

        b1 = new Button("Button-1");
        b2 = new Button("Button-2");
        b3 = new Button("Button-3");
        b4 = new Button("Button-4");





        Button.OnTouchListener listener1 = new Button.OnTouchListener() {
            @Override
            public void onTouch() {
                l1.toggle();
            }
        };

        Button.OnTouchListener listener2 = new Button.OnTouchListener() {
            @Override
            public void onTouch() {
                l2.toggle();
            }
        };

        b1.setOnTouchListener(listener1);
        b2.setOnTouchListener(listener2);


        b3.setOnTouchListener(() -> m.startHeating(3));

        b4.setOnTouchListener(() -> {
            m.startHeating(10);
            System.out.println("");
        });

        ScrollButton scrollButton = new ScrollButton("New Button");

        ScrollButton.OnTouchListener onScrollTouchListener = new ScrollButton.OnTouchListener() {
            @Override
            public void onTouch() {
                m.startHeating(5);
            }

            @Override
            public void onScroll(int value) {
                m.startHeating(value);
            }
        };
        scrollButton.setOnTouchListener(onScrollTouchListener);

        //userActions();
    }

    private void userActions() {
        b1.touch();
        b1.touch();
        b2.touch();
        b3.touch();
        b3.touch();
    }
}
