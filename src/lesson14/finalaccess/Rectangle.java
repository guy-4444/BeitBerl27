package lesson14.finalaccess;

public class Rectangle extends Shape {

    int width;
    int height;

    public Rectangle(int x, int y, int width, int height) {
        super(new Point(x, y));
        this.width = width;
        this.height = height;
    }


    @Override
    int area() {
        return width * height;
    }
}
