package lesson14.finalaccess;

public abstract class Shape {

    Point point;

    public Shape(Point point) {
        this.point = point;
    }

    final public Point getPoint() {
        return point;
    }

    abstract int area();
}
