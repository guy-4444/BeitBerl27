package lesson13;

public class ExceptionTutorial {

    public void start() {

        try {
            String s = "a";
            int i = Integer.valueOf(s);
        } catch (NumberFormatException ex) {
            System.out.println(ex.getMessage());
        }

        try {
            int i = 0;
            int i2 = 10 / i;
        } catch (ArithmeticException ex) {
            System.out.println(ex.getMessage());
        }


        try {
            String s = "a";
            int i = Integer.valueOf(s);
            int i2 = 10 / i;
        } catch (NumberFormatException ex) {
            System.out.println(ex.getMessage());
        } catch (ArithmeticException ex) {
            System.out.println(ex.getMessage());
        }
    }

}
