package lesson7;

public class PlaneManager {

    public void start() {
        System.out.println(" - - -PlaneManager- - - ");

        Passenger p1 = new Passenger("Boeing 747", 800, 12)
                .setPassengers(200);
        Fighter f1 = new Fighter("F-16", 900, 1, Fighter.Type.Land);
        Fighter f2 = new Fighter("F-18", 1800, 2, Fighter.Type.Naval);
        UAV u1 = new UAV("RQ-9", 600);

        Airplane a = new Airplane("f1", 100, 2);

        Airplane b = p1;
        b.fuel = -1;

        p1.setColor("Blue");
        f1.setColor("Black");

        System.out.println(p1);
        System.out.println(f1);
        System.out.println(f2);
        System.out.println(u1);

        p1.loadLuggage();
        p1.takeOff();

        f1.loadAmmo();
        f1.loadAmmo();
        f1.takeOff();
        f1.setSpeed(1000);
        f1.fire();
        f1.fire();
        f1.fire();


        p1.land();
        f1.land();
    }
}