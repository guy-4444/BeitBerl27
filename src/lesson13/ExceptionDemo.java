package lesson13;

public class ExceptionDemo {

    public void start() {

        Car c = new Car(180);


        c.drive(100);
        c.hit(100);

        try {
            System.out.println("A");
            c.hit(100);
            System.out.println("B");
            try {
                c.drive(-10);
            } catch (NumberFormatException ex){}

            System.out.println("C");
            String inputSpeed = "100.0";
            System.out.println("D");
            c.drive(Integer.valueOf(inputSpeed));
            System.out.println("E");
        } catch (CarException ex) {
            System.out.println("Z " + ex.getMessage());
        } catch (HitException ex) {
            System.out.println("Z " + ex.getMessage());
        }


        System.out.println("Game Over");


    }


    class Car {

        private int topSpeed;
        private int hp = 1000;

        public Car(int topSpeed) {
            this.topSpeed = topSpeed;
        }

        public int drive(int speed) {
            if (speed < 0) {
                throw new CarException("Can't drive negative speed. speed=" + speed + " , topSpeed = " + topSpeed);
            }
            if (speed == 0) {
                CarException ce = CarException.exception("You're standing.", speed, topSpeed);
                throw ce;
            }
            if (speed > topSpeed) {
                throw CarException.exception("Too fast to drive.", speed, topSpeed);
            }


            System.out.println("driving - " + speed);

            return (topSpeed - speed) / 5;
        }

        public void hit(int value) {
            if (value < 0) {
                throw new HitException("Can't hit negative value.");
            }

            this.hp -= value;
            System.out.println("HP: " + hp);
        }


    }


}
