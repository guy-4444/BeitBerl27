package lesson11;

import lesson10.*;
import utils.MermaidClassDiagramGenerator;
import utils.diagram.ClassDiagramGenerator;

public class Lesson11Main {

    public void start() {
        System.out.println(" - - -Lesson11Main- - - ");

        Smartwatch smartwatch = new Smartwatch("Avi");
        smartwatch.on();

        Smartwatch smartwatch2 = new Smartwatch("Tom");
        smartwatch2.on();

        Smartring smartring = new Smartring("Avi");
        smartring.on();
    }
}
