package utils.diagram;

import java.awt.Desktop;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Draws a UML class diagram of the given classes - locally, without Mermaid or any other library.
 *
 * <p>The picture follows the way we draw on the board:
 * <ul>
 *   <li>Interfaces are in the top row(s), above all the classes. Below them the classes form a tree:
 *       root classes share the first class row, their children the next row, and so on.</li>
 *   <li>{@code extends} = solid line, {@code implements} = blue dashed line, both ending in a hollow triangle.
 *       The solid lines of a parent share one line and one triangle (a tree); every dashed line has its own
 *       triangle and runs parallel to the others, never on top of them.</li>
 *   <li>Interfaces have a dashed blue border, abstract classes have a red stripe.</li>
 *   <li>A method that comes from an interface is blue, one that comes from an abstract class is red.
 *       Abstract methods are italic, static members are underlined.</li>
 * </ul>
 *
 * <p>The result is an SVG file: it opens in any browser, in IntelliJ, and can be shown in README.md with
 * {@code ![diagram](diagrams/lesson10.svg)}.
 *
 * <pre>{@code
 * ClassDiagramGenerator.Options options = new ClassDiagramGenerator.Options()
 *         .includeConstructors(false)
 *         .showLegend(true)
 *         .title("Lesson 10");
 * ClassDiagramGenerator.generateForClasses(options, Device.class, Computer.class, Laptop.class, Chargeable.class);
 * }</pre>
 *
 * Note: to see real parameter names (and not arg0, arg1...) compile with {@code javac -parameters}.
 */
public final class ClassDiagramGenerator {

    private ClassDiagramGenerator() {}

    /** Configuration options for diagram generation. */
    public static class Options {
        private boolean showLegend = false;
        private boolean includeConstructors = true;
        private boolean includeParameters = true;
        private boolean includeGettersSetters = true;
        private boolean includeFields = true;
        private boolean includeToString = true;
        private String title = null;
        private Path outputFile = null;
        private boolean openWhenDone = true;

        public Options() {}

        public Options showLegend(boolean value) {
            this.showLegend = value;
            return this;
        }

        public Options includeConstructors(boolean value) {
            this.includeConstructors = value;
            return this;
        }

        public Options includeParameters(boolean value) {
            this.includeParameters = value;
            return this;
        }

        public Options includeGettersSetters(boolean value) {
            this.includeGettersSetters = value;
            return this;
        }

        public Options includeFields(boolean value) {
            this.includeFields = value;
            return this;
        }

        /** Controls whether the no-argument {@code toString()} method is shown. */
        public Options includeToString(boolean value) {
            this.includeToString = value;
            return this;
        }

        /** A title written above the diagram. */
        public Options title(String value) {
            this.title = value;
            return this;
        }

        /** Where to save the SVG. Default: {@code diagrams/<package>.svg} in the project folder. */
        public Options outputFile(String path) {
            this.outputFile = path == null ? null : Path.of(path);
            return this;
        }

        /** Open the diagram in the browser after saving it. Default: true. */
        public Options openWhenDone(boolean value) {
            this.openWhenDone = value;
            return this;
        }

        public boolean isShowLegend() { return showLegend; }
        public boolean isIncludeConstructors() { return includeConstructors; }
        public boolean isIncludeParameters() { return includeParameters; }
        public boolean isIncludeGettersSetters() { return includeGettersSetters; }
        public boolean isIncludeFields() { return includeFields; }
        public boolean isIncludeToString() { return includeToString; }
        public String getTitle() { return title; }
        public Path getOutputFile() { return outputFile; }
        public boolean isOpenWhenDone() { return openWhenDone; }
    }

    /** Draws the classes, saves the SVG file and opens it. Returns the saved file. */
    public static Path generateForClasses(Class<?>... classes) {
        return generateForClasses(new Options(), classes);
    }

    public static Path generateForClasses(boolean showLegend, Class<?>... classes) {
        return generateForClasses(new Options().showLegend(showLegend), classes);
    }

    public static Path generateForClasses(Options options, Class<?>... classes) {
        String svg = toSvg(options, classes);
        Path file = (options.getOutputFile() != null ? options.getOutputFile() : defaultFile(classes))
                .toAbsolutePath().normalize();
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, svg, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save the diagram to " + file, e);
        }
        System.out.println("✓ Class diagram saved: " + file.toUri());
        if (options.isOpenWhenDone()) {
            open(file);
        }
        return file;
    }

    /** A simpler diagram: no constructors and no parameter lists. */
    public static Path generateSimplified(Class<?>... classes) {
        return generateSimplified(false, classes);
    }

    public static Path generateSimplified(boolean showLegend, Class<?>... classes) {
        return generateForClasses(new Options()
                .showLegend(showLegend)
                .includeConstructors(false)
                .includeParameters(false), classes);
    }

    /** Only builds the SVG text (nothing is saved or opened). */
    public static String toSvg(Options options, Class<?>... classes) {
        return SvgRenderer.render(new UmlModel(options, classes), options);
    }

    private static Path defaultFile(Class<?>[] classes) {
        String name = "class-diagram";
        for (Class<?> c : classes) {
            if (c != null) {
                if (!c.getPackageName().isEmpty()) {
                    name = c.getPackageName().replace('.', '-');
                }
                break;
            }
        }
        return Path.of("diagrams", name + ".svg");
    }

    private static void open(Path file) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop desktop = Desktop.getDesktop();
                if (desktop.isSupported(Desktop.Action.BROWSE)) {
                    desktop.browse(file.toUri());
                    return;
                }
                if (desktop.isSupported(Desktop.Action.OPEN)) {
                    desktop.open(file.toFile());
                    return;
                }
            }
            System.out.println("⚠ Open the file above in a browser to see the diagram.");
        } catch (Exception e) {
            System.out.println("⚠ Could not open the diagram automatically: " + e.getMessage());
        }
    }
}
