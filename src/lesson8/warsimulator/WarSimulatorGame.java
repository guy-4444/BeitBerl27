package lesson8.warsimulator;

import utils.MermaidClassDiagramGenerator;

public class WarSimulatorGame {

    public void start() {
         createMermaid();

        Unit[] units = generateUnits();

        for (Unit unit : units) {
            System.out.printf("%s%n", unit);
        }

        units[2].addToDeck();
        units[6].addToDeck();
        System.out.println("\nUnits in deck:");
        for (Unit unit : units) {
            if (unit.isInDeck()) {
                unit.taunt();
                //System.out.println();
            }
        }



    }

    private void createMermaid() {
        MermaidClassDiagramGenerator.Options options = new MermaidClassDiagramGenerator.Options()
                .includeGettersSetters(false)
                .includeFields(true)
                .includeParameters(true)
                .includeToString(false)
                .showLegend(true)
                .includeConstructors(false);

        String mermaid = MermaidClassDiagramGenerator.generateForClasses(options,
                Unit.class,
                Infantry.class,
                Animal.class,
                Armor.class,
                Naval.class,
                Aircraft.class
        );
        System.out.println(mermaid);
    }

    private Unit[] generateUnits() {
        Unit[] units = new Unit[] {
                // Infantry
                new Infantry("Rifleman", 50, 15, 10)
                        .addEquipment("Rifle")
                        .addEquipment("Helmet"),

                new Infantry("Special Forces", 70, 25, 15)
                        .addEquipment("Assault Rifle")
                        .addEquipment("Body Armor")
                        .addEquipment("Night Vision"),

                // Armor
                new Armor("Merkava IV", 250, 80, 100, 64),
                new Armor("M1 Abrams", 230, 85, 90, 67),

                // Aircraft
                new Aircraft("F-16", 120, 90, 30),
                new Aircraft("F-35", 150, 110, 45),

                // Naval
                new Naval("Destroyer", 400, 120, 100),
                new Naval("Submarine", 300, 150, 80),

                // Animal
                new Animal("K9 Max", 45, 25, 8)
                        .addEquipment("Laser Pointer")
                        .addEquipment("Camera"),
                new Animal("War Horse", 100, 15, 10),
        };
        return units;
    }
}
/*
Aircraft
Animal
Armor
Infantry
Naval
Unit
 */