package lesson6;

public class ArrayIncreaseExp {

    private Property[] properties = new Property[2];
    private int logicSize = 0;

    public void start() {
        addNew("aaaa", 1_000_000);
        addNew("bbbb", 2_000_000);
        addNew("cccc", 3_000_000);
        addNew("dddd", 4_000_000);
        addNew("eeee", 5_000_000);
    }

    private void addNew(String address, int price) {
        validateSize();

        Property p = new Property(address, price);
        properties[logicSize] = p;
        logicSize++;
    }

    private void validateSize() {
        if (logicSize >= properties.length) {
            Property[] temp = new Property[properties.length * 2];
            for (int i = 0; i < properties.length; i++) {
                temp[i] = properties[i];
            }
            properties = temp;
        }
    }

}
