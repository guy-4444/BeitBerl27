package lesson7;

import java.util.Random;

public class PlaneReference {

    public void start() {
        System.out.println(" - - -PlaneManager- - - ");

        Airplane[] planes = new Airplane[5];
        for (int i = 0; i < planes.length; i++) {
            planes[i] = generateRandomAirplane();
        }

        for (Airplane p : planes) {
            System.out.println(p);
        }


        for (Airplane p : planes) {
            if (p instanceof Passenger) {
                ((Passenger) p).loadLuggage();
            }
        }

        for (Airplane p : planes) {
            p.takeOff();
        }




        Airplane a = new Fighter("F16", 200, 2, Fighter.Type.Land);
        a = generateRandomAirplane();
        Fighter f = (Fighter) a;
        Airplane a2 = f;

        a = new Passenger("dsd", 2, 2);
        a.takeOff();

        Passenger p = (Passenger) a;
        p.takeOff();








    }

    private Airplane generateRandomAirplane() {
        int rand = new Random().nextInt(10);
        switch (rand) {
            case 0:
                return new Passenger("Boeing 747", 920, 2);
            case 1:
                return new Passenger("Airbus A380", 945, 2);
            case 2:
                return new Passenger("Boeing 737", 850, 2);
            case 3:
                return new Passenger("Airbus A320", 840, 2);
            case 4:
                return new Fighter("F-22 Raptor", 2410, 1, Fighter.Type.Land);
            case 5:
                return new Fighter("F-16 Falcon", 2120, 1, Fighter.Type.Land);
            case 6:
                return new Fighter("F-18 Hornet", 1915, 1, Fighter.Type.Naval);
            case 7:
                return new Fighter("F-14 Tomcat", 2485, 2, Fighter.Type.Naval);
            case 8:
                return new UAV("Zik", 175);
            case 9:
                return new UAV("Eitan", 220);
            default:
                throw new IllegalStateException("Unexpected value: " + rand);
        }
    }
}