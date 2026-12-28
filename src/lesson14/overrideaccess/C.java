package lesson14.overrideaccess;


import lesson14.overrideaccess.library.A;

public class C extends A {

    public void start() {

    }

    public void f1() {

    }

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
