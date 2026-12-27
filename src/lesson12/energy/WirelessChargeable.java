package lesson12.energy;

public interface WirelessChargeable extends Chargeable {

    void wirelessType(String type);

    @Override
    default void input(String type) {
        //
    }

    @Override
    default void recycle() {
        Chargeable.super.recycle();
    }
}
