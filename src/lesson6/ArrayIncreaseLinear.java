package lesson6;

public class ArrayIncreaseLinear {

    private Property[] properties = new Property[0];

    public void start() {


        addNew("aaaa", 1_000_000);
        addNew("bbbb", 2_000_000);
        addNew("cccc", 3_000_000);
        addNew("dddd", 4_000_000);
        addNew("eeee", 5_000_000);
    }

    private void addNew(String address, int price) {
        Property p = new Property(address, price);

        int currentSize = properties.length;
        int newSize = currentSize + 1;

        Property[] temp = new Property[newSize];
        for (int i = 0; i < currentSize; i++) {
            temp[i] = properties[i];
        }

        temp[temp.length - 1] = p;

        properties = temp;
    }


}
