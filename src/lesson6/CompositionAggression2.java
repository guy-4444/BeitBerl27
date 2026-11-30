package lesson6;

public class CompositionAggression2 {

    public void start() {

        Car c2 = new Car("Mitsubishi", "Gas", 100);
        Engine e2 = c2.engine;
        c2 = null;

        Car c3 = new Car("Mitsubishi", new Engine("Gas", 100));
        c3 = null;

        Engine e4 = new Engine("Gas", 100);
        Car c4 = new Car("Mitsubishi", e4);
        Car c5 = new Car("Mercedes", e4);
        c4.engine.hp = 200;
        c4 = null;
    }


    class Car {
        String model;
        Engine engine;

        public Car(String model, String type, int hp) {
            this.model = model;
            Engine e = new Engine(type, hp);
            this.engine = e;
        }

        public Car(String model, Engine engine) {
            this.model = model;
            this.engine = engine;
        }
    }

    class Engine {
        String type;
        int hp;

        public Engine(String type, int hp) {
            this.type = type;
            this.hp = hp;
        }
    }
}
