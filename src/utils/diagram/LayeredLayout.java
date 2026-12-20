package utils.diagram;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Layered layout (the classic "Sugiyama" method) for inheritance diagrams.
 *
 * <ol>
 *   <li><b>Rows</b> - every box gets a row. A parent is always on a higher row than its children,
 *       and every box of a row has the same top, so rows are perfectly aligned.</li>
 *   <li><b>Order</b> - the order of the boxes inside each row is chosen to minimise line crossings.</li>
 *   <li><b>X</b> - boxes are moved sideways so that parents sit centred above their children
 *       (a small least-squares problem, solved row by row).</li>
 *   <li><b>Lines</b> - only vertical and horizontal segments. The solid ("extends") lines of a parent share
 *       one horizontal line and one triangle, like a family tree. Every dashed ("implements") line has its
 *       own triangle and its own height, so two dashed lines never overlap. A line that skips rows passes
 *       through invisible "dummy" boxes, so it never cuts through a real box.</li>
 * </ol>
 *
 * The class knows nothing about Java or UML: it gets rectangles and parent/child pairs.
 */
final class LayeredLayout {

    /** {@code onTop}: the box belongs to the top rows (interfaces), above all the other boxes. */
    record NodeSpec(double width, double height, boolean onTop) {}

    /** Solid lines of one parent share one line like a family tree; every dashed line is drawn on its own. */
    record EdgeSpec(int child, int parent, boolean dashed) {}

    record Point(double x, double y) {}

    record Rect(double x, double y, double w, double h) {}

    /** A line from the parent's triangle down to the child. Lines with the same group share a triangle. */
    record RoutedEdge(EdgeSpec spec, int group, List<Point> points) {}

    /** A hollow triangle whose tip touches the parent box at (x, y). */
    record Arrow(double x, double y, boolean dashed) {}

    record Result(List<Rect> nodes, List<RoutedEdge> edges, List<Arrow> arrows, double width, double height) {}

    static final double ARROW_H = 12;

    private static final double GAP_BOXES = 48;       // horizontal space between two boxes
    private static final double GAP_BOX_LINE = 24;    // between a box and a line that passes by
    private static final double GAP_LINES = 18;       // between two lines that pass by
    private static final double MIN_ROW_GAP = 80;     // vertical space between two rows
    private static final double TRACK_SPACING = 11;   // between two parallel horizontal lines in the same row gap
    private static final double PORT_SPACING = 18;    // between two lines that touch the same box side
    private static final double PORT_MARGIN = 10;     // keep lines away from box corners
    private static final double MIN_LINE_DISTANCE = 14; // between vertical lines of different parents
    private static final double EPS = 0.01;
    private static final double CHAIN_HOLD = 1000;    // how strongly a long line is kept straight

    // ------------------------------------------------------------------ internal graph

    private static final class Node {
        final int index;                 // index of the box, or -1 for a dummy
        final double w, h;
        boolean onTop;
        int layer, pos;
        double x, y, key, bary;
        Chain chain;                     // for a dummy of a long line, once lines are being straightened
        final List<Seg> ups = new ArrayList<>();     // segments going up (this node is the lower end)
        final List<Seg> downs = new ArrayList<>();   // segments going down (this node is the upper end)
        final List<Edge> upEdges = new ArrayList<>();
        final List<Edge> downEdges = new ArrayList<>();
        final List<Bus> buses = new ArrayList<>();

        Node(int index, double w, double h) {
            this.index = index;
            this.w = w;
            this.h = h;
        }

        boolean dummy() {
            return index < 0;
        }
    }

    private static final class Edge {
        final EdgeSpec spec;
        final Node child, parent;
        final List<Seg> segs = new ArrayList<>();    // from the child upwards

        Edge(EdgeSpec spec, Node child, Node parent) {
            this.spec = spec;
            this.child = child;
            this.parent = parent;
        }
    }

    /** The part of an edge between two neighbouring rows. */
    private static final class Seg {
        final Node lower, upper;
        final Edge edge;
        double lowerOff, upperOff;   // where the line touches the boxes (relative to their centre), used for placing
        double lowerX;               // final x where the line touches the lower box
        Bus bus;                     // set when the upper end is a real box
        int track = -1;              // set when the upper end is a dummy and the line needs a sideways step

        Seg(Node lower, Node upper, Edge edge) {
            this.lower = lower;
            this.upper = upper;
            this.edge = edge;
        }
    }

    /** All the lines of one kind that arrive at the bottom of one parent: one triangle, one shared line. */
    private static final class Bus {
        final int id;
        final Node parent;
        final boolean dashed;
        final List<Seg> segs = new ArrayList<>();
        double portX;
        int track = -1;

        Bus(int id, Node parent, boolean dashed) {
            this.id = id;
            this.parent = parent;
            this.dashed = dashed;
        }
    }

    /** A horizontal line inside a gap between two rows. */
    private static final class Item {
        final double lo, hi;
        final double[] ups, downs;   // x of the vertical lines leaving this horizontal line upwards / downwards
        final Bus bus;
        final Seg seg;
        int track;

        Item(double up, double[] downs, Bus bus, Seg seg) {
            double lo = up, hi = up;
            for (double d : downs) {
                lo = Math.min(lo, d);
                hi = Math.max(hi, d);
            }
            this.lo = lo;
            this.hi = hi;
            this.ups = new double[]{up};
            this.downs = downs;
            this.bus = bus;
            this.seg = seg;
        }
    }

    private final List<Node> real = new ArrayList<>();
    private final List<Edge> edges = new ArrayList<>();
    private final List<List<Node>> layers = new ArrayList<>();
    private final List<Bus> buses = new ArrayList<>();
    private int[] gapTracks;
    private double[] layerTop, layerH, gapH;

    private LayeredLayout(List<NodeSpec> nodes, List<EdgeSpec> edgeSpecs) {
        for (int i = 0; i < nodes.size(); i++) {
            Node v = new Node(i, nodes.get(i).width(), nodes.get(i).height());
            v.onTop = nodes.get(i).onTop();
            real.add(v);
        }
        java.util.Set<Long> seen = new java.util.HashSet<>();
        for (EdgeSpec spec : edgeSpecs) {
            if (spec.child() == spec.parent() || !seen.add(spec.child() * 1_000_003L + spec.parent())) {
                continue;
            }
            Edge e = new Edge(spec, real.get(spec.child()), real.get(spec.parent()));
            edges.add(e);
            e.child.upEdges.add(e);
            e.parent.downEdges.add(e);
        }
    }

    static Result layout(List<NodeSpec> nodes, List<EdgeSpec> edges, double originX, double originY) {
        LayeredLayout l = new LayeredLayout(nodes, edges);
        if (l.real.isEmpty()) {
            return new Result(List.of(), List.of(), List.of(), 0, 0);
        }
        l.assignLayers();
        l.insertDummies();
        l.orderLayers();
        l.createBuses();
        l.assignX();
        l.assignPorts();
        l.assignTracks();
        l.assignY(originY);
        return l.result(originX);
    }

    // ------------------------------------------------------------------ 1. rows

    /**
     * Rows: first the "top" boxes (interfaces), then the other boxes (classes) as a pure family tree.
     * <ul>
     *   <li>Interfaces are above all classes. An interface that extends another interface is one row lower
     *       than its parent; an interface that nobody extends sits in the last interface row.</li>
     *   <li>A class's row is its depth in the class tree: all root classes share the first class row,
     *       their children the next row, and so on - only "extends" between classes counts.</li>
     * </ul>
     */
    private void assignLayers() {
        int n = real.size();
        int[] memo = new int[n];
        boolean[] onPath = new boolean[n];

        Arrays.fill(memo, -1);
        int topRows = 0;
        int[] height = new int[n];
        for (Node v : real) {
            if (v.onTop) {
                height[v.index] = heightAmongTop(v, memo, onPath);
                topRows = Math.max(topRows, height[v.index] + 1);
            }
        }

        Arrays.fill(memo, -1);
        for (Node v : real) {
            v.layer = v.onTop
                    ? topRows - 1 - height[v.index]
                    : topRows + depthAmongClasses(v, memo, onPath);
        }

        // Safety net for graphs that are not Java inheritance (a parent that is not above its child):
        // fall back to the plain "longest path from the top" rows.
        for (Edge e : edges) {
            if (e.parent.layer >= e.child.layer) {
                Arrays.fill(memo, -1);
                for (Node v : real) {
                    v.layer = longestPathFromTop(v, memo, onPath);
                }
                break;
            }
        }

        // drop empty rows
        TreeSet<Integer> used = new TreeSet<>();
        for (Node v : real) {
            used.add(v.layer);
        }
        Map<Integer, Integer> remap = new HashMap<>();
        for (int l : used) {
            remap.put(l, remap.size());
        }
        for (int i = 0; i < used.size(); i++) {
            layers.add(new ArrayList<>());
        }
        for (Node v : real) {
            v.layer = remap.get(v.layer);
            layers.get(v.layer).add(v);
        }
    }

    private int longestPathFromTop(Node v, int[] memo, boolean[] onPath) {
        if (memo[v.index] >= 0) {
            return memo[v.index];
        }
        if (onPath[v.index]) {
            return 0;   // a cycle is impossible with Java inheritance - just being safe
        }
        onPath[v.index] = true;
        int layer = 0;
        for (Edge e : v.upEdges) {
            layer = Math.max(layer, longestPathFromTop(e.parent, memo, onPath) + 1);
        }
        onPath[v.index] = false;
        return memo[v.index] = layer;
    }

    /** How many interface levels are below this interface (0 = nobody extends it). */
    private int heightAmongTop(Node v, int[] memo, boolean[] onPath) {
        if (memo[v.index] >= 0) {
            return memo[v.index];
        }
        if (onPath[v.index]) {
            return 0;
        }
        onPath[v.index] = true;
        int h = 0;
        for (Edge e : v.downEdges) {
            if (e.child.onTop) {
                h = Math.max(h, heightAmongTop(e.child, memo, onPath) + 1);
            }
        }
        onPath[v.index] = false;
        return memo[v.index] = h;
    }

    /** How many class levels are above this class (0 = it extends no class of the diagram). */
    private int depthAmongClasses(Node v, int[] memo, boolean[] onPath) {
        if (memo[v.index] >= 0) {
            return memo[v.index];
        }
        if (onPath[v.index]) {
            return 0;
        }
        onPath[v.index] = true;
        int d = 0;
        for (Edge e : v.upEdges) {
            if (!e.parent.onTop) {
                d = Math.max(d, depthAmongClasses(e.parent, memo, onPath) + 1);
            }
        }
        onPath[v.index] = false;
        return memo[v.index] = d;
    }

    private void insertDummies() {
        for (Edge e : edges) {
            Node lower = e.child;
            for (int l = e.child.layer - 1; l > e.parent.layer; l--) {
                Node d = new Node(-1, 0, 0);
                d.layer = l;
                layers.get(l).add(d);
                link(e, lower, d);
                lower = d;
            }
            link(e, lower, e.parent);
        }
    }

    private static void link(Edge e, Node lower, Node upper) {
        Seg s = new Seg(lower, upper, e);
        lower.ups.add(s);
        upper.downs.add(s);
        e.segs.add(s);
    }

    // ------------------------------------------------------------------ 2. order inside the rows

    private void orderLayers() {
        List<List<Node>> best = null;
        int bestCrossings = Integer.MAX_VALUE;
        for (int strategy = 0; strategy < 4; strategy++) {
            initialKeys(strategy);
            for (List<Node> layer : layers) {
                layer.sort(Comparator.comparingDouble(v -> v.key));
                reindex(layer);
            }
            int crossings = improveOrder();
            if (crossings < bestCrossings) {
                bestCrossings = crossings;
                best = snapshot();
            }
        }
        restore(best);
    }

    /** Different starting orders; the one that ends with the fewest crossings wins. */
    private void initialKeys(int strategy) {
        List<Node> all = new ArrayList<>(real);
        for (List<Node> layer : layers) {
            for (Node v : layer) {
                if (v.dummy()) {
                    all.add(v);
                }
            }
        }
        if (strategy >= 2) {
            for (Node v : real) {
                v.key = strategy == 2 ? v.index : -v.index;
            }
        } else {
            boolean reverse = strategy == 1;
            for (Node v : real) {
                v.key = -1;
            }
            List<Node> roots = new ArrayList<>();
            for (Node v : real) {
                if (v.upEdges.isEmpty()) {
                    roots.add(v);
                }
            }
            if (reverse) {
                Collections.reverse(roots);
            }
            int[] counter = {0};
            for (Node r : roots) {
                dfs(r, counter, reverse);
            }
            for (Node v : real) {
                dfs(v, counter, reverse);
            }
        }
        for (Node v : all) {
            if (v.dummy()) {
                Edge e = v.ups.get(0).edge;
                v.key = (e.child.key + e.parent.key) / 2;
            }
        }
    }

    private void dfs(Node v, int[] counter, boolean reverse) {
        if (v.key >= 0) {
            return;
        }
        v.key = counter[0]++;
        List<Edge> children = new ArrayList<>(v.downEdges);
        children.sort(Comparator.comparingInt(e -> e.child.index));
        if (reverse) {
            Collections.reverse(children);
        }
        for (Edge e : children) {
            dfs(e.child, counter, reverse);
        }
    }

    private int improveOrder() {
        transpose();
        List<List<Node>> best = snapshot();
        int bestCrossings = crossings();
        for (int i = 0; i < 24 && bestCrossings > 0; i++) {
            sweep(i % 2 == 0);
            transpose();
            int c = crossings();
            if (c < bestCrossings) {
                bestCrossings = c;
                best = snapshot();
            }
        }
        restore(best);
        return bestCrossings;
    }

    /** Barycenter heuristic: sort every row by the average position of its neighbours in the previous row. */
    private void sweep(boolean down) {
        int n = layers.size();
        for (int k = 1; k < n; k++) {
            List<Node> layer = layers.get(down ? k : n - 1 - k);
            for (Node v : layer) {
                List<Seg> neighbours = down ? v.ups : v.downs;
                if (neighbours.isEmpty()) {
                    v.bary = v.pos;
                    continue;
                }
                double sum = 0;
                for (Seg s : neighbours) {
                    sum += (down ? s.upper : s.lower).pos;
                }
                v.bary = sum / neighbours.size();
            }
            layer.sort(Comparator.comparingDouble(v -> v.bary));
            reindex(layer);
        }
    }

    /** Swap neighbours while it removes crossings. */
    private void transpose() {
        for (int round = 0; round < 20; round++) {
            boolean improved = false;
            for (List<Node> layer : layers) {
                for (int i = 0; i + 1 < layer.size(); i++) {
                    Node a = layer.get(i), b = layer.get(i + 1);
                    if (pairCrossings(b, a) < pairCrossings(a, b)) {
                        layer.set(i, b);
                        layer.set(i + 1, a);
                        b.pos = i;
                        a.pos = i + 1;
                        improved = true;
                    }
                }
            }
            if (!improved) {
                break;
            }
        }
    }

    private static int pairCrossings(Node left, Node right) {
        int c = 0;
        for (Seg s : left.ups) {
            for (Seg t : right.ups) {
                if (s.upper.pos > t.upper.pos) {
                    c++;
                }
            }
        }
        for (Seg s : left.downs) {
            for (Seg t : right.downs) {
                if (s.lower.pos > t.lower.pos) {
                    c++;
                }
            }
        }
        return c;
    }

    private int crossings() {
        int c = 0;
        for (List<Node> layer : layers) {
            List<Seg> segs = new ArrayList<>();
            for (Node v : layer) {
                segs.addAll(v.downs);
            }
            for (int i = 0; i < segs.size(); i++) {
                for (int j = i + 1; j < segs.size(); j++) {
                    Seg a = segs.get(i), b = segs.get(j);
                    if ((long) (a.upper.pos - b.upper.pos) * (a.lower.pos - b.lower.pos) < 0) {
                        c++;
                    }
                }
            }
        }
        return c;
    }

    private List<List<Node>> snapshot() {
        List<List<Node>> copy = new ArrayList<>();
        for (List<Node> layer : layers) {
            copy.add(new ArrayList<>(layer));
        }
        return copy;
    }

    private void restore(List<List<Node>> copy) {
        for (int i = 0; i < layers.size(); i++) {
            layers.get(i).clear();
            layers.get(i).addAll(copy.get(i));
            reindex(layers.get(i));
        }
    }

    private static void reindex(List<Node> layer) {
        for (int i = 0; i < layer.size(); i++) {
            layer.get(i).pos = i;
        }
    }

    // ------------------------------------------------------------------ 3. x positions

    /** Groups the lines arriving at each parent and decides on which part of each box side they touch. */
    private void createBuses() {
        for (List<Node> layer : layers) {
            for (Node v : layer) {
                if (v.dummy()) {
                    continue;
                }
                // solid lines of one parent share one line (a tree); every dashed line is on its own,
                // with its own triangle, so dashed lines never run on top of each other
                Bus solid = null;
                for (Seg s : v.downs) {
                    Bus b;
                    if (s.edge.spec.dashed()) {
                        b = new Bus(buses.size(), v, true);
                        buses.add(b);
                        v.buses.add(b);
                    } else {
                        if (solid == null) {
                            solid = new Bus(buses.size(), v, false);
                            buses.add(solid);
                            v.buses.add(solid);
                        }
                        b = solid;
                    }
                    b.segs.add(s);
                    s.bus = b;
                }
                v.buses.sort(Comparator.comparingDouble(LayeredLayout::meanLowerPos));
                for (int k = 0; k < v.buses.size(); k++) {
                    for (Seg s : v.buses.get(k).segs) {
                        s.upperOff = spread(v.w, k, v.buses.size());
                    }
                }
                List<Seg> ups = new ArrayList<>(v.ups);
                ups.sort(Comparator.comparingInt(s -> s.upper.pos));
                for (int k = 0; k < ups.size(); k++) {
                    ups.get(k).lowerOff = spread(v.w, k, ups.size());
                }
            }
        }
    }

    private static double meanLowerPos(Bus b) {
        double sum = 0;
        for (Seg s : b.segs) {
            sum += s.lower.pos;
        }
        return sum / b.segs.size();
    }

    private static double spread(double width, int k, int n) {
        return n <= 1 ? 0 : width * ((k + 1.0) / (n + 1) - 0.5);
    }

    /**
     * Minimises the sum of weight * (horizontal length of each line)^2, keeping the order and the
     * minimum gaps inside every row. Solved one row at a time until nothing moves.
     */
    private void assignX() {
        for (List<Node> layer : layers) {
            double x = 0;
            for (int i = 0; i < layer.size(); i++) {
                if (i > 0) {
                    x += separation(layer.get(i - 1), layer.get(i));
                }
                layer.get(i).x = x;
            }
            for (Node v : layer) {
                v.x -= x / 2;
            }
        }
        relax(List.of());

        // Second pass: every line that skips two or more rows is held to one shared x (a straight
        // vertical line). The hold is stronger than anything else, so boxes and other lines move
        // aside to make room for it.
        List<Chain> chains = new ArrayList<>();
        for (Edge e : edges) {
            if (e.segs.size() > 2) {
                Chain c = new Chain();
                for (int k = 0; k + 1 < e.segs.size(); k++) {
                    Node d = e.segs.get(k).upper;
                    d.chain = c;
                    c.dummies.add(d);
                }
                chains.add(c);
            }
        }
        if (!chains.isEmpty()) {
            relax(chains);
            // finally pin every long line exactly on its x; whatever is in the way moves aside
            // (repeated, because a row that is too tight moves a line, and its other rows must follow)
            for (int round = 0; round < 200; round++) {
                for (List<Node> layer : layers) {
                    int n = layer.size();
                    double[] target = new double[n], weight = new double[n], offset = new double[n];
                    for (int i = 0; i < n; i++) {
                        Node v = layer.get(i);
                        offset[i] = i == 0 ? 0 : offset[i - 1] + separation(layer.get(i - 1), v);
                        weight[i] = v.chain != null ? 1e9 : 1;
                        target[i] = (v.chain != null ? v.chain.x : v.x) - offset[i];
                    }
                    double[] y = isotonic(target, weight);
                    for (int i = 0; i < n; i++) {
                        layer.get(i).x = y[i] + offset[i];
                    }
                }
                double spread = 0;
                for (Chain c : chains) {
                    c.update();
                    for (Node d : c.dummies) {
                        spread = Math.max(spread, Math.abs(d.x - c.x));
                    }
                }
                if (spread < 1e-6) {
                    break;
                }
            }
        }
    }

    /** Lines that skip rows, as one vertical column. */
    private static final class Chain {
        final List<Node> dummies = new ArrayList<>();
        double x;

        void update() {
            double sum = 0;
            for (Node d : dummies) {
                sum += d.x;
            }
            x = sum / dummies.size();
        }
    }

    private void relax(List<Chain> chains) {
        for (Chain c : chains) {
            c.update();
        }
        for (int iteration = 0; iteration < 2000; iteration++) {
            double moved = 0;
            for (int l = 0; l < layers.size(); l++) {
                moved = Math.max(moved, placeLayer(layers.get(l)));
            }
            for (int l = layers.size() - 1; l >= 0; l--) {
                moved = Math.max(moved, placeLayer(layers.get(l)));
            }
            for (Chain c : chains) {
                double before = c.x;
                c.update();
                moved = Math.max(moved, Math.abs(c.x - before));
            }
            if (moved < 0.01) {
                break;
            }
        }
    }

    private double placeLayer(List<Node> layer) {
        int n = layer.size();
        double[] target = new double[n], weight = new double[n], offset = new double[n];
        for (int i = 0; i < n; i++) {
            Node v = layer.get(i);
            double w = EPS, sum = EPS * v.x;
            for (Seg s : v.ups) {
                double k = lineWeight(s);
                w += k;
                sum += k * (s.upper.x + s.upperOff - s.lowerOff);
            }
            for (Seg s : v.downs) {
                double k = lineWeight(s);
                w += k;
                sum += k * (s.lower.x + s.lowerOff - s.upperOff);
            }
            if (v.chain != null) {
                w += CHAIN_HOLD;
                sum += CHAIN_HOLD * v.chain.x;
            }
            offset[i] = i == 0 ? 0 : offset[i - 1] + separation(layer.get(i - 1), v);
            weight[i] = w;
            target[i] = sum / w - offset[i];
        }
        double[] y = isotonic(target, weight);
        double moved = 0;
        for (int i = 0; i < n; i++) {
            Node v = layer.get(i);
            double x = y[i] + offset[i];
            moved = Math.max(moved, Math.abs(x - v.x));
            v.x = x;
        }
        return moved;
    }

    /** Lines that skip rows should be straight; "extends" lines matter more than "implements" lines. */
    private static double lineWeight(Seg s) {
        if (s.lower.dummy() && s.upper.dummy()) {
            return 30;
        }
        if (s.lower.dummy() || s.upper.dummy()) {
            return 1;
        }
        return s.edge.spec.dashed() ? 1 : 8;
    }

    private static double separation(Node a, Node b) {
        double gap = a.dummy() && b.dummy() ? GAP_LINES : (a.dummy() || b.dummy() ? GAP_BOX_LINE : GAP_BOXES);
        return a.w / 2 + b.w / 2 + gap;
    }

    /** Weighted isotonic regression (pool adjacent violators): the closest non-decreasing sequence. */
    private static double[] isotonic(double[] target, double[] weight) {
        int n = target.length;
        double[] value = new double[n], w = new double[n];
        int[] start = new int[n];
        int top = -1;
        for (int i = 0; i < n; i++) {
            top++;
            value[top] = target[i];
            w[top] = weight[i];
            start[top] = i;
            while (top > 0 && value[top - 1] > value[top]) {
                double merged = w[top - 1] + w[top];
                value[top - 1] = (value[top - 1] * w[top - 1] + value[top] * w[top]) / merged;
                w[top - 1] = merged;
                top--;
            }
        }
        double[] out = new double[n];
        for (int b = 0; b <= top; b++) {
            int end = b < top ? start[b + 1] : n;
            for (int i = start[b]; i < end; i++) {
                out[i] = value[b];
            }
        }
        return out;
    }

    // ------------------------------------------------------------------ 4. lines

    /**
     * Decides where each line touches its boxes. A parent's shared line starts at the middle of its bottom.
     * A single line is kept perfectly vertical whenever the two boxes overlap horizontally.
     */
    private void assignPorts() {
        for (int round = 0; round < 3; round++) {
            for (Node v : real) {
                int n = v.buses.size();
                if (n == 0) {
                    continue;
                }
                double[] desired = new double[n];
                for (int k = 0; k < n; k++) {
                    Bus b = v.buses.get(k);
                    if (b.segs.size() == 1) {
                        Seg s = b.segs.get(0);
                        desired[k] = s.lower.dummy() || round == 0 ? s.lower.x : s.lowerX;
                    } else {
                        desired[k] = v.x;
                    }
                }
                double[] xs = placePorts(v.x - v.w / 2, v.x + v.w / 2, desired);
                for (int k = 0; k < n; k++) {
                    v.buses.get(k).portX = xs[k];
                }
            }
            for (Node u : real) {
                if (u.ups.isEmpty()) {
                    continue;
                }
                List<Seg> ups = new ArrayList<>(u.ups);
                ups.sort(Comparator.comparingDouble(LayeredLayout::upperX).thenComparingInt(s -> s.upper.pos));
                double[] desired = new double[ups.size()];
                for (int k = 0; k < ups.size(); k++) {
                    Seg s = ups.get(k);
                    desired[k] = s.upper.dummy() || s.bus.segs.size() == 1 ? upperX(s) : u.x;
                }
                double[] xs = placePorts(u.x - u.w / 2, u.x + u.w / 2, desired);
                for (int k = 0; k < ups.size(); k++) {
                    ups.get(k).lowerX = xs[k];
                }
            }
        }
        straightenShortLines();
        separateNearbyLines();
    }

    /**
     * Two vertical lines of different parents that almost touch look like one line. When a child's line
     * is too close to a line of another parent, it moves to another spot on the child's top side.
     */
    private void separateNearbyLines() {
        for (Node u : real) {
            for (Seg s : u.ups) {
                double ux = upperX(s);
                if (Math.abs(ux - s.lowerX) <= 0.5) {
                    continue;   // already a straight line - leave it
                }
                List<Double> foreign = new ArrayList<>();
                for (Node v : layers.get(u.layer - 1)) {
                    if (v.dummy()) {
                        if (v != s.upper) {
                            foreign.add(v.x);
                        }
                    } else {
                        for (Bus b : v.buses) {
                            if (b != s.bus) {
                                foreign.add(b.portX);
                            }
                        }
                    }
                }
                for (Node v : layers.get(u.layer)) {
                    if (v.dummy()) {
                        foreign.add(v.x);
                    }
                }
                if (distanceToNearest(s.lowerX, foreign) >= MIN_LINE_DISTANCE) {
                    continue;
                }
                List<Double> others = new ArrayList<>();
                for (Seg t : u.ups) {
                    if (t != s) {
                        others.add(t.lowerX);
                    }
                }
                Double best = null;
                for (double f : foreign) {
                    for (double candidate : new double[]{f - MIN_LINE_DISTANCE, f + MIN_LINE_DISTANCE}) {
                        if (distanceToNearest(candidate, foreign) >= MIN_LINE_DISTANCE - 0.01
                                && canMovePort(u, others, s.lowerX, candidate)
                                && (best == null || Math.abs(candidate - ux) < Math.abs(best - ux))) {
                            best = candidate;
                        }
                    }
                }
                if (best != null) {
                    s.lowerX = best;
                }
            }
        }
    }

    private static double distanceToNearest(double x, List<Double> xs) {
        double d = Double.MAX_VALUE;
        for (double o : xs) {
            d = Math.min(d, Math.abs(o - x));
        }
        return d;
    }

    /** Removes small sideways steps: moves one end of a line so it becomes vertical, when there is room. */
    private void straightenShortLines() {
        for (Edge e : edges) {
            for (Seg s : e.segs) {
                double ux = upperX(s), lx = lowerX(s);
                if (Math.abs(ux - lx) <= 0.5) {
                    continue;
                }
                if (!s.upper.dummy() && s.bus.segs.size() == 1) {
                    List<Double> others = new ArrayList<>();
                    for (Bus b : s.upper.buses) {
                        if (b != s.bus) {
                            others.add(b.portX);
                        }
                    }
                    if (canMovePort(s.upper, others, ux, lx)) {
                        s.bus.portX = lx;
                        continue;
                    }
                }
                if (!s.lower.dummy()) {
                    List<Double> others = new ArrayList<>();
                    for (Seg t : s.lower.ups) {
                        if (t != s) {
                            others.add(t.lowerX);
                        }
                    }
                    if (canMovePort(s.lower, others, lx, ux)) {
                        s.lowerX = ux;
                    }
                }
            }
        }
    }

    private static boolean canMovePort(Node v, List<Double> others, double from, double to) {
        double margin = Math.min(PORT_MARGIN, v.w / 4);
        if (to < v.x - v.w / 2 + margin || to > v.x + v.w / 2 - margin) {
            return false;
        }
        for (double o : others) {
            if (Math.signum(o - from) != Math.signum(o - to) || Math.abs(o - to) < PORT_SPACING * 0.75) {
                return false;
            }
        }
        return true;
    }

    private static double upperX(Seg s) {
        return s.upper.dummy() ? s.upper.x : s.bus.portX;
    }

    private static double lowerX(Seg s) {
        return s.lower.dummy() ? s.lower.x : s.lowerX;
    }

    /** Points on [left, right], in the given order, at least PORT_SPACING apart, as close as possible to desired. */
    private static double[] placePorts(double left, double right, double[] desired) {
        int n = desired.length;
        double margin = Math.min(PORT_MARGIN, (right - left) / 4);
        double a = left + margin, b = right - margin;
        double spacing = n > 1 ? Math.min(PORT_SPACING, (b - a) / (n - 1)) : 0;
        double[] t = new double[n], w = new double[n];
        for (int i = 0; i < n; i++) {
            t[i] = desired[i] - i * spacing;
            w[i] = 1;
        }
        double[] y = isotonic(t, w);
        double lo = a, hi = b - (n - 1) * spacing;
        double[] out = new double[n];
        for (int i = 0; i < n; i++) {
            out[i] = Math.max(lo, Math.min(hi, y[i])) + i * spacing;
        }
        return out;
    }

    /** Horizontal lines in the same gap get different heights ("tracks") so they never overlap. */
    private void assignTracks() {
        gapTracks = new int[Math.max(0, layers.size() - 1)];
        for (int g = 0; g + 1 < layers.size(); g++) {
            List<Item> items = new ArrayList<>();
            for (Node v : layers.get(g)) {
                if (v.dummy()) {
                    for (Seg s : v.downs) {
                        if (Math.abs(v.x - lowerX(s)) > 0.5) {
                            items.add(new Item(v.x, new double[]{lowerX(s)}, null, s));
                        }
                    }
                } else {
                    for (Bus b : v.buses) {
                        double[] downs = new double[b.segs.size()];
                        boolean horizontal = false;
                        for (int i = 0; i < downs.length; i++) {
                            downs[i] = lowerX(b.segs.get(i));
                            horizontal |= Math.abs(downs[i] - b.portX) > 0.5;
                        }
                        if (horizontal) {
                            items.add(new Item(b.portX, downs, b, null));
                        }
                    }
                }
            }
            gapTracks[g] = stackTracks(items);
        }
    }

    private static int stackTracks(List<Item> items) {
        int n = items.size();
        if (n == 0) {
            return 0;
        }
        items.sort(Comparator.comparingDouble(it -> it.lo));
        // cost[a][b] = crossings created when a is drawn above b
        int[][] cost = new int[n][n];
        for (int a = 0; a < n; a++) {
            for (int b = 0; b < n; b++) {
                if (a != b) {
                    cost[a][b] = countInside(items.get(a).downs, items.get(b)) + countInside(items.get(b).ups, items.get(a));
                }
            }
        }
        int[] order = bestOrder(cost);
        int tracks = 0;
        for (int i = 0; i < n; i++) {
            Item it = items.get(order[i]);
            int t = 0;
            for (int j = 0; j < i; j++) {
                Item other = items.get(order[j]);
                if (other.lo < it.hi + 12 && it.lo < other.hi + 12) {
                    t = Math.max(t, other.track + 1);
                }
            }
            it.track = t;
            tracks = Math.max(tracks, t + 1);
            if (it.bus != null) {
                it.bus.track = t;
            } else {
                it.seg.track = t;
            }
        }
        return tracks;
    }

    private static int countInside(double[] xs, Item it) {
        int c = 0;
        for (double x : xs) {
            if (x > it.lo + 0.5 && x < it.hi - 0.5) {
                c++;
            }
        }
        return c;
    }

    private static int[] bestOrder(int[][] cost) {
        int n = cost.length;
        int[] order = new int[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
        }
        if (n <= 7) {
            int[] best = order.clone();
            int[] bestCost = {orderCost(order, cost)};
            permute(new int[n], new boolean[n], 0, 0, cost, best, bestCost);
            return best;
        }
        boolean changed = true;
        for (int round = 0; changed && round < n * n; round++) {
            changed = false;
            for (int i = 0; i + 1 < n; i++) {
                if (cost[order[i + 1]][order[i]] < cost[order[i]][order[i + 1]]) {
                    int tmp = order[i];
                    order[i] = order[i + 1];
                    order[i + 1] = tmp;
                    changed = true;
                }
            }
        }
        return order;
    }

    private static int orderCost(int[] order, int[][] cost) {
        int c = 0;
        for (int i = 0; i < order.length; i++) {
            for (int j = i + 1; j < order.length; j++) {
                c += cost[order[i]][order[j]];
            }
        }
        return c;
    }

    private static void permute(int[] cur, boolean[] used, int depth, int acc, int[][] cost, int[] best, int[] bestCost) {
        if (acc >= bestCost[0]) {
            return;
        }
        int n = cost.length;
        if (depth == n) {
            bestCost[0] = acc;
            System.arraycopy(cur, 0, best, 0, n);
            return;
        }
        for (int i = 0; i < n; i++) {
            if (used[i]) {
                continue;
            }
            int add = 0;
            for (int j = 0; j < depth; j++) {
                add += cost[cur[j]][i];
            }
            used[i] = true;
            cur[depth] = i;
            permute(cur, used, depth + 1, acc + add, cost, best, bestCost);
            used[i] = false;
        }
    }

    // ------------------------------------------------------------------ 5. y positions and the final picture

    private void assignY(double originY) {
        int count = layers.size();
        layerTop = new double[count];
        layerH = new double[count];
        gapH = new double[Math.max(0, count - 1)];
        double y = originY;
        for (int l = 0; l < count; l++) {
            for (Node v : layers.get(l)) {
                layerH[l] = Math.max(layerH[l], v.h);
            }
            layerTop[l] = y;
            y += layerH[l];
            if (l + 1 < count) {
                gapH[l] = Math.max(MIN_ROW_GAP, ARROW_H + 44 + Math.max(0, gapTracks[l] - 1) * TRACK_SPACING);
                y += gapH[l];
            }
        }
        for (List<Node> layer : layers) {
            for (Node v : layer) {
                v.y = layerTop[v.layer];   // every box of a row has the same top
            }
        }
    }

    private double trackY(int gap, int track) {
        int tracks = Math.max(1, gapTracks[gap]);
        double block = (tracks - 1) * TRACK_SPACING;
        double first = layerTop[gap] + layerH[gap] + ARROW_H + (gapH[gap] - ARROW_H - block) / 2;
        return first + track * TRACK_SPACING;
    }

    /** The points of one edge, from the parent's triangle down to the child. */
    private List<Point> route(Edge e) {
        List<Point> pts = new ArrayList<>();
        Seg top = e.segs.get(e.segs.size() - 1);
        double x = top.bus.portX;
        pts.add(new Point(x, e.parent.y + e.parent.h + ARROW_H));
        for (int k = e.segs.size() - 1; k >= 0; k--) {
            Seg s = e.segs.get(k);
            int g = s.upper.layer;
            if (s.upper.dummy()) {
                pts.add(new Point(x, layerTop[g] + layerH[g]));   // straight down through the dummy's row
            }
            double lx = lowerX(s);
            int track = s.upper.dummy() ? s.track : s.bus.track;
            if (Math.abs(x - lx) > 0.5 && track >= 0) {
                double ty = trackY(g, track);
                pts.add(new Point(x, ty));
                pts.add(new Point(lx, ty));
                x = lx;
            }
            pts.add(new Point(x, layerTop[g + 1]));
        }
        return simplify(pts);
    }

    private static List<Point> simplify(List<Point> pts) {
        List<Point> out = new ArrayList<>();
        for (Point p : pts) {
            int n = out.size();
            if (n > 0 && Math.abs(out.get(n - 1).x() - p.x()) < 0.01 && Math.abs(out.get(n - 1).y() - p.y()) < 0.01) {
                continue;
            }
            if (n >= 2) {
                Point a = out.get(n - 2), b = out.get(n - 1);
                boolean vertical = Math.abs(a.x() - b.x()) < 0.01 && Math.abs(b.x() - p.x()) < 0.01;
                boolean horizontal = Math.abs(a.y() - b.y()) < 0.01 && Math.abs(b.y() - p.y()) < 0.01;
                if (vertical || horizontal) {
                    out.set(n - 1, p);
                    continue;
                }
            }
            out.add(p);
        }
        return out;
    }

    private Result result(double originX) {
        List<RoutedEdge> routed = new ArrayList<>();
        for (Edge e : edges) {
            routed.add(new RoutedEdge(e.spec, e.segs.get(e.segs.size() - 1).bus.id, route(e)));
        }

        double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE;
        for (Node v : real) {
            minX = Math.min(minX, v.x - v.w / 2);
            maxX = Math.max(maxX, v.x + v.w / 2);
        }
        for (RoutedEdge r : routed) {
            for (Point p : r.points()) {
                minX = Math.min(minX, p.x());
                maxX = Math.max(maxX, p.x());
            }
        }
        double dx = originX - minX;

        List<Rect> rects = new ArrayList<>();
        for (Node v : real) {
            rects.add(new Rect(v.x - v.w / 2 + dx, v.y, v.w, v.h));
        }
        List<RoutedEdge> shifted = new ArrayList<>();
        for (RoutedEdge r : routed) {
            List<Point> pts = new ArrayList<>();
            for (Point p : r.points()) {
                pts.add(new Point(p.x() + dx, p.y()));
            }
            shifted.add(new RoutedEdge(r.spec(), r.group(), pts));
        }
        List<Arrow> arrows = new ArrayList<>();
        for (Bus b : buses) {
            arrows.add(new Arrow(b.portX + dx, b.parent.y + b.parent.h, b.dashed));
        }
        int last = layers.size() - 1;
        double height = layerTop[last] + layerH[last] - layerTop[0];
        return new Result(rects, shifted, arrows, maxX - minX, height);
    }
}
