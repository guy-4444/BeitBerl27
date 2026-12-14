package lesson10;

import utils.MermaidClassDiagramGenerator;

public class Lesson10Main {

    public void start() {
        System.out.println(" - - -Lesson10Main- - - ");
//        mermaid();


        Object[] items = {
                new Laptop(),
                new Hammer(),
                new Smartphone(),
                new Drill(),
                new Computer(),
                new Sander(),
                new Laptop(),
                new Drill(),
                new Hammer(),
                new Smartphone(),
                new Computer(),
                new Laptop(),
                new Sander(),
                new Smartphone(),
                new Hammer(),
                new Drill(),
                new Sander(),
                new Computer(),
                new Smartphone(),
                new Laptop()
        };

        for (Object item : items) {
            if (item instanceof Chargeable) {
                ((Chargeable) item).charge();
            }
        }

    }

    private void mermaid() {
        MermaidClassDiagramGenerator.Options options = new MermaidClassDiagramGenerator.Options()
                .includeGettersSetters(true)
                .includeFields(true)
                .includeParameters(true)
                .includeToString(false)
                .showLegend(true)
                .includeConstructors(false);

        String mermaid = MermaidClassDiagramGenerator.generateForClasses(options,
                Computer.class,
                Device.class,
                Drill.class,
                ElectricTool.class,
                Hammer.class,
                Laptop.class,
                Sander.class,
                Smartphone.class,
                Tool.class,
                Aiable.class,
                Mobile.class,
                Chargeable.class
        );
        System.out.println(mermaid);
    }

}
