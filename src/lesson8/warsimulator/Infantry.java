package lesson8.warsimulator;

import java.util.Arrays;

public class Infantry extends Unit {

    private String[] equipment;

    public Infantry(String name, int hp, int atk, int def) {
        super(name, hp, atk, def);
        equipment = new String[0];
    }

    public void die() {

    }

    @Override
    public void taunt() {
        System.out.println("Hi, I am " + getName());
    }

    public Infantry addEquipment(String e) {
        int currentSize = equipment.length;
        int newSize = currentSize + 1;

        String[] temp = new String[newSize];
        for (int i = 0; i < currentSize; i++) {
            temp[i] = equipment[i];
        }

        temp[temp.length - 1] = e;
        equipment = temp;

        return this;
    }

    public int equipmentSize() {
        return equipment.length;
    }

    @Override
    public String toString() {
        return String.format("%-8s | %s | Equipment: %s",
                "Infantry", super.toString(), Arrays.toString(equipment));
    }
}
