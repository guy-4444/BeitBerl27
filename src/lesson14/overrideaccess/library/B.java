package lesson14.overrideaccess.library;

public class B extends A {

    public void start() {

    }

    public void f1() {

    }

    @Override
    public void f2() {

    }

    @Override
    protected void f3() {
        super.f3();
    }

    @Override
    public void f4() {
        super.f4();
    }
}
