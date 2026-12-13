package lesson9;

public class Vehicle {

    private String owner;
    private String manufacturer;
    private String model;
    private int km;
    private int price;

    public Vehicle(String owner, String manufacturer, String model, int km, int price) {
        this.owner = owner;
        this.manufacturer = manufacturer;
        this.model = model;
        this.km = km;
        this.price = price;
    }

    @Override
    public String toString() {
        return "owner=" + owner +
                ", model=" + manufacturer + " " + model +
                ", km=" + km +
                ", price=" + price;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Vehicle)){
            return false;
        }
        Vehicle otherVehicle = (Vehicle) other;
        return (this.manufacturer.equals(otherVehicle.manufacturer)
                &&  this.model.equals(otherVehicle.model));
    }
}
