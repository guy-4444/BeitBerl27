package lesson6;

public class BuilderMain {

    public void start() {

        Animal[] animals = new Animal[]{
                new Animal(Animal.TYPE.MAMMAL, "Lion", 40)
                        .setRunningSpeed(40),
                new Animal(Animal.TYPE.MAMMAL, "Tiger", 40)
                        .setRunningSpeed(50)
                        .setSwimmingSpeed(5),
        };

    }


    class Animal {

        enum TYPE {
            MAMMAL,
            REPTILE,
            INSECT,
            FISH
        }

        private TYPE type;
        private String name;
        private int age;
        private double runningSpeed = 0.0;
        private double flyingSpeed = 0.0;
        private double swimmingSpeed = 0.0;

        public Animal(TYPE type, String name, int age) {
            this.type = type;
            this.name = name;
            this.age = age;
        }

        public TYPE getType() {
            return type;
        }

        public String getName() {
            return name;
        }

        public int getAge() {
            return age;
        }

        public double getRunningSpeed() {
            return runningSpeed;
        }

        public double getFlyingSpeed() {
            return flyingSpeed;
        }

        public double getSwimmingSpeed() {
            return swimmingSpeed;
        }



        /////// SETTERS ///////////
        public Animal setRunningSpeed(double runningSpeed) {
            this.runningSpeed = runningSpeed;
            return this;
        }

        public Animal setFlyingSpeed(double flyingSpeed) {
            this.flyingSpeed = flyingSpeed;
            return this;
        }

        public Animal setSwimmingSpeed(double swimmingSpeed) {
            this.swimmingSpeed = swimmingSpeed;
            return this;
        }
    }
}
