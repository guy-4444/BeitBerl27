package lesson13;

class CarException extends RuntimeException {

    public CarException(String message) {
        super(message);
    }

    public static CarException exception(String prefix, int speed, int topSpeed) {
        CarException ce = new CarException(prefix + " Speed: " + speed + " , Top Speed: " + topSpeed);
        return ce;
    }
}
