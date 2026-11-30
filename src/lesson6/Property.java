package lesson6;

public class Property {

    private final int MIN_ADDRESS_SIZE = 4;

    private String address;
    private int price;

    public Property(String address, int price) {
        this.address = address;
        this.price = price;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        if (address == null) {
            System.out.println("Address is null");
            return;
        }

        if (address.length() == 0) {
            System.out.println("Address is empty");
            return;
        }

        if (address.length() < MIN_ADDRESS_SIZE) {
            System.out.println("Address too short");
            return;
        }

        if (!address.isBlank()) {
            System.out.println("Blank Address");
            return;
        }

        this.address = address;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }
}
