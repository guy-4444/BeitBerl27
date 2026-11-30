package lesson6;

public class CompositionAggression {

    public void start() {

        Car c1 = new Car("Mitsubishi", "Gas", 100);
        c1 = null;
    }


    class Car {
        String model;
        String type;
        int hp;

        public Car(String model, String type, int hp) {
            this.model = model;
            this.type = type;
            this.hp = hp;
        }
    }
}
