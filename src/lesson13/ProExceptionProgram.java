package lesson13;

public class ProExceptionProgram {

    public void start() {

        try {
            jump(10);
        } catch (JumpException e) {
            e.printStackTrace();
        }


        try {
            drive(-100);
        } catch (Exception ex) {

        }

    }

    public class JumpException extends Exception {
        public JumpException(String message) {
            super(message);
        }
    }

    public class DriveException extends RuntimeException {
        public DriveException(String message) {
            super(message);
        }
    }

    public void jump(int height) throws JumpException {
        if (height < 0) {
            throw new JumpException("Can't jump underground");
        }
        System.out.println("Jump: " + height);
    }

    public void drive(int speed) {
        if (speed < 0) {
            throw new DriveException("Why drive backwards?");
        }
        System.out.println("Drive: " + speed);
    }
}
