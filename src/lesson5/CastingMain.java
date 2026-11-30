package lesson5;

public class CastingMain {

    public void start() {
        System.out.println(" - - -CastingMain- - - ");

        parsing();
        if (true) {
            return;
        }
        // Widening Casting (Auto casting):
        // byte → short → char → int → long → float → double

        // Narrowing Casting (Manually needed):
        // double → float → long → int → char → short → byte

        byte b = 1;
        short s = 1;
        int i = 10;
        long l = 0b111011001110100_0000_0000_0000_0000_0000_0000_0000L;
        float f = 1.0F;
        double d = 1.0;

        int x = 12;
        int y = 5;
        double z1 = (double) x / y;
        double z2 = (double) (x / y);
        System.out.println("Z1: " + z1);
        System.out.println("Z2: " + z2);

        g(b);
        g(s);
        g(i);
        g(l);
        g(3.0f);

        g(10);

        parsing();
    }

    public void f1(int x) {
        System.out.println(x);
    }

    public void f2(long x) {
        System.out.println(x);
    }

    public void f3(float x) {
        System.out.println(x);
    }

    public void f4(double x) {
        System.out.println(x);
    }

    public void g(byte a) {
        System.out.println("byte: " + a);
    }

    public void g(short a) {
        System.out.println("short: " + a);
    }

    public void g(int a) {
        System.out.println("int: " + a);
    }

    public void g(long a) {
        System.out.println("long: " + a);
    }

    public void g(double a) {
        System.out.println("double: " + a);
    }

    public void g(float a) {
        System.out.println("float: " + a);
    }




    private void parsing() {
        float f1;
        Float f2;

        String input = "123.5";
        double d1 = Double.parseDouble(input);
        double d2 = Double.valueOf(input);

        int cage = getCage("Simba");
        if (cage == -1) {
            System.out.println("No such animal in the zoo!");
        } else {
            System.out.println("Cage of Simba = " + cage);
        }

        int balance = getBalance("Simba");
        if (cage == -1) {
            System.out.println("No such Balance for user!");
        } else {
            System.out.println("Balance of user = " + balance);
        }
    }

    private int getCage(String name) {
        if (name.isBlank()) {
            return -1;
        }
        return 5;
    }

    private int getBalance(String name) {
        if (name.isBlank()) {
            return -1;
        }
        return -5000;
    }
}


/**
 *  10,000,000,00010 = 10 0101 0100 0000 1011 1110 0100 0000 0000
 *       1,410,065,40810 = 101 0100 0000 1011 1110 0100 0000 0000
 */