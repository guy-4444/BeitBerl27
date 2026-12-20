package utils.diagram;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import utils.diagram.LayeredLayout.Arrow;
import utils.diagram.LayeredLayout.EdgeSpec;
import utils.diagram.LayeredLayout.NodeSpec;
import utils.diagram.LayeredLayout.Point;
import utils.diagram.LayeredLayout.Rect;
import utils.diagram.LayeredLayout.Result;
import utils.diagram.LayeredLayout.RoutedEdge;
import utils.diagram.UmlModel.Kind;
import utils.diagram.UmlModel.Member;
import utils.diagram.UmlModel.Origin;
import utils.diagram.UmlModel.Relation;
import utils.diagram.UmlModel.UmlClass;

/**
 * Draws the model as an SVG picture: measures the boxes, runs {@link LayeredLayout} and draws everything.
 *
 * <p>Colours follow the board: interfaces are blue with a dashed border, abstract classes have a red stripe,
 * a method that comes from an interface is blue and a method that comes from an abstract class is red.
 */
final class SvgRenderer {

    /** A monospace font, so the width of a text is simply (number of characters) x (character width). */
    private static final String FONT = "ui-monospace, 'SF Mono', Menlo, Consolas, 'DejaVu Sans Mono', 'Liberation Mono', monospace";
    private static final double CHAR_WIDTH = 0.62;   // of the font size, a little more than real fonts need

    private static final double TITLE_SIZE = 18, NAME_SIZE = 14, STEREO_SIZE = 11, MEMBER_SIZE = 12.5, TAG_SIZE = 11;
    private static final double LEGEND_SIZE = 12;
    private static final double MARGIN = 32, PAD_X = 12, LINE_H = 18, COMPARTMENT_PAD = 7, MIN_BOX_WIDTH = 120;
    private static final double RADIUS = 6, TAG_GAP = 7, STRIPE = 5;

    private static final String INK = "#1f2937", BLUE = "#2563eb", BLUE_DARK = "#1e40af", RED = "#dc2626";
    private static final String MUTED = "#6b7280", LINE_LIGHT = "#d1d5db", BLUE_LIGHT = "#bfdbfe";

    private record Box(UmlClass type, double w, double h, double fieldsH) {}

    private SvgRenderer() {}

    static String render(UmlModel model, ClassDiagramGenerator.Options options) {
        // 1. measure the boxes (all headers get the same height, so the rows look tidy)
        boolean anyStereotype = false, anyStripe = false;
        for (UmlClass t : model.types) {
            anyStereotype |= t.stereotype() != null;
            anyStripe |= t.kind == Kind.ABSTRACT_CLASS;
        }
        double headerH = (anyStripe ? STRIPE : 0) + (anyStereotype ? 48 : 34);

        List<Box> boxes = new ArrayList<>();
        Map<UmlClass, Integer> index = new HashMap<>();
        List<NodeSpec> nodes = new ArrayList<>();
        for (UmlClass t : model.types) {
            Box b = measure(t, headerH);
            index.put(t, boxes.size());
            boxes.add(b);
            nodes.add(new NodeSpec(b.w(), b.h(), t.kind == Kind.INTERFACE || t.kind == Kind.ANNOTATION));
        }
        List<EdgeSpec> edges = new ArrayList<>();
        for (Relation r : model.relations) {
            edges.add(new EdgeSpec(index.get(r.child()), index.get(r.parent()), r.realization()));
        }

        // 2. layout
        String title = options.getTitle();
        double top = MARGIN + (title != null ? 40 : 0);
        Result layout = LayeredLayout.layout(nodes, edges, 0, top);

        // 3. page size
        double contentW = layout.width();
        if (title != null) {
            contentW = Math.max(contentW, textWidth(title, TITLE_SIZE));
        }
        double legendW = 0;
        if (options.isShowLegend()) {
            legendW = legendWidth();
            contentW = Math.max(contentW, legendW);
        }
        double legendY = top + layout.height() + (layout.nodes().isEmpty() ? 0 : 40);
        double bottom = options.isShowLegend() ? legendY + legendHeight() : top + layout.height();
        double width = Math.ceil(contentW + 2 * MARGIN);
        double height = Math.ceil(bottom + MARGIN);
        double dx = MARGIN + (contentW - layout.width()) / 2;

        // 4. draw
        StringBuilder s = new StringBuilder();
        s.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        s.append("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"").append(n(width)).append("\" height=\"").append(n(height))
                .append("\" viewBox=\"0 0 ").append(n(width)).append(' ').append(n(height))
                .append("\" font-family=\"").append(FONT).append("\">\n");
        s.append("<title>").append(esc(title != null ? title : "Class diagram")).append("</title>\n");
        s.append(STYLE);
        s.append("<rect width=\"100%\" height=\"100%\" fill=\"#ffffff\"/>\n");
        if (title != null) {
            s.append(text(MARGIN, MARGIN + TITLE_SIZE, "title", INK, null, title));
        }

        s.append("<g transform=\"translate(").append(n(dx)).append(" 0)\">\n");
        drawEdges(s, layout);
        for (int i = 0; i < boxes.size(); i++) {
            drawBox(s, boxes.get(i), layout.nodes().get(i), i, headerH);
        }
        for (Arrow a : layout.arrows()) {
            drawArrow(s, a);
        }
        s.append("</g>\n");

        if (options.isShowLegend()) {
            drawLegend(s, MARGIN + (contentW - legendW) / 2, legendY);
        }
        s.append("</svg>\n");
        return s.toString();
    }

    private static final String STYLE = """
            <defs>
              <filter id="shadow" x="-10%" y="-10%" width="120%" height="140%">
                <feDropShadow dx="0" dy="1.5" stdDeviation="1.5" flood-color="#0f172a" flood-opacity="0.15"/>
              </filter>
            </defs>
            <style>
              .title { font-size: 18px; font-weight: 700; }
              .stereo { font-size: 11px; }
              .name { font-size: 14px; font-weight: 700; }
              .member { font-size: 12.5px; }
              .tag { font-size: 11px; fill: #6b7280; font-style: normal; }
              .legend { font-size: 12px; }
              .legend-title { font-size: 12.5px; font-weight: 700; }
              .casing { fill: none; stroke: #ffffff; stroke-width: 7; }
              .extends { fill: none; stroke: #1f2937; stroke-width: 1.6; }
              .implements { fill: none; stroke: #2563eb; stroke-width: 1.6; stroke-dasharray: 7 5; }
            </style>
            """;

    // ------------------------------------------------------------------ boxes

    private static Box measure(UmlClass t, double headerH) {
        double w = textWidth(t.name, NAME_SIZE);
        if (t.stereotype() != null) {
            w = Math.max(w, textWidth(t.stereotype(), STEREO_SIZE));
        }
        for (Member m : t.fields) {
            w = Math.max(w, memberWidth(m));
        }
        for (Member m : t.methods) {
            w = Math.max(w, memberWidth(m));
        }
        w = Math.max(MIN_BOX_WIDTH, Math.ceil(w + 2 * PAD_X));
        double fieldsH = compartmentHeight(t.fields);
        return new Box(t, w, headerH + fieldsH + compartmentHeight(t.methods), fieldsH);
    }

    private static double compartmentHeight(List<Member> members) {
        return members.isEmpty() ? 0 : 2 * COMPARTMENT_PAD + members.size() * LINE_H;
    }

    private static double memberWidth(Member m) {
        double w = textWidth(m.text(), MEMBER_SIZE);
        return m.tags().isEmpty() ? w : w + TAG_GAP + textWidth(m.tags(), TAG_SIZE);
    }

    private static double textWidth(String text, double size) {
        return text.codePointCount(0, text.length()) * size * CHAR_WIDTH;
    }

    private static void drawBox(StringBuilder s, Box b, Rect r, int id, double headerH) {
        UmlClass t = b.type();
        boolean iface = t.kind == Kind.INTERFACE || t.kind == Kind.ANNOTATION;
        String border = iface ? BLUE : INK;
        String divider = iface ? BLUE_LIGHT : LINE_LIGHT;
        double x = r.x(), y = r.y(), w = r.w(), h = r.h();

        s.append("<g>\n");
        s.append("<clipPath id=\"box").append(id).append("\">").append(rect(x, y, w, h, RADIUS, "")).append("</clipPath>\n");
        s.append(rect(x, y, w, h, RADIUS, "fill=\"#ffffff\" filter=\"url(#shadow)\"")).append('\n');
        s.append("<g clip-path=\"url(#box").append(id).append(")\">");
        s.append(rect(x, y, w, headerH, 0, "fill=\"" + headerFill(t.kind) + "\""));
        if (t.kind == Kind.ABSTRACT_CLASS) {
            s.append(rect(x, y, w, STRIPE, 0, "fill=\"" + RED + "\""));
        }
        s.append("</g>\n");
        if (h > headerH + 0.5) {
            s.append(line(x, y + headerH, x + w, y + headerH, divider));
        }
        if (!t.fields.isEmpty() && !t.methods.isEmpty()) {
            double yy = y + headerH + b.fieldsH();
            s.append(line(x, yy, x + w, yy, divider));
        }
        s.append(rect(x, y, w, h, RADIUS, "fill=\"none\" stroke=\"" + border + "\" stroke-width=\"1.5\""
                + (iface ? " stroke-dasharray=\"6 4\"" : ""))).append('\n');

        // header
        double cx = x + w / 2;
        String nameColor = iface ? BLUE_DARK : INK;
        String nameStyle = t.kind == Kind.ABSTRACT_CLASS ? "font-style=\"italic\"" : null;
        String stereotype = t.stereotype();
        if (stereotype != null) {
            String color = iface ? BLUE : (t.kind == Kind.ABSTRACT_CLASS ? RED : MUTED);
            s.append(centered(cx, y + headerH - 28, "stereo", color, null, stereotype));
            s.append(centered(cx, y + headerH - 10, "name", nameColor, nameStyle, t.name));
        } else {
            s.append(centered(cx, y + headerH / 2 + 5, "name", nameColor, nameStyle, t.name));
        }

        // fields, then methods
        double compartmentTop = drawMembers(s, t.fields, x, y + headerH, iface);
        drawMembers(s, t.methods, x, compartmentTop, iface);
        s.append("</g>\n");
    }

    private static String headerFill(Kind kind) {
        return switch (kind) {
            case INTERFACE, ANNOTATION -> "#eff6ff";
            case ABSTRACT_CLASS -> "#fef2f2";
            case ENUM -> "#ecfdf5";
            case RECORD -> "#fefce8";
            default -> "#f3f4f6";
        };
    }

    private static double drawMembers(StringBuilder s, List<Member> members, double x, double top, boolean ownerIsInterface) {
        if (members.isEmpty()) {
            return top;
        }
        for (int i = 0; i < members.size(); i++) {
            drawMember(s, members.get(i), x + PAD_X, top + COMPARTMENT_PAD + i * LINE_H + 13, ownerIsInterface);
        }
        return top + compartmentHeight(members);
    }

    private static void drawMember(StringBuilder s, Member m, double x, double baseline, boolean ownerIsInterface) {
        String color = INK;
        if (m.isAbstract()) {
            color = ownerIsInterface ? BLUE : RED;
        } else if (m.origin() == Origin.INTERFACE) {
            color = BLUE;
        } else if (m.origin() == Origin.ABSTRACT_CLASS) {
            color = RED;
        }
        s.append("<text x=\"").append(n(x)).append("\" y=\"").append(n(baseline)).append("\" class=\"member\" fill=\"")
                .append(color).append('"');
        if (m.isAbstract()) {
            s.append(" font-style=\"italic\"");
        }
        s.append("><tspan");
        if (m.isStatic()) {
            s.append(" text-decoration=\"underline\"");
        }
        s.append('>').append(esc(m.text())).append("</tspan>");
        if (!m.tags().isEmpty()) {
            s.append("<tspan dx=\"").append(n(TAG_GAP)).append("\" class=\"tag\">").append(esc(m.tags())).append("</tspan>");
        }
        s.append("</text>\n");
    }

    // ------------------------------------------------------------------ lines

    private static void drawEdges(StringBuilder s, Result layout) {
        Map<Integer, List<RoutedEdge>> groups = new LinkedHashMap<>();
        for (RoutedEdge e : layout.edges()) {
            groups.computeIfAbsent(e.group(), k -> new ArrayList<>()).add(e);
        }
        // a white "casing" under every group makes the lines it crosses look interrupted (like a bridge)
        for (List<RoutedEdge> group : groups.values()) {
            boolean shared = group.size() > 1;   // several children under one triangle: keep the fork a sharp T
            for (RoutedEdge e : group) {
                s.append("<path class=\"casing\" d=\"").append(path(e.points(), shared)).append("\"/>\n");
            }
            for (RoutedEdge e : group) {
                s.append("<path class=\"").append(e.spec().dashed() ? "implements" : "extends")
                        .append("\" d=\"").append(path(e.points(), shared)).append("\"/>\n");
            }
        }
    }

    /** An orthogonal line with slightly rounded corners. */
    private static String path(List<Point> pts, boolean sharpFirstCorner) {
        StringBuilder d = new StringBuilder();
        d.append('M').append(n(pts.get(0).x())).append(' ').append(n(pts.get(0).y()));
        for (int i = 1; i < pts.size() - 1; i++) {
            Point a = pts.get(i - 1), b = pts.get(i), c = pts.get(i + 1);
            double in = Math.hypot(b.x() - a.x(), b.y() - a.y());
            double out = Math.hypot(c.x() - b.x(), c.y() - b.y());
            double radius = i == 1 && sharpFirstCorner ? 0 : Math.min(6, Math.min(in, out) / 2);
            double x1 = b.x() - (b.x() - a.x()) / in * radius, y1 = b.y() - (b.y() - a.y()) / in * radius;
            double x2 = b.x() + (c.x() - b.x()) / out * radius, y2 = b.y() + (c.y() - b.y()) / out * radius;
            d.append(" L").append(n(x1)).append(' ').append(n(y1))
                    .append(" Q").append(n(b.x())).append(' ').append(n(b.y())).append(' ').append(n(x2)).append(' ').append(n(y2));
        }
        Point last = pts.get(pts.size() - 1);
        d.append(" L").append(n(last.x())).append(' ').append(n(last.y()));
        return d.toString();
    }

    private static void drawArrow(StringBuilder s, Arrow a) {
        double x = a.x(), y = a.y(), half = 7, h = LayeredLayout.ARROW_H;
        s.append("<path d=\"M").append(n(x)).append(' ').append(n(y))
                .append(" L").append(n(x - half)).append(' ').append(n(y + h))
                .append(" L").append(n(x + half)).append(' ').append(n(y + h))
                .append(" Z\" fill=\"#ffffff\" stroke=\"").append(a.dashed() ? BLUE : INK)
                .append("\" stroke-width=\"1.5\" stroke-linejoin=\"round\"/>\n");
    }

    // ------------------------------------------------------------------ legend

    private static final String[] LEGEND_LEFT = {"extends", "implements", "interface", "abstract class", "class"};
    private static final String[][] LEGEND_RIGHT = {
            {"+ - # ~", "public, private, protected, package"},
            {"m()", "abstract method (italic)"},
            {"m()", "comes from an interface"},
            {"m()", "comes from an abstract class"},
            {"m()", "static (underlined)"},
            {"«override»", "overrides an inherited method"},
    };
    private static final double LEGEND_PAD = 14, LEGEND_ROW = 22, LEGEND_TITLE = 22, SAMPLE_W = 48, SAMPLE_GAP = 10;
    private static final double COLUMN_GAP = 32;

    private static double legendLeftLabels() {
        double w = 0;
        for (String label : LEGEND_LEFT) {
            w = Math.max(w, textWidth(label, LEGEND_SIZE));
        }
        return w;
    }

    private static double legendRightSample() {
        return Math.max(textWidth("+ - # ~", MEMBER_SIZE), textWidth("«override»", TAG_SIZE));
    }

    private static double legendWidth() {
        double right = 0;
        for (String[] row : LEGEND_RIGHT) {
            right = Math.max(right, textWidth(row[1], LEGEND_SIZE));
        }
        return 2 * LEGEND_PAD + SAMPLE_W + SAMPLE_GAP + legendLeftLabels() + COLUMN_GAP
                + legendRightSample() + SAMPLE_GAP + right;
    }

    private static double legendHeight() {
        return 2 * LEGEND_PAD + LEGEND_TITLE + Math.max(LEGEND_LEFT.length, LEGEND_RIGHT.length) * LEGEND_ROW;
    }

    private static void drawLegend(StringBuilder s, double x, double y) {
        s.append("<g>\n");
        s.append(rect(x, y, legendWidth(), legendHeight(), RADIUS, "fill=\"#ffffff\" stroke=\"" + LINE_LIGHT + "\"")).append('\n');
        s.append(text(x + LEGEND_PAD, y + LEGEND_PAD + 11, "legend-title", INK, null, "Legend"));
        double rowsTop = y + LEGEND_PAD + LEGEND_TITLE;

        double sx = x + LEGEND_PAD;
        double labelX = sx + SAMPLE_W + SAMPLE_GAP;
        for (int i = 0; i < LEGEND_LEFT.length; i++) {
            double cy = rowsTop + i * LEGEND_ROW + LEGEND_ROW / 2;
            switch (i) {
                case 0 -> legendLine(s, sx, cy, false);
                case 1 -> legendLine(s, sx, cy, true);
                case 2 -> legendBox(s, sx, cy, Kind.INTERFACE);
                case 3 -> legendBox(s, sx, cy, Kind.ABSTRACT_CLASS);
                default -> legendBox(s, sx, cy, Kind.CLASS);
            }
            s.append(text(labelX, cy + 4, "legend", INK, null, LEGEND_LEFT[i]));
        }

        double sx2 = labelX + legendLeftLabels() + COLUMN_GAP;
        double labelX2 = sx2 + legendRightSample() + SAMPLE_GAP;
        for (int i = 0; i < LEGEND_RIGHT.length; i++) {
            double cy = rowsTop + i * LEGEND_ROW + LEGEND_ROW / 2;
            String sample = LEGEND_RIGHT[i][0];
            switch (i) {
                case 1 -> s.append(text(sx2, cy + 4, "member", RED, "font-style=\"italic\"", sample));
                case 2 -> s.append(text(sx2, cy + 4, "member", BLUE, null, sample));
                case 3 -> s.append(text(sx2, cy + 4, "member", RED, null, sample));
                case 4 -> s.append(text(sx2, cy + 4, "member", INK, "text-decoration=\"underline\"", sample));
                case 5 -> s.append(text(sx2, cy + 4, "tag", MUTED, null, sample));
                default -> s.append(text(sx2, cy + 4, "member", INK, null, sample));
            }
            s.append(text(labelX2, cy + 4, "legend", INK, null, LEGEND_RIGHT[i][1]));
        }
        s.append("</g>\n");
    }

    private static void legendLine(StringBuilder s, double x, double cy, boolean dashed) {
        s.append("<path class=\"").append(dashed ? "implements" : "extends").append("\" d=\"M").append(n(x)).append(' ')
                .append(n(cy)).append(" H").append(n(x + 36)).append("\"/>");
        s.append("<path d=\"M").append(n(x + 48)).append(' ').append(n(cy))
                .append(" L").append(n(x + 36)).append(' ').append(n(cy - 6))
                .append(" L").append(n(x + 36)).append(' ').append(n(cy + 6))
                .append(" Z\" fill=\"#ffffff\" stroke=\"").append(dashed ? BLUE : INK).append("\" stroke-width=\"1.5\"/>\n");
    }

    private static void legendBox(StringBuilder s, double x, double cy, Kind kind) {
        double bx = x + 6, by = cy - 8, bw = 36, bh = 16;
        boolean iface = kind == Kind.INTERFACE;
        s.append(rect(bx, by, bw, bh, 3, "fill=\"" + headerFill(kind) + "\""));
        if (kind == Kind.ABSTRACT_CLASS) {
            s.append(rect(bx, by, bw, 4, 0, "fill=\"" + RED + "\""));
        }
        s.append(rect(bx, by, bw, bh, 3, "fill=\"none\" stroke=\"" + (iface ? BLUE : INK) + "\" stroke-width=\"1.3\""
                + (iface ? " stroke-dasharray=\"4 3\"" : ""))).append('\n');
    }

    // ------------------------------------------------------------------ small helpers

    private static String text(double x, double y, String cssClass, String fill, String extra, String content) {
        return "<text x=\"" + n(x) + "\" y=\"" + n(y) + "\" class=\"" + cssClass + "\" fill=\"" + fill + "\""
                + (extra != null ? " " + extra : "") + ">" + esc(content) + "</text>\n";
    }

    private static String centered(double x, double y, String cssClass, String fill, String extra, String content) {
        return text(x, y, cssClass, fill, "text-anchor=\"middle\"" + (extra != null ? " " + extra : ""), content);
    }

    private static String rect(double x, double y, double w, double h, double rx, String attributes) {
        return "<rect x=\"" + n(x) + "\" y=\"" + n(y) + "\" width=\"" + n(w) + "\" height=\"" + n(h) + "\""
                + (rx > 0 ? " rx=\"" + n(rx) + "\"" : "") + (attributes.isEmpty() ? "" : " " + attributes) + "/>";
    }

    private static String line(double x1, double y1, double x2, double y2, String color) {
        return "<line x1=\"" + n(x1) + "\" y1=\"" + n(y1) + "\" x2=\"" + n(x2) + "\" y2=\"" + n(y2)
                + "\" stroke=\"" + color + "\" stroke-width=\"1\"/>\n";
    }

    private static String n(double v) {
        double r = Math.round(v * 10) / 10.0;
        return r == Math.rint(r) ? Long.toString((long) r) : Double.toString(r);
    }

    private static String esc(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
