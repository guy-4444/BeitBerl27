package lesson12.energy;

public interface Recycleable {

    default void recycle() {
        System.out.println("Recycleable recycle");

        calculate();
    }

    private void calculate() {

    }
}
