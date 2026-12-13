package lesson9;

public class Car extends Vehicle {

    private boolean isElectric;

    public Car(String owner, String manufacturer, String model, int km, boolean isElectric, int price) {
        super(owner, manufacturer, model, km, price);
        this.isElectric = isElectric;
    }


    @Override
    public String toString() {
        return super.toString() + "Car{" +
                "isElectric=" + isElectric +
                '}';
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Car)) {
            return false;
        }

        Car otherCar = (Car) other;
        return super.equals(other) && (this.isElectric == otherCar.isElectric);
    }


}
