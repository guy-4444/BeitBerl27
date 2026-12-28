package lesson12.energy;

public class HybridBattery implements WirelessChargeable, Recycleable {

    @Override
    public void wirelessType(String type) {

    }

    @Override
    public void charge() throws RuntimeException {
        throw new RuntimeException();
    }


    @Override
    public void recycle() {
        WirelessChargeable.super.recycle();
        Recycleable.super.recycle();
    }

}
