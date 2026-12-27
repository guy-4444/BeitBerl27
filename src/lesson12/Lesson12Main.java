package lesson12;

import lesson12.energy.EnergyMain;
import utils.diagram.ClassDiagramGenerator;

public class Lesson12Main {

    public void start() {
        System.out.println(" - - -Lesson12Main- - - ");

        new EnergyMain().start();
        //classDiagram();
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
                PowerBank.class,
                WirelessChargeable.class,
               Laptop.class,
               Computer.class,
               Smartphone.class,
               Device.class,
               ElectricTool.class,
               ManualTool.class,
                MobileTool.class,
                IUnMountedBattery.class,
               Tool.class,
                Chargeable.class
        );
    }

}
