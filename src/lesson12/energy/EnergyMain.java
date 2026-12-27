package lesson12.energy;

import utils.diagram.ClassDiagramGenerator;

public class EnergyMain {

    public void start() {
        System.out.println(" - - -EnergyMain- - - ");

        PowerBank xiaomi33 = new PowerBank();
        xiaomi33.input("type c");
        xiaomi33.batteryStatus();


        MagneticPowerBank lenovoMagSafe = new MagneticPowerBank();
        lenovoMagSafe.input("");

        HybridBattery hb = new HybridBattery();
        hb.recycle();


        MobileDevice smartphone = new MobileDevice();
        smartphone.recycle();

        classDiagram();
    }

    private void classDiagram() {
        ClassDiagramGenerator.Options options = new ClassDiagramGenerator.Options()
                .includeGettersSetters(true)
                .includeFields(true)
                .includeParameters(true)
                .includeToString(false)
                .showLegend(true)
                .includeConstructors(false)
                .title("Lesson 10 - Interfaces & Abstract Classes");

        ClassDiagramGenerator.generateForClasses(options,
                Item.class,
                Device.class,
                MobileDevice.class,
                Recycleable.class,
                HybridBattery.class,
                PowerBank.class,
                MagneticPowerBank.class,
                Chargeable.class,
                WirelessChargeable.class

        );
    }

}
