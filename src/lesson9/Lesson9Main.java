package lesson9;

public class Lesson9Main {

    public void start() {
        System.out.println(" - - -Lesson9Main- - - ");

        Car[] cars = {
                new Car("Avi", "Mitsubishi", "Carisma", 100_000, false, 100_000),
                new Car("Eli", "Mitsubishi", "Pajero", 100_000, false, 110_000),
                new Car("Tom", "Mitsubishi", "Carisma", 120_000, true, 90_000),
                new Car("Tom", "Toyota", "Corrola", 120_000, false, 700_000),
        };

        Car searchCar = new Car("", "Mitsubishi", "Carisma", 150_000, false, 80_000);

        for (Car c : cars) {
            if (c.equals(searchCar)) {
                System.out.println(c);
            }
        }

        
        Car c1 = new Car("Avi", "Mitsubishi", "Carisma", 100_000, false, 100_000);
        Car c2 = new Car("Eli", "Mitsubishi", "Carisma", 120_000, false, 100_000);
    }

}