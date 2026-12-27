package lesson13;

public class ExceptionFinally {

    public void start() {

        finallyDemo1();
        finallyDemo2();

    }

    private void finallyDemo1() {
        try {
            System.out.println("A");
            String s  = "0";
            int i = Integer.valueOf(s);
            System.out.println("B");
            int i2 = 10 / i;
            System.out.println("C");

        } catch (NumberFormatException ex) {
            System.out.println("X");

        } catch (ArithmeticException ex) {
            System.out.println("Y");

        } finally {
            System.out.println("Z");

        }
    }

    private void finallyDemo2() {
        // finally will call also if no NumberFormatException was triggered (Dividing by zero bug)
        try {
            System.out.println("A");
            String s  = "0";
            int i = Integer.valueOf(s);
            System.out.println("B");
            int i2 = 10 / i;
            System.out.println("C");

        } catch (NumberFormatException ex) {
            System.out.println("X");

        } finally {
            System.out.println("Z");

        }
    }


}
