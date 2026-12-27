package lesson11;

import lesson10.*;
import lesson10.Smartphone;
import lesson11.smarthouse.SmartHouse;
import utils.MermaidClassDiagramGenerator;
import utils.diagram.ClassDiagramGenerator;

public class Lesson11Main {

    public void start() {
        System.out.println(" - - -Lesson11Main- - - ");

//        new SmartHouse().start();

//        Smartwatch smartwatch = new Smartwatch("Avi");
//        smartwatch.on();
//
//        Smartwatch smartwatch2 = new Smartwatch("Tom");
//        smartwatch2.on();
//
//        Smartring smartring = new Smartring("Avi");
//        smartring.on();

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
                Smartphone.class,
                Smartring.class,
                Smartwatch.class,
                Stepable.class,
                StepDetector.class
        );
    }

}
